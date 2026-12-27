package Model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/** Historique persistant des images dans lesquelles un message a ete cache. */
public class StegoHistory {
    private final List<SteganoRecord> records = new ArrayList<>();
    private final Path historyFile;

    public StegoHistory() { this(Path.of("history.txt")); }

    public StegoHistory(Path historyFile) {
        if (historyFile == null) throw new IllegalArgumentException("Fichier d'historique invalide.");
        this.historyFile = historyFile;
        loadHistory();
    }

    public synchronized void addRecord(SteganoRecord record) {
        if (record == null) throw new IllegalArgumentException("Enregistrement invalide.");
        for (SteganoRecord current : records) {
            if (current.getPath().equals(record.getPath())) return;
        }
        records.add(record);
        saveHistory();
    }

    public synchronized List<SteganoRecord> getRecords() {
        return new ArrayList<>(records);
    }

    public synchronized void loadHistory() {
        records.clear();
        if (!Files.exists(historyFile)) return;
        try {
            for (String line : Files.readAllLines(historyFile, StandardCharsets.UTF_8)) {
                String[] fields = line.split("\\|", 2);
                if (fields.length != 2) continue;
                try {
                    String path = new String(Base64.getDecoder().decode(fields[0]), StandardCharsets.UTF_8);
                    records.add(new SteganoRecord(path, LocalDateTime.parse(fields[1])));
                } catch (RuntimeException ignored) { /* Ignore les lignes corrompues. */ }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de charger l'historique.", e);
        }
    }

    public synchronized void saveHistory() {
        List<String> lines = new ArrayList<>();
        for (SteganoRecord record : records) {
            String path = Base64.getEncoder().encodeToString(record.getPath().getBytes(StandardCharsets.UTF_8));
            lines.add(path + "|" + record.getDate());
        }
        try {
            Path parent = historyFile.toAbsolutePath().getParent();
            if (parent != null) Files.createDirectories(parent);
            Files.write(historyFile, lines, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de sauvegarder l'historique.", e);
        }
    }
}
