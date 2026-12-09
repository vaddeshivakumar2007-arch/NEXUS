package com.nexus.backend.qr.service;

import com.nexus.backend.dto.PageResponse;
import com.nexus.backend.dto.UrlAnalysisResponse;
import com.nexus.backend.engine.url.UrlRiskEngine;
import com.nexus.backend.entity.User;
import com.nexus.backend.exception.BadRequestException;
import com.nexus.backend.exception.ResourceNotFoundException;
import com.nexus.backend.exception.UnauthorizedException;
import com.nexus.backend.qr.decoder.QrDecoder;
import com.nexus.backend.qr.dto.QrAnalysisResponse;
import com.nexus.backend.qr.dto.QrHistoryResponse;
import com.nexus.backend.qr.entity.QrAnalysis;
import com.nexus.backend.qr.model.QrContentType;
import com.nexus.backend.qr.repository.QrAnalysisRepository;
import com.nexus.backend.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service managing QR code decoding, risk evaluation, and user scan history.
 * PRIVACY GUARANTEE: Never stores uploaded images, image binary bytes, file paths, or sensitive decoded content.
 */
@Service
public class QrSecurityService {

    private final QrDecoder qrDecoder;
    private final UrlRiskEngine urlRiskEngine;
    private final QrAnalysisRepository qrAnalysisRepository;
    private final UserRepository userRepository;

    // Constructor-based Dependency Injection
    public QrSecurityService(
            QrDecoder qrDecoder,
            UrlRiskEngine urlRiskEngine,
            QrAnalysisRepository qrAnalysisRepository,
            UserRepository userRepository) {
        this.qrDecoder = qrDecoder;
        this.urlRiskEngine = urlRiskEngine;
        this.qrAnalysisRepository = qrAnalysisRepository;
        this.userRepository = userRepository;
    }

