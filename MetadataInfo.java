package Model ;
import java.util.Map ;
import java.util.HashMap ;
import java.util.Iterator ;

public class MetadataInfo {

    private final Map< String , Object > metadata = new HashMap<>();


public Map<String , Object> getMetadata(){
    return new HashMap<>(metadata) ;
}

public void addMetadata(String key , Object obj){
   if (key == null || key.isBlank()){
    throw new IllegalArgumentException("clé invalide !");
   }
   
    metadata.put(key , obj) ;
}

public Object getValue(String key){
    return metadata.get(key);
}

@Override
public String toString(){
    return metadata.toString() ;
}

public boolean containsKey(String key){
    return metadata.containsKey(key);

}

public boolean isEmpty(){
    return metadata.isEmpty() ;
}
public int getMetadataCount(){
    return metadata.size() ;
}


}