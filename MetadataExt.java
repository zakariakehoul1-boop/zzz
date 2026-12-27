import java.util.List ;
import java.io.File ;
import Model.MetadataInfo ;

public interface MetadataExt{

public MetadataInfo extract(File file);
public boolean supports(File file);
public List<String> getSupportedFormats();
}