    /**
     * Decodes and analyzes cybersecurity risks associated with a QR code image in-memory.
     */
    public QrAnalysisResponse analyzeQrImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please upload a valid, non-empty image file.");
        }

        // 1. Decode QR code safely in memory
        String decodedText;
        try (InputStream inputStream = file.getInputStream()) {
            decodedText = qrDecoder.decodeQrCode(inputStream);
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new BadRequestException("Failed to read image stream: " + e.getMessage());
        }

        // 2. Classify Payload & Perform Threat Assessment
        return assessPayload(decodedText);
    }

    /**
     * Decodes, assesses risk, associates safe metadata with the authenticated user, and saves to database.
     */
    public QrAnalysisResponse analyzeAndSave(MultipartFile file, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user profile not found."));

        // 1. Execute in-memory decode & threat assessment
        QrAnalysisResponse analysisResult = analyzeQrImage(file);

        // 2. Persist ONLY safe evaluation metadata (no image bytes, no sensitive Wi-Fi/SMS payloads!)
        QrAnalysis entity = new QrAnalysis(
                user,
                analysisResult.getRiskScore(),
                analysisResult.getRiskLevel(),
                analysisResult.getContentType().name(),
                analysisResult.getReasons(),
                analysisResult.getRecommendation()
        );

        QrAnalysis savedEntity = qrAnalysisRepository.save(entity);

        // 3. Attach generated record identifier to response
        analysisResult.setId(savedEntity.getId());
        analysisResult.setAnalyzedAt(savedEntity.getAnalyzedAt());

        return analysisResult;
    }

    /**
     * Retrieves a paginated history of QR code scans strictly belonging to the authenticated user.
     */
    public PageResponse<QrHistoryResponse> getUserHistory(String userEmail, int page, int size) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user profile not found."));

        if (page < 0) {
            throw new BadRequestException("Page index must not be less than zero.");
        }
        if (size < 1) {
            throw new BadRequestException("Page size must not be less than one.");
        }

        // Cap page size against denial of service
        int safeSize = Math.min(size, 50);

        Pageable pageable = PageRequest.of(page, safeSize);
        Page<QrAnalysis> pageResult = qrAnalysisRepository.findByUserOrderByAnalyzedAtDesc(user, pageable);

        List<QrHistoryResponse> dtos = pageResult.getContent().stream()
                .map(this::mapToHistoryDto)
                .collect(Collectors.toList());

        return new PageResponse<>(
                dtos,
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                pageResult.isLast()
        );
    }

    /**
     * Retrieves a single QR analysis record by ID belonging strictly to the authenticated user.
     * Returns 404 ResourceNotFoundException if missing or belonging to another user (Strict Tenant Isolation).
     */
    public QrHistoryResponse getAnalysisById(Long id, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user profile not found."));

        QrAnalysis entity = qrAnalysisRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Analysis record not found."));

        return mapToHistoryDto(entity);
    }

    public QrAnalysisResponse assessPayload(String decodedText) {
        String trimmed = decodedText.trim();
        String lower = trimmed.toLowerCase();

        // Vector A: Web Destination URL
        if (lower.startsWith("http://") || lower.startsWith("https://") || lower.startsWith("www.") || lower.matches("^[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}(/.*)?$")) {
            UrlAnalysisResponse urlResult = urlRiskEngine.analyze(trimmed);

            List<String> reasons = new ArrayList<>();
            reasons.add("QR code contains an encoded web destination URL.");
            reasons.addAll(urlResult.getReasons());

            return new QrAnalysisResponse(
                    QrContentType.URL,
                    trimmed,
                    urlResult.getRiskScore(),
                    urlResult.getRiskLevel(),
                    reasons,
                    urlResult.getRecommendation(),
                    Instant.now()
            );
        }

        // Vector B: Wi-Fi Configuration
        if (trimmed.toUpperCase().startsWith("WIFI:")) {
            boolean isOpen = trimmed.contains("T:nopass") || trimmed.contains("T:none") || !trimmed.toUpperCase().contains("T:WPA");
            int score = isOpen ? 25 : 5;
            String level = "LOW";
            List<String> reasons = List.of(
                    "QR code contains automated Wi-Fi network configuration.",
                    isOpen ? "Insecure Open/Unencrypted Wi-Fi configuration detected." : "Standard WPA/WPA2/WPA3 Wi-Fi encryption specified."
            );
            String rec = isOpen
                    ? "Connecting to open Wi-Fi networks poses traffic interception risks. Verify the router identity before connecting."
                    : "Verify you trust the network administrator before joining this wireless network.";

            return new QrAnalysisResponse(QrContentType.WIFI, trimmed, score, level, reasons, rec, Instant.now());
        }

        // Vector C: vCard / Contact Card
        if (trimmed.toUpperCase().startsWith("BEGIN:VCARD")) {
            return new QrAnalysisResponse(
                    QrContentType.CONTACT_VCARD,
                    trimmed,
                    5,
                    "LOW",
                    List.of("QR code contains vCard contact information."),
                    "Verify the contact details before adding them to your address book or dialing numbers.",
                    Instant.now()
            );
        }

        // Vector D: Tel, SMS, Mailto
        if (lower.startsWith("tel:") || lower.startsWith("smsto:") || lower.startsWith("mailto:")) {
            QrContentType type = lower.startsWith("tel:") ? QrContentType.TEL : (lower.startsWith("smsto:") ? QrContentType.SMS : QrContentType.EMAIL);
            return new QrAnalysisResponse(
                    type,
                    trimmed,
                    15,
                    "LOW",
                    List.of("QR code triggers automated direct communication (" + type + ")."),
                    "Confirm the recipient address or phone number before confirming automated call/message actions.",
                    Instant.now()
            );
        }

        // Vector E: General Text
        return new QrAnalysisResponse(
                QrContentType.TEXT,
                trimmed,
                5,
                "LOW",
                List.of("QR code contains standard plain text content."),
                "Review the plain text content carefully. Do not execute unexpected commands or visit pasted links.",
                Instant.now()
        );
    }

    private QrHistoryResponse mapToHistoryDto(QrAnalysis entity) {
        return new QrHistoryResponse(
                entity.getId(),
                entity.getRiskScore(),
                entity.getRiskLevel(),
                entity.getDecodedContentType(),
                entity.getReasons(),
                entity.getRecommendation(),
                entity.getAnalyzedAt()
        );
    }
}
