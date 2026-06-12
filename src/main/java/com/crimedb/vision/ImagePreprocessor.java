package com.crimedb.vision;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Path;

public class ImagePreprocessor {
    public double[] toFeatureVector(Path imagePath) throws Exception {
        BufferedImage source = ImageIO.read(imagePath.toFile());
        if (source == null) {
            throw new IllegalArgumentException("Selected file is not a readable image.");
        }
        BufferedImage scaled = new BufferedImage(32, 32, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g = scaled.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(source, 0, 0, 32, 32, null);
        g.dispose();

        double[] vector = new double[32 * 32];
        int index = 0;
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 32; x++) {
                int gray = scaled.getRGB(x, y) & 0xff;
                vector[index++] = gray / 255.0;
            }
        }
        return vector;
    }
}
