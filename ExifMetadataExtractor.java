import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import Model.MetadataInfo;
import com.drew.imaging.ImageMetadataReader;
import com.drew.imaging.ImageProcessingException;
import com.drew.metadata.Directory;
import com.drew.metadata.Metadata;
import com.drew.metadata.Tag;

/** Extraction des metadonnees EXIF/GPS via metadata-extractor. */
public class ExifMetadataExtractor implements MetadataExtractor {
    @Override public MetadataInfo extract(File file) {
        if (!supports(file)) throw new IllegalArgumentException("Image PNG ou JPEG requise.");
        MetadataInfo result = new MetadataInfo();
        try {
            Metadata metadata = ImageMetadataReader.readMetadata(file);
            for (Directory directory : metadata.getDirectories()) {
                String name = directory.getName();
                if (name.toLowerCase(Locale.ROOT).contains("exif") || name.equals("GPS")) {
                    for (Tag tag : directory.getTags())
                        result.addMetadata(name + "." + tag.getTagName(), tag.getDescription());
                }
            }
        } catch (ImageProcessingException | IOException e) {
            throw new IllegalStateException("Lecture des metadonnees impossible : " + e.getMessage(), e);
        }
        return result;
    }
    @Override public boolean supports(File file) {
        if (file == null || !file.isFile()) return false;
        String n = file.getName().toLowerCase(Locale.ROOT);
        return n.endsWith(".png") || n.endsWith(".jpg") || n.endsWith(".jpeg");
    }
    @Override public List<String> getSupportedFormats() { return List.of(".png", ".jpg", ".jpeg"); }
}
