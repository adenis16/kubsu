package etl.reader;

import model.Book;

import java.io.IOException;
import java.util.List;

public interface ParserStrategy {
    List<Book> parse(String filePath) throws IOException;

    String getFormat();
}
