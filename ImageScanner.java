
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ImageScanner {

    public List<File> scanDirectory(File directory) {

        List<File> images = new ArrayList<>();

        if (directory == null || !directory.exists() || !directory.isDirectory()) {
            return images;
        }

        File[] files = directory.listFiles();

        if (files == null) {
            return images;
        }

        for (File file : files) {

            if (file.isDirectory()) {

                images.addAll(scanDirectory(file));

            }
            else if (isSupportedImage(file)) {

                images.add(file);
            }
            
        }

        return images;
    }

    // Vérifier si l'extension est PNG, JPG ou JPEG
    private boolean isSupportedImage(File file) {

        String name = file.getName().toLowerCase(Locale.ROOT);

        return name.endsWith(".png")
                || name.endsWith(".jpg")
                || name.endsWith(".jpeg");
    }
}
