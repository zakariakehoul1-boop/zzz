package Model;

import java.time.LocalDateTime;

public class SteganoRecord {
    private final String path;
    private final LocalDateTime date;

    public SteganoRecord(String path) { this(path, LocalDateTime.now()); }

    public SteganoRecord(String path, LocalDateTime date) {
        if (path == null || path.isBlank() || date == null)
            throw new IllegalArgumentException("Chemin ou date invalide.");
        this.path = path;
        this.date = date;
    }
    public String getPath() { return path; }
    public LocalDateTime getDate() { return date; }
    @Override public String toString() { return path + " — " + date; }
}
