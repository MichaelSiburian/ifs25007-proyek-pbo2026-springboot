package org.delcom.ifs25007springbootdelshare.usecase;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Random;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class ImageShrinkerTest {

    private static byte[] image(int w, int h, String format, int type, boolean noise) throws IOException {
        BufferedImage img = new BufferedImage(w, h, type);
        if (noise) {
            Random random = new Random(7);
            for (int x = 0; x < w; x++) {
                for (int y = 0; y < h; y++) {
                    img.setRGB(x, y, 0xFF000000 | random.nextInt(0xFFFFFF));
                }
            }
        } else {
            Graphics2D g = img.createGraphics();
            g.setPaint(new GradientPaint(0, 0, Color.RED, w, h, Color.BLUE));
            g.fillRect(0, 0, w, h);
            g.dispose();
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, format, out);
        return out.toByteArray();
    }

    private static BufferedImage decode(byte[] data) throws IOException {
        return ImageIO.read(new ByteArrayInputStream(data));
    }

    @Test
    void otherFormatsAndUnreadableDataAreLeftAlone() throws IOException {
        byte[] fake = {1, 2, 3};
        assertSame(fake, ImageShrinker.shrink("gif", fake));
        assertSame(fake, ImageShrinker.shrink("webp", fake));
        assertSame(fake, ImageShrinker.shrink("png", fake));
        byte[] truncated = Arrays.copyOf(image(1000, 3000, "png", BufferedImage.TYPE_INT_ARGB, false), 40);
        assertSame(truncated, ImageShrinker.shrink("png", truncated));
    }

    @Test
    void smallImagesAreKept() throws IOException {
        byte[] small = image(200, 100, "png", BufferedImage.TYPE_INT_ARGB, false);
        assertSame(small, ImageShrinker.shrink("png", small));
    }

    @Test
    void largeImagesAreScaledDownToMaxSide() throws IOException {
        BufferedImage png = decode(ImageShrinker.shrink("png",
                image(1000, 3000, "png", BufferedImage.TYPE_INT_ARGB, false)));
        assertEquals(1600, png.getHeight());
        assertEquals(533, png.getWidth());

        byte[] jpg = image(2400, 1800, "jpg", BufferedImage.TYPE_INT_RGB, false);
        BufferedImage shrunk = decode(ImageShrinker.shrink("jpg", jpg));
        assertEquals(1600, shrunk.getWidth());
        assertEquals(1200, shrunk.getHeight());
        assertEquals(1600, decode(ImageShrinker.shrink("jpeg", jpg)).getWidth());
    }

    @Test
    void heavyImagesWithinMaxSideAreReencodedWithoutResizing() throws IOException {
        byte[] noisy = image(800, 800, "png", BufferedImage.TYPE_INT_ARGB, true);
        assertTrue(noisy.length > ImageShrinker.KEEP_BYTES);
        BufferedImage out = decode(ImageShrinker.shrink("png", noisy));
        assertEquals(800, out.getWidth());
        assertEquals(800, out.getHeight());
    }
}
