

import java.io.File;
import java.io.IOException;
import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;
import Model.ImageInfo;

public class SteganographieValidator {

    private static final int RESERVED_PIXELS = 32;

    public static boolean isValid(File file, ImageInfo imageInfo,
                                  String message) {

        if (message == null) {
            return false;
        }

        byte[] messageBytes = message.getBytes(StandardCharsets.UTF_8);

        return isValid(file, imageInfo, messageBytes);
    }

    public static boolean isValid(File file, ImageInfo imageInfo,
                                  byte[] message) {

        if (file == null || !file.isFile()
                || imageInfo == null || message == null) {
            return false;
        }

        try {
            BufferedImage image = ImageIO.read(file);

            if (image == null || !imageInfo.hasAlpha()) {
                return false;
            }

            long totalPixels = imageInfo.getNbPixel();

            long requiredPixels = RESERVED_PIXELS
                                + (long) message.length * 4;

            return totalPixels >= requiredPixels;

        } catch (IOException e) {
            return false;
        }
    }
}