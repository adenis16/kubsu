package etl.pipeline;

import etl.reader.DataSourceReader;
import etl.reader.ParserStrategy;
import etl.transform.AuthorNormalizer;
import etl.transform.BookFilter;
import etl.transform.CategoryEnricher;
import model.Book;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class EtlPipeline {
    private static final Logger logger = LoggerFactory.getLogger(EtlPipeline.class);
    private final DataSourceReader reader;
    private final AuthorNormalizer normalizer;
    private final BookFilter filter;
    private final CategoryEnricher enricher;

    public EtlPipeline(DataSourceReader reader, AuthorNormalizer normalizer,
                       BookFilter filter, CategoryEnricher enricher) {
        this.reader = reader;
        this.normalizer = normalizer;
        this.filter = filter;
        this.enricher = enricher;
    }

    public EtlResult run(String filePath, ParserStrategy strategy) throws IOException {
        logger.info("=== EXTRACT ===");
        reader.setStrategy(strategy);
        List<Book> extracted = reader.read(filePath);

        logger.info("=== TRANSFORM ===");
        List<Book> transformed = new ArrayList<>();
        for (Book book : extracted) {
            if (filter.isValid(book)) {
                book.setAuthor(normalizer.normalize(book.getAuthor()));
                transformed.add(enricher.enrich(book));
            }
        }

        return new EtlResult(extracted.size(), transformed);
    }
}
