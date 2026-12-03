package com.chjcfcaloc2020.lostfound.media.service;

import com.chjcfcaloc2020.lostfound.common.exception.InvalidImageException;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;

@Component
public class ImageSanitizer {

    private static final Set<String> ALLOWED_FORMATS = Set.of("jpeg", "png");
    private static final long MAX_PIXELS = 20_000_000L;   // chặn "ảnh bom"
    private static final int MAX_SIDE = 2048;

    public record SanitizedImage(byte[] bytes, String contentType, String extension) {
    }

    public SanitizedImage sanitize(byte[] original) {
        int width;
        int height;

        // Bước 1: đọc kích thước từ header, chưa giải mã toàn bộ ảnh
        try (ImageInputStream in = ImageIO.createImageInputStream(new ByteArrayInputStream(original))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
            if (!readers.hasNext()) {
                throw new InvalidImageException("Chỉ hỗ trợ ảnh JPEG và PNG");
            }
            ImageReader reader = readers.next();
            try {
                if (!ALLOWED_FORMATS.contains(reader.getFormatName().toLowerCase(Locale.ROOT))) {
                    throw new InvalidImageException("Chỉ hỗ trợ ảnh JPEG và PNG");
                }
                reader.setInput(in);
                width = reader.getWidth(0);
                height = reader.getHeight(0);
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw new InvalidImageException("Không thể đọc file ảnh");
        }

        if ((long) width * height > MAX_PIXELS) {
            throw new InvalidImageException("Kích thước ảnh quá lớn");
        }

        // Bước 2: giải mã, xoay theo EXIF, thu nhỏ, mã hóa lại (loại bỏ metadata)
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            var builder = Thumbnails.of(new ByteArrayInputStream(original));
            if (width > MAX_SIDE || height > MAX_SIDE) {
                builder.size(MAX_SIDE, MAX_SIDE);
            } else {
                builder.scale(1.0);   // không phóng to ảnh nhỏ
            }
            builder.outputFormat("jpg").outputQuality(0.85).toOutputStream(out);
            return new SanitizedImage(out.toByteArray(), "image/jpeg", "jpg");
        } catch (IOException | RuntimeException e) {
            throw new InvalidImageException("Ảnh không hợp lệ hoặc bị hỏng");
        }
    }
}