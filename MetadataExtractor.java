import java.io.File;
import java.util.List;
import Model.MetadataInfo;

public interface MetadataExtractor {
    MetadataInfo extract(File file);
    boolean supports(File file);
    List<String> getSupportedFormats();
}
