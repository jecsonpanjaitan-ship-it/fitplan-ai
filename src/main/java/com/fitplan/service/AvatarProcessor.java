package com.fitplan.service;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

/**
 * Mengubah foto unggahan menjadi JPEG persegi 256 px. Dibaca ulang lewat ImageIO, jadi file yang
 * bukan gambar (atau gambar yang disisipi data lain) ditolak, dan hasilnya selalu JPEG bersih.
 */
public final class AvatarProcessor {

    public static final int SIZE = 256;
    public static final int MAX_BYTES = 3 * 1024 * 1024;
    private static final long MAX_PIXELS = 25_000_000L;

    private AvatarProcessor() {
    }

    public static byte[] toSquareJpeg(byte[] input) {
        if (input == null || input.length == 0) {
            throw new IllegalArgumentException("Pilih file foto dulu.");
        }
        if (input.length > MAX_BYTES) {
            throw new IllegalArgumentException("Ukuran foto maksimal 3 MB.");
        }
        BufferedImage source = read(input);
        int side = Math.min(source.getWidth(), source.getHeight());
        int x = (source.getWidth() - side) / 2;
        int y = (source.getHeight() - side) / 2;

        BufferedImage out = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, SIZE, SIZE);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(source, 0, 0, SIZE, SIZE, x, y, x + side, y + side, null);
        } finally {
            g.dispose();
        }
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            if (!ImageIO.write(out, "jpg", bytes)) {
                throw new IllegalArgumentException("Foto tidak bisa diproses.");
            }
            return bytes.toByteArray();
        } catch (IOException e) {
            throw new IllegalArgumentException("Foto tidak bisa diproses.");
        }
    }

    private static BufferedImage read(byte[] input) {
        try (ImageInputStream stream = ImageIO.createImageInputStream(new ByteArrayInputStream(input))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) {
                throw notImage();
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(stream, true, true);
                long pixels = (long) reader.getWidth(0) * reader.getHeight(0);
                if (pixels <= 0 || pixels > MAX_PIXELS) {
                    throw new IllegalArgumentException("Resolusi foto terlalu besar. Pakai foto yang lebih kecil.");
                }
                return reader.read(0);
            } finally {
                reader.dispose();
            }
        } catch (IOException | RuntimeException e) {
            if (e instanceof IllegalArgumentException iae) {
                throw iae;
            }
            throw notImage();
        }
    }

    private static IllegalArgumentException notImage() {
        return new IllegalArgumentException("File bukan gambar yang didukung. Gunakan JPG atau PNG.");
    }
}
