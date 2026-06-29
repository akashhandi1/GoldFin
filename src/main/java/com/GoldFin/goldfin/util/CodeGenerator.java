package com.GoldFin.goldfin.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Generates QR codes and barcodes as PNG byte arrays / Base64 data URIs using ZXing.
 */
@Component
public class CodeGenerator {

    public byte[] qrCodePng(String content, int size) {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            hints.put(EncodeHintType.MARGIN, 1);
            BitMatrix matrix = new MultiFormatWriter()
                    .encode(content, BarcodeFormat.QR_CODE, size, size, hints);
            return toPng(matrix);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate QR code", e);
        }
    }

    public byte[] barcodePng(String content, int width, int height) {
        try {
            BitMatrix matrix = new MultiFormatWriter()
                    .encode(content, BarcodeFormat.CODE_128, width, height);
            return toPng(matrix);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate barcode", e);
        }
    }

    public String qrCodeDataUri(String content, int size) {
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(qrCodePng(content, size));
    }

    public String barcodeDataUri(String content, int width, int height) {
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(barcodePng(content, width, height));
    }

    private byte[] toPng(BitMatrix matrix) throws Exception {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return out.toByteArray();
        }
    }
}
