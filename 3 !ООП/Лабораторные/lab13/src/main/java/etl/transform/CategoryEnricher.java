package etl.transform;

import model.Book;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class CategoryEnricher {
    private final Map<String, String> categories = new LinkedHashMap<>();

    public CategoryEnricher(String filePath) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(Path.of(filePath))) {
            reader.readLine(); // Заголовок keyword,category
            String line;
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(",", 2);
                if (fields.length == 2 && !fields[0].isBlank() && !fields[1].isBlank()) {
                    categories.put(fields[0].strip().toLowerCase(Locale.ROOT), fields[1].strip());
                }
            }
        }
    }

    public Book enrich(Book book) {
        String title = book.getTitle() == null ? "" : book.getTitle().toLowerCase(Locale.ROOT);
        book.setCategory("Другое");

        for (Map.Entry<String, String> entry : categories.entrySet()) {
            if (title.contains(entry.getKey())) {
                book.setCategory(entry.getValue());
                break;
            }
        }

        return book;
    }
}
