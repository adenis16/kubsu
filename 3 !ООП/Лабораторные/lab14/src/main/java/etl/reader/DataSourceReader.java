package etl.reader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

public class DataSourceReader {
    private static final Logger logger = LoggerFactory.getLogger(DataSourceReader.class);

    public List<SourceRecord> read(String filePath, ParserStrategy strategy) throws IOException {
        logger.info("Чтение файла {} ({})", filePath, strategy.getFormat());
        return strategy.parse(filePath);
    }
}
