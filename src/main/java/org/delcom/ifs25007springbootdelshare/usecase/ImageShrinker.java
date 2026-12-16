package org.delcom.ifs25007springbootdelshare.usecase;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

/**
 * Mengecilkan foto JPG/PNG yang besar (sisi terpanjang maksimal {@value #MAX_SIDE} px) agar muat di penyimpanan
 * database gratis. Format lain, foto kecil, dan berkas yang tidak bisa dibaca dikembalikan apa adanya.
 */
final class ImageShrinker {

    static final int MAX_SIDE = 1600;
    static final int KEEP_BYTES = 400 * 1024;
    private static final float JPEG_QUALITY = 0.82f;

    private ImageShrinker() {}

    static byte[] shrink(String ext, byte[] data) {
        boolean png = ext.equals("png");
        if (!png && !ext.equals("jpg") && !ext.equals("jpeg")) {
            return data;
        }
        try {
            BufferedImage src = ImageIO.read(new ByteArrayInputStream(data));
            if (src == null) {
                return data;
            }
            int longest = Math.max(src.getWidth(), src.getHeight());
            if (longest <= MAX_SIDE && data.length <= KEEP_BYTES) {
                return data;
            }
            double scale = Math.min(1.0, (double) MAX_SIDE / longest);
            int width = Math.max(1, (int) Math.round(src.getWidth() * scale));
            int height = Math.max(1, (int) Math.round(src.getHeight() * scale));
            BufferedImage out = new BufferedImage(width, height,
                    png ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);
            Graphics2D g = out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(src, 0, 0, width, height, null);
            g.dispose();
            return png ? write(out, "png", null) : write(out, "jpeg", JPEG_QUALITY);
        } catch (IOException e) {
            return data;
        }
    }

    private static byte[] write(BufferedImage image, String format, Float quality) throws IOException {
        ImageWriter writer = ImageIO.getImageWritersByFormatName(format).next();
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                ImageOutputStream stream = ImageIO.createImageOutputStream(bytes)) {
            ImageWriteParam param = writer.getDefaultWriteParam();
            if (quality != null) {
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality(quality);
            }
            writer.setOutput(stream);
            writer.write(null, new IIOImage(image, null, null), param);
            stream.flush();
            return bytes.toByteArray();
        } finally {
            writer.dispose();
        }
    }
}
