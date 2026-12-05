package com.fitplan.service;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AvatarProcessorTest {

    private static byte[] png(int w, int h) throws Exception {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "png", out);
        return out.toByteArray();
    }

    @Test
    void wideImageBecomesSquare256Jpeg() throws Exception {
        byte[] result = AvatarProcessor.toSquareJpeg(png(800, 300));
        BufferedImage img = ImageIO.read(new ByteArrayInputStream(result));
        assertEquals(AvatarProcessor.SIZE, img.getWidth());
        assertEquals(AvatarProcessor.SIZE, img.getHeight());
        assertEquals((byte) 0xFF, result[0]);
        assertEquals((byte) 0xD8, result[1]);
    }

    @Test
    void smallImageIsAccepted() throws Exception {
        assertTrue(AvatarProcessor.toSquareJpeg(png(40, 40)).length > 0);
    }

    @Test
    void nonImageIsRejected() {
        byte[] text = "ini bukan gambar".getBytes();
        assertThrows(IllegalArgumentException.class, () -> AvatarProcessor.toSquareJpeg(text));
    }

    @Test
    void emptyAndOversizedAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> AvatarProcessor.toSquareJpeg(new byte[0]));
        assertThrows(IllegalArgumentException.class,
                () -> AvatarProcessor.toSquareJpeg(new byte[AvatarProcessor.MAX_BYTES + 1]));
    }
}
