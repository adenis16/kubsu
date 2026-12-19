package etl.reader;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.RFC4180ParserBuilder;
import com.opencsv.exceptions.CsvValidationException;
import model.Book;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvParserStrategy implements ParserStrategy {
    @Override
    public List<SourceRecord> parse(String filePath) throws IOException {
        String text = Files.readString(Path.of(filePath));
        List<String> lines = text.lines().toList();
        List<SourceRecord> records = new ArrayList<>();

        try (CSVReader reader = new CSVReaderBuilder(new StringReader(text))
                .withCSVParser(new RFC4180ParserBuilder().build())
                .build()) {
            reader.readNext(); // Заголовок
            while (reader.getLinesRead() < lines.size()) {
                int start = (int) reader.getLinesRead();
                String[] fields;
                try {
                    fields = reader.readNext();
                } catch (CsvValidationException | IOException e) {
                    records.add(new SourceRecord(start + 1,
                            String.join("\n", lines.subList(start, lines.size())), null, e.getMessage()));
                    break;
                }
                if (fields == null) {
                    break;
                }
                String raw = String.join("\n", lines.subList(start, (int) reader.getLinesRead()));
                try {
                    records.add(new SourceRecord(start + 1, raw, parseBook(fields), null));
                } catch (IllegalArgumentException e) {
                    records.add(new SourceRecord(start + 1, raw, null, e.getMessage()));
                }
            }
        } catch (CsvValidationException e) {
            throw new IOException("Некорректный заголовок CSV", e);
        }
        return records;
    }

    private Book parseBook(String[] fields) {
        if (fields.length != 6) {
            throw new IllegalArgumentException("Ожидалось 6 полей, получено " + fields.length);
        }
        return new Book(Long.parseLong(fields[0].strip()), fields[1].strip(), fields[2].strip(),
                Integer.parseInt(fields[3].strip()), fields[4].strip(), fields[5].strip());
    }

    @Override
    public String getFormat() {
        return "CSV";
    }
}
