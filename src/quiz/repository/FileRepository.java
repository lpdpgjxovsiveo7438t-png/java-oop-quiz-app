package quiz.repository;

import quiz.exception.DataFileException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Generic CSV-backed repository using java.nio.file.Path and Files.
 */
public class FileRepository<T extends Storable> {
    private final Path file;
    private final Function<String, T> parser;
    private final Map<String, T> items = new LinkedHashMap<>();
    private final List<String> warnings = new ArrayList<>();

    public FileRepository(Path file, Function<String, T> parser) {
        this.file = file;
        this.parser = parser;
    }

    public void load() throws DataFileException {
        if (!Files.exists(file)) {
            return;
        }
        try {
            List<String> lines = Files.readAllLines(file);
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                try {
                    T item = parser.apply(line);
                    if (items.putIfAbsent(item.getId(), item) != null) {
                        warnings.add("line " + (i + 1) + ": duplicate id " + item.getId() + " skipped");
                    }
                } catch (IllegalArgumentException e) {
                    warnings.add("line " + (i + 1) + " skipped: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new DataFileException("Cannot read " + file, e);
        }
    }

    public void save() throws DataFileException {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.write(file, items.values().stream().map(Storable::toCsv).toList());
        } catch (IOException e) {
            throw new DataFileException("Cannot write " + file, e);
        }
    }

    public void add(T item) throws DataFileException {
        if (items.containsKey(item.getId())) {
            throw new IllegalArgumentException("Id already exists: " + item.getId());
        }
        items.put(item.getId(), item);
        save();
    }

    public boolean remove(String id) throws DataFileException {
        boolean removed = items.remove(id) != null;
        if (removed) {
            save();
        }
        return removed;
    }

    public List<T> findAll() {
        return List.copyOf(items.values());
    }

    public List<String> getWarnings() {
        return List.copyOf(warnings);
    }
}
