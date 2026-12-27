package Model ;
import java.io.File ;
import javax.imageio.ImageIO ;
import java.awt.image.BufferedImage ;
import java.util.Date ;
import java.io.IOException ;

public class ImageInfo {

    private final File fichier ;
    private final String format ;
    private final long size ;
    private final String nom ;
    private final Date lastmodified ;
    private final int longueur ;
    private final int hauteur ;
    private final boolean hasalpha ;

    public ImageInfo(File fichier , String format , BufferedImage image){

        this.fichier = fichier ;
        this.format = format ;
        this.nom = fichier.getName();
        this.size = fichier.length();
        this.lastmodified = new Date(fichier.lastModified());
        this.hauteur = image.getHeight();
        this.longueur = image.getWidth();
        this.hasalpha =image.getColorModel().hasAlpha();

    }

    public File getFile(){
        return this.fichier ;
    }

    public long getNbPixel() {
        return (long) this.longueur * this.hauteur ;
    }

    public String getFormat(){
        return this.format ;
    }

    public long getSize(){
        return this.size ;
    }

    public Date getLastmodified(){
        return new Date(fichier.lastModified()) ;
    }

    public int getWidth(){
        return longueur ;
    }

    public int getHeight(){
        return hauteur ;
    }

    public boolean hasAlpha(){
        return hasalpha ;
    }


}