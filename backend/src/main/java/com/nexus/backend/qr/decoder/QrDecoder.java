package com.nexus.backend.qr.decoder;

import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.nexus.backend.exception.BadRequestException;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Map;

@Component
public class QrDecoder {

    /**
     * Decodes QR code image safely in memory without storing files on disk.
     * Throws BadRequestException if image is invalid or contains no readable QR code.
     */
    public String decodeQrCode(InputStream imageInputStream) {
        try {
            BufferedImage bufferedImage = ImageIO.read(imageInputStream);
            if (bufferedImage == null) {
                throw new BadRequestException("Uploaded file is not a supported image format (JPEG, PNG, WebP, GIF).");
            }

            // Defense-in-depth: Prevent image decompression bomb (pixel flood) resource exhaustion
            if (bufferedImage.getWidth() > 4096 || bufferedImage.getHeight() > 4096) {
                throw new BadRequestException("Image dimensions (" + bufferedImage.getWidth() + "x" + bufferedImage.getHeight() 
                        + ") exceed the maximum allowable bounds of 4096x4096 pixels.");
            }

                LuminanceSource source = new BufferedImageLuminanceSource(bufferedImage);

            // Enable pure and standard barcode reading hints
            Map<DecodeHintType, Object> hints = Map.of(
                    DecodeHintType.TRY_HARDER, Boolean.TRUE,
                    DecodeHintType.POSSIBLE_FORMATS, java.util.List.of(BarcodeFormat.QR_CODE)
            );

                Result result = decodeWithOrientationAndPolarityFallbacks(source, hints);
            if (result == null || result.getText() == null || result.getText().trim().isEmpty()) {
                throw new BadRequestException("No readable QR code was detected in the uploaded image.");
            }

            return result.getText().trim();

        } catch (NotFoundException e) {
            throw new BadRequestException("No QR code was found in the uploaded image. Please ensure the QR code is clear and in focus.");
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new BadRequestException("Failed to decode uploaded image: " + e.getMessage());
        }
    }

    private Result decodeWithOrientationAndPolarityFallbacks(
            LuminanceSource source,
            Map<DecodeHintType, Object> hints) throws NotFoundException {
        LuminanceSource rotatedSource = source;

        for (int rotation = 0; rotation < 4; rotation++) {
            for (LuminanceSource candidate : java.util.List.of(rotatedSource, rotatedSource.invert())) {
                try {
                    BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(candidate));
                    return new MultiFormatReader().decode(bitmap, hints);
                } catch (NotFoundException ignored) {
                }
            }
            rotatedSource = rotatedSource.rotateCounterClockwise();
        }

        throw NotFoundException.getNotFoundInstance();
    }
}
