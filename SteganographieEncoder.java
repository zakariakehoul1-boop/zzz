

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;
import Model.ImageInfo;

public class SteganographieEncoder extends AbstractSteganographie {

    private static final int MODE_NORMAL = 0;
    private static final int MODE_ENCRYPTED = 1;

    public SteganographieEncoder() {
        super("ZZZ", 8, new SteganographieValidator());
    }

    public void encode(File inputFile, File outputFile,
                       ImageInfo imageInfo, byte[] message,
                       boolean encrypted) throws IOException {

      
        if (inputFile == null || outputFile == null || message == null) {
            throw new IllegalArgumentException("Parametres invalides.");
        }

        
        if (!SteganographieValidator.isValid(
                inputFile, imageInfo, message)) {

            throw new IllegalArgumentException(
                "Image incompatible ou capacite insuffisante."
            );
        }

       
        BufferedImage image = ImageIO.read(inputFile);

        
        if (containsMessage(image)) {
            throw new IllegalArgumentException(
                "Cette image contient deja un message cache."
            );
        }

       
        byte[] data = buildData(message, encrypted);

      
        long totalPixels = (long) image.getWidth() * image.getHeight();

        if ((long) data.length * 4 > totalPixels) {
            throw new IllegalArgumentException(
                "L'image est trop petite."
            );
        }



int pixelIndex = 0;

for (byte b : data) {
    writeByte(image, pixelIndex, b);
    pixelIndex += 4;
}
            
        

        // 8. Enregistrer obligatoirement en PNG.
        if (!ImageIO.write(image, "png", outputFile)) {
            throw new IOException("Impossible d'enregistrer l'image.");
        }
    }

    
    private byte[] buildData(byte[] message, boolean encrypted)
            throws IOException {

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        DataOutputStream output = new DataOutputStream(buffer);

        // Signature : 3 octets.
        output.write(signature.getBytes(StandardCharsets.US_ASCII));

        output.writeByte(encrypted ? MODE_ENCRYPTED : MODE_NORMAL);

        output.writeInt(message.length);

        output.write(message);

        output.flush();

        return buffer.toByteArray();
    }

    
    public boolean containsMessage(BufferedImage image) {

    if (image == null || (long) image.getWidth() * image.getHeight() <= 12) {
        return false;
    }

    byte[] signatureBytes = signature.getBytes(StandardCharsets.US_ASCII);

    int pixelIndex = 0;

    for (byte expected : signatureBytes) {

        byte nouveau = readByte(image, pixelIndex);

        if (nouveau != expected) {
            return false;
        }

        pixelIndex += 4;
    }

    return true;
}
}
