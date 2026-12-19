package dao;

import config.DataSourceProvider;
import model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class BookDao {
    private static final String INSERT_SQL = """
            INSERT INTO lab12.books (title, author, year, isbn, publisher)
            VALUES (?, ?, ?, ?, ?)
            """;

    private final DataSourceProvider connections;

    public BookDao(DataSourceProvider connections) {
        this.connections = connections;
    }

    public int batchInsert(List<Book> books) throws SQLException {
        return insertBooks(books, true);
    }

    public int insertRowByRow(List<Book> books) throws SQLException {
        return insertBooks(books, false);
    }

    private int insertBooks(List<Book> books, boolean batch) throws SQLException {
        return connections.inTransaction(conn -> {
            try (PreparedStatement stmt = conn.prepareStatement(INSERT_SQL)) {
                for (Book book : books) {
                    stmt.setString(1, book.title());
                    stmt.setLong(2, book.author());
                    stmt.setInt(3, book.year());
                    stmt.setString(4, book.isbn());
                    stmt.setString(5, book.publisher());

                    if (batch) {
                        stmt.addBatch();
                    } else {
                        stmt.executeUpdate();
                    }
                }
                if (batch) {
                    stmt.executeBatch();
                }
                return books.size();
            }
        });
    }

    public int countBooks(long author) throws SQLException {
        try (Connection conn = connections.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM lab12.books WHERE author = ?")) {
            stmt.setLong(1, author);
            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
