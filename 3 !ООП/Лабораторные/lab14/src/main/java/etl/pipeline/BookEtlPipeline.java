package etl.pipeline;

import etl.dlq.DeadLetterQueue;
import etl.dlq.ErrorRecord;
import etl.load.BookLoader;
import etl.reader.CsvParserStrategy;
import etl.reader.DataSourceReader;
import etl.reader.JsonParserStrategy;
import etl.reader.ParserStrategy;
import etl.reader.SourceRecord;
import etl.transform.AuthorNormalizer;
import etl.transform.BookFilter;
import etl.transform.CategoryEnricher;
import model.Book;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;

public class BookEtlPipeline {
    private static final Logger logger = LoggerFactory.getLogger(BookEtlPipeline.class);
    private final DataSourceReader reader;
    private final AuthorNormalizer normalizer;
    private final BookFilter filter;
    private final CategoryEnricher enricher;
    private final BookLoader loader;
    private final DeadLetterQueue dlq;

    public BookEtlPipeline(DataSourceReader reader, AuthorNormalizer normalizer, BookFilter filter,
                           CategoryEnricher enricher, BookLoader loader, DeadLetterQueue dlq) {
        this.reader = reader;
        this.normalizer = normalizer;
        this.filter = filter;
        this.enricher = enricher;
        this.loader = loader;
        this.dlq = dlq;
    }

    public EtlResult run(String sourcePath, String sourceFormat) throws IOException {
        long start = System.nanoTime();
        List<ErrorRecord> errors = new ArrayList<>();

        logger.info("EXTRACT — начало");
        ParserStrategy strategy = switch (sourceFormat.toUpperCase(Locale.ROOT)) {
            case "CSV" -> new CsvParserStrategy();
            case "JSON" -> new JsonParserStrategy();
            default -> throw new IllegalArgumentException("Неизвестный формат: " + sourceFormat);
        };
        List<SourceRecord> extracted;
        try {
            extracted = reader.read(sourcePath, strategy);
        } catch (IOException e) {
            extracted = List.of();
            reject(errors, sourcePath, new SourceRecord(0, "", null, null), "Чтение файла: " + e.getMessage());
        }
        logger.info("EXTRACT — прочитано записей: {}", extracted.size());

        logger.info("TRANSFORM — начало");
        List<Book> books = new ArrayList<>();
        List<SourceRecord> accepted = new ArrayList<>();
        for (SourceRecord record : extracted) {
            Book book = record.book();
            if (record.error() != null) {
                reject(errors, sourcePath, record, record.error());
            } else if (!filter.isValid(book)) {
                reject(errors, sourcePath, record, "Требуются ISBN и год от 1 до 2026");
            } else if (book.getTitle() == null || book.getTitle().isBlank()) {
                reject(errors, sourcePath, record, "Отсутствует название");
            } else {
                book.setAuthor(normalizer.normalize(book.getAuthor()));
                books.add(enricher.enrich(book));
                accepted.add(record);
            }
        }
        logger.info("TRANSFORM — преобразовано: {}, ошибок: {}", books.size(), errors.size());

        logger.info("LOAD — начало");
        int loaded = 0;
        Map<String, Integer> categories = new TreeMap<>();
        try {
            loaded = loader.load(books);
            for (Book book : books) {
                categories.merge(book.getCategory(), 1, Integer::sum);
            }
        } catch (SQLException e) {
            logger.error("Ошибка загрузки партии книг", e);
            for (SourceRecord record : accepted) {
                reject(errors, sourcePath, record, "Ошибка загрузки: " + e.getMessage());
            }
        }
        logger.info("LOAD — успешно обработано в БД: {}", loaded);

        dlq.write(errors);
        logger.info("DLQ — сохранено ошибок: {}", errors.size());
        long duration = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        return new EtlResult(extracted.size(), books.size(), loaded, errors.size(), duration, categories);
    }

    private void reject(List<ErrorRecord> errors, String sourcePath, SourceRecord record, String message) {
        errors.add(new ErrorRecord(LocalDateTime.now(), record.line(), record.rawData(),
                sourcePath + ": " + message));
        logger.warn("{} — строка {}: {}", sourcePath, record.line(), message);
    }
}
