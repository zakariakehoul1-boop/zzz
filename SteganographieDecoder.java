


import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;

public class SteganographieDecoder extends AbstractSteganographie {

    public SteganographieDecoder() {
        super("ZZZ", 8, new SteganographieValidator());
    }

    public String decode(File inputFile) throws IOException {

        // 1. Vérifier le fichier
        if (inputFile == null || !inputFile.isFile()) {
            throw new IllegalArgumentException("Fichier invalide.");
        }

        BufferedImage image = ImageIO.read(inputFile);

        if (image == null || !image.getColorModel().hasAlpha()) {
            throw new IllegalArgumentException("Image invalide ou sans canal Alpha.");
        }

        // 2. Vérifier que l'image possède assez de pixels
        long totalPixels = (long) image.getWidth() * image.getHeight();

        if (totalPixels < headerSize * 4L) {
            throw new IllegalArgumentException("Image trop petite.");
        }

        // 3. Vérifier la signature ZZZ
        int pixelIndex = 0;

        byte[] signatureBytes = new byte[3];

        for (int i = 0; i < signatureBytes.length; i++) {
            signatureBytes[i] = readByte(image, pixelIndex);
            pixelIndex += 4;
        }

        String imageSignature =
                new String(signatureBytes, StandardCharsets.US_ASCII);

        if (!imageSignature.equals(signature)) {
            throw new IllegalArgumentException("Aucun message reconnu dans cette image.");
        }

        // 4. Lire le mode
        int mode = readByte(image, pixelIndex) & 0xFF;
        pixelIndex += 4;

        // 5. Lire la longueur (4 octets)
        long length = 0;

        for (int i = 0; i < 4; i++) {
            length = (length << 8) | (readByte(image, pixelIndex) & 0xFFL);
            pixelIndex += 4;
        }

        // 6. Vérifier que la longueur tient dans l'image
        long availablePixels = totalPixels - headerSize * 4L;

        if (length > availablePixels / 4) {
            throw new IllegalArgumentException("Longueur du message invalide.");
        }

        if (length > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Message trop volumineux.");
        }

        // 7. Récupérer le message
        byte[] messageBytes = new byte[(int) length];

        for (int i = 0; i < messageBytes.length; i++) {
            messageBytes[i] = readByte(image, pixelIndex);
            pixelIndex += 4;
        }

        // 8. Vérifier le mode
        if (mode == 1) {
            throw new IllegalArgumentException(
                "Le message est chiffré : une clé est nécessaire pour le déchiffrer."
            );
        }

        if (mode != 0) {
            throw new IllegalArgumentException("Mode de message inconnu.");
        }

        // 9. Convertir les octets en texte
        return new String(messageBytes, StandardCharsets.UTF_8);
    }
}
