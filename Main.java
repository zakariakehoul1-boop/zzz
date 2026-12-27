
import java.io.File;
import java.util.List;
import java.nio.charset.StandardCharsets;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import Model.MetadataInfo;
import Model.ImageInfo;
import Model.StegoHistory;
import Model.SteganoRecord;


public class Main {

    public static void main(String[] args) {
        Main app = new Main();
        app.run(args);
    }

    public void run(String[] args) {
        parseArguments(args);
    }

    public void parseArguments(String[] args) {

        if (args.length == 0) {
            System.out.println("Parametres manquants.");
            System.out.println("Tapez -h ou --help pour obtenir de l'aide.");
            return;
        }

        switch (args[0]) {

            case "-h":
            case "--help":
                displayHelp();
                break;

            case "-history":
            case "--history":
                if (args.length != 1) {
                    System.out.println("Utilisation : java -jar cli.jar -history");
                    return;
                }
                displayHistory();
                break;

            case "-d":

                if (args.length > 2) {
                    System.out.println("Utilisation : java -jar cli.jar -d <dossier>");
                    return;
                }

                String directoryPath = (args.length == 1) ? "." : args[1];

                File directory = new File(directoryPath);

                ImageScanner scanner = new ImageScanner();

                try {

                    List<File> images = scanner.scanDirectory(directory);

                    if (images.isEmpty()) {
                        System.out.println("Aucune image trouvee.");
                        return;
                    }

                    System.out.println("Nombre d'images trouvees : " + images.size());

                    ExifMetadata extractor = new ExifMetadata();

                    for (File image : images) {

                        System.out.println("\n================================");
                        System.out.println("Image : " + image.getName());
                        System.out.println("================================");

                        MetadataInfo info = extractor.extract(image);

                        System.out.println(info);
                    }

                } catch (Exception e) {
                    System.out.println("Erreur : " + e.getMessage());
                }

                break;

            case "-f":

                if (args.length < 2) {
                    System.out.println("Utilisation :");
                    System.out.println("java -jar cli.jar -f <fichier>");
                    System.out.println("java -jar cli.jar -f <fichier> -s <message>");
                    System.out.println("java -jar cli.jar -f <fichier> -e");
                    return;
                }

                File file = new File(args[1]);

                if (!file.isFile()) {
                    System.out.println("Fichier introuvable : " + file.getPath());
                    return;
                }

                // CAS 1 : Extraction des métadonnées
                if (args.length == 2) {

                    try {
                        ExifMetadata extractor = new ExifMetadata();

                        MetadataInfo info = extractor.extract(file);

                        System.out.println("Image : " + file.getName());
                        System.out.println("Metadonnees :");
                        System.out.println(info);

                    } catch (Exception e) {
                        System.out.println("Erreur : " + e.getMessage());
                    }

                }

                // CAS 2 : Encodage d'un message
                else if (args.length == 4 && args[2].equals("-s")) {

                    String message = args[3];

                    try {

                        if (message.isEmpty()) {
                            throw new IllegalArgumentException(
                                "Le message ne peut pas etre vide."
                            );
                        }

                        // Charger l'image
                        BufferedImage image = ImageIO.read(file);

                        if (image == null) {
                            throw new IllegalArgumentException(
                                "Format d'image invalide."
                            );
                        }

                        // Récupérer le format du fichier
                        String fileName = file.getName();
                        int extensionIndex = fileName.lastIndexOf('.');

                        if (extensionIndex == -1) {
                            throw new IllegalArgumentException(
                                "Extension de fichier manquante."
                            );
                        }

                        String format = fileName.substring(
                            extensionIndex + 1
                        ).toLowerCase();

                        // Créer ImageInfo
                        ImageInfo imageInfo = new ImageInfo(
                            file,
                            format,
                            image
                        );

                        // Convertir le message en bytes UTF-8
                        byte[] messageBytes = message.getBytes(
                            StandardCharsets.UTF_8
                        );

                        // Créer le fichier de sortie
                        String outputName =
                            fileName.substring(0, extensionIndex)
                            + "_cachee.png";

                        File outputFile = new File(
                            file.getParentFile(),
                            outputName
                        );

                        // Appeler l'encodeur
                        SteganographieEncoder encoder =
                            new SteganographieEncoder();

                        encoder.encode(
                            file,
                            outputFile,
                            imageInfo,
                            messageBytes,
                            false
                        );

                        // Enregistrer l'image de sortie dans l'historique persistant.
                        StegoHistory history = new StegoHistory();
                        history.addRecord(
                            new SteganoRecord(outputFile.getAbsolutePath())
                        );

                        System.out.println("Encodage termine avec succes.");
                        System.out.println(
                            "Image creee : " + outputFile.getAbsolutePath()
                        );
                        System.out.println("Image ajoutee a l'historique.");

                    } catch (Exception e) {
                        System.out.println("Erreur : " + e.getMessage());
                    }

                }

                // CAS 3 : Décodage d'un message
                else if (args.length == 3 && args[2].equals("-e")) {

                    try {

                        SteganographieDecoder decoder =
                            new SteganographieDecoder();

                        String message = decoder.decode(file);

                        System.out.println("Message extrait :");
                        System.out.println(message);

                    } catch (Exception e) {
                        System.out.println("Erreur : " + e.getMessage());
                    }

                }

                // CAS 4 : Arguments incorrects
                else {
                    System.out.println("Parametres invalides.");
                    System.out.println("Tapez -h pour obtenir de l'aide.");
                }

                break;

            default:
                System.out.println("Option inconnue.");
                System.out.println("Tapez -h ou --help pour obtenir de l'aide.");
        }
    }

    /** Affiche les enregistrements SteganoRecord sauvegardes dans history.txt. */
    private void displayHistory() {
        try {
            StegoHistory history = new StegoHistory();
            List<SteganoRecord> records = history.getRecords();

            System.out.println("========== HISTORIQUE DES IMAGES ==========");
            if (records.isEmpty()) {
                System.out.println("Aucun enregistrement dans l'historique.");
                return;
            }

            for (int i = 0; i < records.size(); i++) {
                SteganoRecord record = records.get(i);
                System.out.println("\nEnregistrement " + (i + 1));
                System.out.println("Image : " + record.getPath());
                System.out.println("Date  : " + record.getDate());
            }
            System.out.println("\nNombre total : " + records.size());
        } catch (Exception e) {
            System.out.println("Impossible de consulter l'historique : " + e.getMessage());
        }
    }

    private void displayHelp() {

        System.out.println("Modes d'utilisation :");

        System.out.println(
            "java -jar cli.jar -d <dossier> : parcourir et extraire les metadonnees."
        );

        System.out.println(
            "java -jar cli.jar -f <fichier> : extraire les metadonnees."
        );

        System.out.println(
            "java -jar cli.jar -h ou --help : afficher l'aide."
        );

        System.out.println(
            "java -jar cli.jar -history : consulter l'historique des images."
        );

        System.out.println(
            "java -jar cli.jar -f <fichier> -s <message> : cacher un message."
        );

        System.out.println(
            "java -jar cli.jar -f <fichier> -e : extraire un message cache."
        );
    }
}
