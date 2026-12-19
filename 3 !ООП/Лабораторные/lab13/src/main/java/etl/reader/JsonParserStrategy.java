package etl.reader;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import model.Book;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class JsonParserStrategy implements ParserStrategy {
    private final ObjectMapper mapper = new ObjectMapper()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    @Override
    public List<Book> parse(String filePath) throws IOException {
        List<Book> books = mapper.readValue(new File(filePath), new TypeReference<List<Book>>() {});
        if (books == null) {
            throw new IOException("Ожидался JSON-массив книг");
        }
        return books;
    }

    @Override
    public String getFormat() {
        return "JSON";
    }
}
