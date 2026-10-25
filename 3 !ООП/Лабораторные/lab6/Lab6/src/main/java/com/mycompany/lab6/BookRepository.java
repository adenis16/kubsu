/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lab6;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.HashMap;
import java.util.Map;
/**
 *
 * @author Денис
 */
public class BookRepository {

    private static final Logger logger = LoggerFactory.getLogger(BookRepository.class);
    private final Map<Integer, Book> storage = new HashMap<>();
    private int nextId = 1;
    
    public Book save(Book book) {
        logger.info("Сохранение книги: {}", book.getTitle());
        book.setId(nextId++);
        storage.put(book.getId(), book);
        logger.info("Книга успешно сохранена: id={}, title={}", book.getId(), book.getTitle());
        return book;
    }
    
    public Book findById(long id) throws BookNotFoundException {
        Book book = storage.get(id);
        if (book == null) {
            logger.warn("Попытка получить книгу с id {}", id);
            throw new BookNotFoundException("Книга с id " + id + " не найдена");
        }
        return book;
    }
    
    public void delete(long id) throws BookNotFoundException {
        Book removed = storage.remove(id);
        if (removed == null) {
            logger.warn("Попытка удалить книгу с id {}", id);
            throw new BookNotFoundException("Книга с id " + id + " не найдена");
        }
        logger.info("Книга успешно удалена: id={}, title={}", id, removed.getTitle());
    }
    
    public Map<Integer, Book> findAll() {
        logger.debug("Получение всех книг. Количество: {}", storage.size());
        return new HashMap<>(storage);
    }

}
