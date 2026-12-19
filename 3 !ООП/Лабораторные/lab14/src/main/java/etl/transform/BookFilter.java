package etl.transform;

import model.Book;

public class BookFilter {
    public boolean isValid(Book book) {
        return book != null
                && book.getIsbn() != null
                && !book.getIsbn().isBlank()
                && book.getYear() >= 1
                && book.getYear() <= 2026;
    }
}
