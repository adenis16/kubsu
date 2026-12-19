package etl.reader;

import model.Book;

public record SourceRecord(int line, String rawData, Book book, String error) {
}
