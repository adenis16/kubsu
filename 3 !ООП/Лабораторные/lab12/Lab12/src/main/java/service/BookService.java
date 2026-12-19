package service;

import config.DataSourceProvider;
import model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class BookService {
    private final DataSourceProvider connections;

    public BookService(DataSourceProvider connections) {
        this.connections = connections;
    }

    public int transferBooks(long fromAuthorId, long toAuthorId) throws SQLException {
        if (fromAuthorId == toAuthorId) {
            return 0;
        }

        return connections.inTransaction(conn -> {
            lockBooks(conn);
            try (PreparedStatement stmt = conn.prepareStatement(
                    "UPDATE lab12.books SET author = ? WHERE author = ?")) {
                stmt.setLong(1, toAuthorId);
                stmt.setLong(2, fromAuthorId);
                return stmt.executeUpdate();
            }
        });
    }

    public long saveOrUpdate(Book book) throws SQLException {
        String sql = """
                INSERT INTO lab12.books (title, author, year, isbn, publisher)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (author, isbn) DO UPDATE SET
                    title = EXCLUDED.title,
                    author = ?,
                    year = EXCLUDED.year,
                    publisher = EXCLUDED.publisher
                RETURNING id
                """;

        return connections.inTransaction(conn -> {
            lockBooks(conn);
            // Старая пара «автор и ISBN» позволяет обновить книгу с тем же ID.
            long existingAuthor = findAuthorByIsbn(conn, book);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, book.title());
                stmt.setLong(2, existingAuthor);
                stmt.setInt(3, book.year());
                stmt.setString(4, book.isbn());
                stmt.setString(5, book.publisher());
                stmt.setLong(6, book.author());
                try (ResultSet rs = stmt.executeQuery()) {
                    rs.next();
                    return rs.getLong(1);
                }
            }
        });
    }

    private static long findAuthorByIsbn(Connection conn, Book book) throws SQLException {
        String sql = """
                SELECT author FROM lab12.books
                WHERE isbn = ?
                ORDER BY (author = ?) DESC
                LIMIT 2
                """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, book.isbn());
            stmt.setLong(2, book.author());
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return book.author();
                }
                long author = rs.getLong(1);
                if (author != book.author() && rs.next()) {
                    throw new SQLException("ISBN " + book.isbn() + " есть у нескольких авторов");
                }
                return author;
            }
        }
    }

    private static void lockBooks(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("LOCK TABLE lab12.books IN SHARE ROW EXCLUSIVE MODE");
        }
    }
}
