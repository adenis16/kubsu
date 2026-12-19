package etl.reader;

import java.io.IOException;
import java.util.List;

public interface ParserStrategy {
    List<SourceRecord> parse(String filePath) throws IOException;

    String getFormat();
}
