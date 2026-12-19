package dao;

import config.DatabaseConfig;
import model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDaoImpl implements BookDao {
    private static final String INSERT_SQL = """
            INSERT INTO books (title, author, year, isbn, publisher)
            VALUES (?, ?, ?, ?, ?)
            """;

    @Override
    public Book save(Book book) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            setInsertParameters(statement, book);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Не удалось получить ID добавленной книги");
                }
                book.setId(keys.getLong(1));
            }
        }
        return book;
    }

    @Override
    public Optional<Book> findById(long id) throws SQLException {
        String sql = "SELECT * FROM books WHERE id = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return Optional.empty();
                }
                return Optional.of(readBook(rows));
            }
        }
    }

    @Override
    public List<Book> findAll() throws SQLException {
        return findBooks("SELECT * FROM books ORDER BY id");
    }

    @Override
    public List<Book> findByAuthor(String author) throws SQLException {
        String sql = "SELECT * FROM books WHERE author ILIKE ? ORDER BY year, id";
        return findBooks(sql, "%" + author + "%");
    }

    @Override
    public boolean update(Book book) throws SQLException {
        String sql = "UPDATE books SET year = ? WHERE id = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, book.getYear());
            statement.setLong(2, book.getId());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteByIsbn(String isbn) throws SQLException {
        String sql = "DELETE FROM books WHERE isbn = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, isbn);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public int batchInsert(List<Book> books) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
            connection.setAutoCommit(false);

            try {
                for (Book book : books) {
                    setInsertParameters(statement, book);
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

    private List<Book> findBooks(String sql, String... parameters) throws SQLException {
        List<Book> books = new ArrayList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                statement.setString(i + 1, parameters[i]);
            }

            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    books.add(readBook(rows));
                }
            }
        }
        return books;
    }

    private void setInsertParameters(PreparedStatement statement, Book book) throws SQLException {
        statement.setString(1, book.getTitle());
        statement.setString(2, book.getAuthor());
        statement.setInt(3, book.getYear());
        statement.setString(4, book.getIsbn());
        statement.setString(5, book.getPublisher());
    }

    private Book readBook(ResultSet row) throws SQLException {
        Book book = new Book(
                row.getString("title"),
                row.getString("author"),
                row.getInt("year"),
                row.getString("isbn"),
                row.getString("publisher")
        );
        book.setId(row.getLong("id"));
        return book;
    }
}
