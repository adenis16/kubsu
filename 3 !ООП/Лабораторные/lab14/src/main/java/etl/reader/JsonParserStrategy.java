package etl.reader;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import model.Book;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class JsonParserStrategy implements ParserStrategy {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public List<SourceRecord> parse(String filePath) throws IOException {
        String text = Files.readString(Path.of(filePath));
        List<SourceRecord> records = new ArrayList<>();

        try (JsonParser parser = mapper.createParser(text)) {
            if (parser.nextToken() != JsonToken.START_ARRAY) {
                return List.of(new SourceRecord(1, text, null, "Ожидался JSON-массив книг"));
            }
            while (true) {
                JsonToken token = parser.nextToken();
                if (token == JsonToken.END_ARRAY) {
                    break;
                }
                if (token == null) {
                    throw new IOException("JSON-массив не закрыт");
                }
                int line = parser.currentTokenLocation().getLineNr();
                int start = (int) parser.currentTokenLocation().getCharOffset();
                JsonNode node = mapper.readTree(parser);
                int end = (int) parser.currentLocation().getCharOffset();
                String raw = text.substring(start, end);

                try {
                    if (!node.isObject()) {
                        throw new IOException("Ожидался JSON-объект книги");
                    }
                    records.add(new SourceRecord(line, raw, mapper.treeToValue(node, Book.class), null));
                } catch (IOException e) {
                    records.add(new SourceRecord(line, raw, null, e.getMessage()));
                }
            }
            if (parser.nextToken() != null) {
                int start = (int) parser.currentTokenLocation().getCharOffset();
                records.add(new SourceRecord(parser.currentTokenLocation().getLineNr(),
                        text.substring(start), null, "Лишние данные после JSON-массива"));
            }
        } catch (IOException e) {
            // Синтаксическая ошибка мешает надёжно определить границы записи.
            return List.of(new SourceRecord(0, text, null, e.getMessage()));
        }
        return records;
    }

    @Override
    public String getFormat() {
        return "JSON";
    }
}
