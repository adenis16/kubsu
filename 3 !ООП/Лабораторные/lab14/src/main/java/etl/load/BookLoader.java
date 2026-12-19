package etl.load;

import dao.BookDao;
import model.Book;

import java.sql.SQLException;
import java.util.List;

public class BookLoader {
    private final BookDao dao;

    public BookLoader(BookDao dao) {
        this.dao = dao;
    }

    public int load(List<Book> books) throws SQLException {
        return books.isEmpty() ? 0 : dao.upsert(books);
    }
}
