package etl.reader;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.RFC4180ParserBuilder;
import com.opencsv.exceptions.CsvValidationException;
import model.Book;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvParserStrategy implements ParserStrategy {
    private static final Logger logger = LoggerFactory.getLogger(CsvParserStrategy.class);

    @Override
    public List<Book> parse(String filePath) throws IOException {
        List<Book> books = new ArrayList<>();
        try (CSVReader reader = new CSVReaderBuilder(Files.newBufferedReader(Path.of(filePath)))
                .withCSVParser(new RFC4180ParserBuilder().build())
                .withSkipLines(1)
                .build()) {
            String[] fields;
            while ((fields = reader.readNext()) != null) {
                try {
                    books.add(parseBook(fields));
                } catch (IllegalArgumentException e) {
                    logger.warn("Строка CSV {} пропущена: {}", reader.getLinesRead(), e.getMessage());
                }
            }
        } catch (CsvValidationException e) {
            throw new IOException("Некорректный CSV: " + e.getMessage(), e);
        }
        return books;
    }

    private Book parseBook(String[] fields) {
        if (fields.length != 6) {
            throw new IllegalArgumentException("Ожидалось 6 полей, получено " + fields.length);
        }

        return new Book(
                Long.parseLong(fields[0].strip()),
                fields[1].strip(),
                fields[2].strip(),
                Integer.parseInt(fields[3].strip()),
                fields[4].strip(),
                fields[5].strip()
        );
    }

    @Override
    public String getFormat() {
        return "CSV";
    }
}
