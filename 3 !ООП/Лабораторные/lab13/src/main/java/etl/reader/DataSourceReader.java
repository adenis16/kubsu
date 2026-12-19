package etl.reader;

import model.Book;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

public class DataSourceReader {
    private static final Logger logger = LoggerFactory.getLogger(DataSourceReader.class);
    private ParserStrategy strategy;

    public DataSourceReader(ParserStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(ParserStrategy strategy) {
        this.strategy = strategy;
    }

    public List<Book> read(String filePath) throws IOException {
        logger.info("Чтение файла {} ({})", filePath, strategy.getFormat());
        List<Book> books = strategy.parse(filePath);
        logger.info("Прочитано записей: {}", books.size());
        return books;
    }
}
