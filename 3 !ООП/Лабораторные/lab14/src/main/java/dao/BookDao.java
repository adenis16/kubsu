package dao;

import model.Book;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BookDao {
    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS books (
                isbn TEXT PRIMARY KEY,
                id BIGINT NOT NULL,
                title TEXT NOT NULL,
                author TEXT NOT NULL,
                year INTEGER NOT NULL,
                publisher TEXT,
                category TEXT NOT NULL
            )
            """;

    private static final String UPSERT = """
            INSERT INTO books (isbn, id, title, author, year, publisher, category)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (isbn) DO UPDATE SET
                id = EXCLUDED.id,
                title = EXCLUDED.title,
                author = EXCLUDED.author,
                year = EXCLUDED.year,
                publisher = EXCLUDED.publisher,
                category = EXCLUDED.category
            """;

    private final DataSource dataSource;

    public BookDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void ensureTableExists() throws SQLException {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(CREATE_TABLE);
        }
    }

    public int upsert(List<Book> books) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPSERT)) {
            connection.setAutoCommit(false);
            try {
                for (Book book : books) {
                    statement.setString(1, book.getIsbn().strip());
                    statement.setLong(2, book.getId());
                    statement.setString(3, book.getTitle());
                    statement.setString(4, book.getAuthor());
                    statement.setInt(5, book.getYear());
                    statement.setString(6, book.getPublisher());
                    statement.setString(7, book.getCategory());
                    statement.addBatch();
                }
                int[] results = statement.executeBatch();
                connection.commit();
                return results.length;
            } catch (SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    public List<String> snapshot() throws SQLException {
        List<String> rows = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT row_to_json(b)::text FROM books b ORDER BY isbn")) {
            while (result.next()) {
                rows.add(result.getString(1));
            }
        }
        return rows;
    }
}
