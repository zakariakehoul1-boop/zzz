STEGO - Projet Java

Prerequis : JDK 21 (ou version recente) et metadata-extractor-2.22.0.jar dans Lib/.

Compilation depuis la racine MonProjet (CMD Windows) :
  javac -encoding UTF-8 -cp "Lib/*" -d build -sourcepath Source Source\Main.java Source\InterfaceGraphique.java

Lancement graphique :
  java -cp "build;Lib/*" InterfaceGraphique

Lancement CLI :
  java -cp "build;Lib/*" Main -h

Exemples CLI :
  java -cp "build;Lib/*" Main -f "C:\\Images\\photo.jpg"
  java -cp "build;Lib/*" Main -f "C:\\Images\\photo.png" -s "Hello"
  java -cp "build;Lib/*" Main -f "C:\\Images\\photo_cachee.png" -e
  java -cp "build;Lib/*" Main -d "C:\\Images"

L'historique persistant est stocke dans history.txt dans le repertoire de lancement.
Les metadonnees EXIF sont extraites avec metadata-extractor. Une image PNG sans EXIF peut
legitimement ne retourner aucune metadonnee EXIF.

La steganographie actuelle stocke le message dans les 2 bits de poids faible du canal alpha.
Le format de sortie est PNG afin de conserver les donnees.
Le mode chiffre n'implemente pas de chiffrement : ne pas utiliser encrypted=true comme
si un chiffrement etait effectif.
