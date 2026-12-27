
import java.io.File;
import java.io.IOException;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.Locale;

public class ImageLoader {


    public boolean isValidImage(File file) {

        if (file == null || !file.exists() || !file.isFile()) {
            return false;
        }

        String name = file.getName().toLowerCase(Locale.ROOT);

        if (!name.endsWith(".jpg")
                && !name.endsWith(".jpeg")
                && !name.endsWith(".png")) {
            return false;
        }

        try {
            return ImageIO.read(file) != null;
        } catch (IOException e) {
            return false;
        }
    }

    public BufferedImage loadImage(File file) throws IOException {

        if (!isValidImage(file)) {
            throw new IllegalArgumentException("Image invalide ou format non supporté.");
        }

        return ImageIO.read(file);
    }
}
