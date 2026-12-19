package dao;

import model.Book;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface BookDao {
    Book save(Book book) throws SQLException;

    Optional<Book> findById(long id) throws SQLException;

    List<Book> findAll() throws SQLException;

    List<Book> findByAuthor(String author) throws SQLException;

    boolean update(Book book) throws SQLException;

    boolean deleteByIsbn(String isbn) throws SQLException;

    int batchInsert(List<Book> books) throws SQLException;
}
