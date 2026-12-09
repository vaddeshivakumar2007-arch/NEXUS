package com.nexus.backend.qr;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.nexus.backend.dto.PageResponse;
import com.nexus.backend.engine.url.UrlFeatureExtractor;
import com.nexus.backend.engine.url.UrlRiskEngine;
import com.nexus.backend.engine.url.rules.HttpsRule;
import com.nexus.backend.engine.url.rules.IpAddressRule;
import com.nexus.backend.engine.url.rules.SuspiciousKeywordRule;
import com.nexus.backend.entity.User;
import com.nexus.backend.exception.BadRequestException;
import com.nexus.backend.exception.ResourceNotFoundException;
import com.nexus.backend.qr.decoder.QrDecoder;
import com.nexus.backend.qr.dto.QrAnalysisResponse;
import com.nexus.backend.qr.dto.QrHistoryResponse;
import com.nexus.backend.qr.entity.QrAnalysis;
import com.nexus.backend.qr.model.QrContentType;
import com.nexus.backend.qr.repository.QrAnalysisRepository;
import com.nexus.backend.qr.service.QrSecurityService;
import com.nexus.backend.repository.UserRepository;
import com.nexus.backend.threatintel.ThreatIntelligenceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import javax.imageio.ImageIO;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class QrSecurityServiceTest {

    private QrSecurityService qrSecurityService;
    private QrAnalysisRepository mockQrRepository;
    private UserRepository mockUserRepository;

    private User userA;
    private User userB;

    @BeforeEach
    void setUp() {
        UrlFeatureExtractor urlExtractor = new UrlFeatureExtractor();
        ThreatIntelligenceService mockThreatIntel = new ThreatIntelligenceService(Collections.emptyList());
        UrlRiskEngine urlRiskEngine = new UrlRiskEngine(
                urlExtractor,
                List.of(new HttpsRule(), new IpAddressRule(), new SuspiciousKeywordRule()),
                mockThreatIntel
        );

        QrDecoder qrDecoder = new QrDecoder();
        mockQrRepository = Mockito.mock(QrAnalysisRepository.class);
        mockUserRepository = Mockito.mock(UserRepository.class);

        qrSecurityService = new QrSecurityService(qrDecoder, urlRiskEngine, mockQrRepository, mockUserRepository);

        userA = new User("userA", "userA@nexus.com", "hashA", "ROLE_USER");
        userA.setId(1L);

        userB = new User("userB", "userB@nexus.com", "hashB", "ROLE_USER");
        userB.setId(2L);

        when(mockUserRepository.findByEmail("userA@nexus.com")).thenReturn(Optional.of(userA));
        when(mockUserRepository.findByEmail("userB@nexus.com")).thenReturn(Optional.of(userB));
    }

    private MockMultipartFile generateQrMockFile(String content) throws Exception {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, 200, 200);
        BufferedImage bufferedImage = MatrixToImageWriter.toBufferedImage(bitMatrix);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(bufferedImage, "png", baos);
        byte[] imageBytes = baos.toByteArray();

        return new MockMultipartFile("file", "qrcode.png", "image/png", imageBytes);
    }

    @Test
    @DisplayName("A. QR containing clean HTTPS URL should decode and evaluate as LOW risk URL")
    void testCleanHttpsUrlQr() throws Exception {
        MockMultipartFile file = generateQrMockFile("https://example.com");
        QrAnalysisResponse response = qrSecurityService.analyzeQrImage(file);

        assertEquals(QrContentType.URL, response.getContentType());
        assertEquals("https://example.com", response.getDecodedContent());
        assertEquals("LOW", response.getRiskLevel());
        assertEquals(0, response.getRiskScore());
    }

    @Test
    @DisplayName("A2. A QR image rotated by 90 degrees should still decode")
    void testRotatedQrImage() throws Exception {
        MockMultipartFile generatedFile = generateQrMockFile("https://example.com");
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(generatedFile.getBytes()));
        BufferedImage rotatedImage = new BufferedImage(image.getHeight(), image.getWidth(), BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                rotatedImage.setRGB(image.getHeight() - y - 1, x, image.getRGB(x, y));
            }
        }

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(rotatedImage, "png", output);
        MockMultipartFile rotatedFile = new MockMultipartFile("file", "rotated-qrcode.png", "image/png", output.toByteArray());

        QrAnalysisResponse response = qrSecurityService.analyzeQrImage(rotatedFile);

        assertEquals("https://example.com", response.getDecodedContent());
    }

    @Test
    @DisplayName("B. QR containing HTTP login URL should trigger URL Risk Engine rules")
    void testInsecureLoginUrlQr() throws Exception {
        MockMultipartFile file = generateQrMockFile("http://example.com/login");
        QrAnalysisResponse response = qrSecurityService.analyzeQrImage(file);

        assertEquals(QrContentType.URL, response.getContentType());
        assertEquals("http://example.com/login", response.getDecodedContent());
        assertTrue(response.getRiskScore() >= 20);
    }

    @Test
    @DisplayName("C. QR containing plain text should classify as TEXT content")
    void testPlainTextQr() throws Exception {
        MockMultipartFile file = generateQrMockFile("Hello, this is meeting notes.");
        QrAnalysisResponse response = qrSecurityService.analyzeQrImage(file);

        assertEquals(QrContentType.TEXT, response.getContentType());
        assertEquals("Hello, this is meeting notes.", response.getDecodedContent());
        assertEquals("LOW", response.getRiskLevel());
    }

    @Test
    @DisplayName("D. QR containing Wi-Fi configuration should classify as WIFI content")
    void testWifiQr() throws Exception {
        MockMultipartFile file = generateQrMockFile("WIFI:T:WPA;S:OfficeNet;P:SecretKey123;;");
        QrAnalysisResponse response = qrSecurityService.analyzeQrImage(file);

        assertEquals(QrContentType.WIFI, response.getContentType());
        assertTrue(response.getDecodedContent().contains("OfficeNet"));
    }

    @Test
    @DisplayName("E. Empty upload should throw BadRequestException")
    void testEmptyFileUpload() {
        MockMultipartFile emptyFile = new MockMultipartFile("file", "empty.png", "image/png", new byte[0]);
        assertThrows(BadRequestException.class, () -> qrSecurityService.analyzeQrImage(emptyFile));
    }

    @Test
    @DisplayName("F. Blank image with no QR code should throw BadRequestException")
    void testImageWithoutQr() throws Exception {
        BufferedImage blankImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(blankImage, "png", baos);

        MockMultipartFile noQrFile = new MockMultipartFile("file", "blank.png", "image/png", baos.toByteArray());
        assertThrows(BadRequestException.class, () -> qrSecurityService.analyzeQrImage(noQrFile));
    }

    @Test
    @DisplayName("G. analyzeAndSave persists safe metadata and associates with authenticated user")
    void testAnalyzeAndSave() throws Exception {
        MockMultipartFile file = generateQrMockFile("https://nexus.security");
        QrAnalysis savedEntity = new QrAnalysis(userA, 0, "LOW", "URL", List.of("Clean URL"), "Proceed with caution");
        savedEntity.setId(100L);

        when(mockQrRepository.save(any(QrAnalysis.class))).thenReturn(savedEntity);

        QrAnalysisResponse response = qrSecurityService.analyzeAndSave(file, "userA@nexus.com");
        assertEquals(100L, response.getId());
        assertEquals(QrContentType.URL, response.getContentType());
    }

    @Test
    @DisplayName("H. User history retrieval is paginated and scoped to authenticated user")
    void testUserHistoryScoping() {
        QrAnalysis analysisA = new QrAnalysis(userA, 10, "LOW", "URL", List.of("QR URL"), "Verify domain");
        analysisA.setId(50L);

        when(mockQrRepository.findByUserOrderByAnalyzedAtDesc(eq(userA), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(analysisA)));

        PageResponse<QrHistoryResponse> historyA = qrSecurityService.getUserHistory("userA@nexus.com", 0, 10);
        assertEquals(1, historyA.getContent().size());
        assertEquals("URL", historyA.getContent().get(0).getDecodedContentType());

        when(mockQrRepository.findByUserOrderByAnalyzedAtDesc(eq(userB), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        PageResponse<QrHistoryResponse> historyB = qrSecurityService.getUserHistory("userB@nexus.com", 0, 10);
        assertEquals(0, historyB.getContent().size());
    }

    @Test
    @DisplayName("I. Strict Tenant Isolation: User B cannot access User A's QR record by ID (returns 404)")
    void testTenantIsolationGetById() {
        QrAnalysis recordA = new QrAnalysis(userA, 25, "LOW", "WIFI", List.of("Insecure Open Wi-Fi"), "Avoid connecting");
        recordA.setId(99L);

        when(mockQrRepository.findByIdAndUser(99L, userA)).thenReturn(Optional.of(recordA));
        when(mockQrRepository.findByIdAndUser(99L, userB)).thenReturn(Optional.empty());

        QrHistoryResponse responseA = qrSecurityService.getAnalysisById(99L, "userA@nexus.com");
        assertNotNull(responseA);
        assertEquals(99L, responseA.getId());
        assertEquals("WIFI", responseA.getDecodedContentType());

        assertThrows(ResourceNotFoundException.class, () -> qrSecurityService.getAnalysisById(99L, "userB@nexus.com"));
    }
}
