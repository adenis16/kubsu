import dao.BookDao;
import dao.BookDaoImpl;
import init.DatabaseInitializer;
import model.Book;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Main {
    public static void main(String[] args) throws SQLException {
        BookDao bookDao = new BookDaoImpl();
        DatabaseInitializer.createTable();
        System.out.println("Таблица books готова.");

        // У каждого запуска свои учебные ISBN.
        String isbnPrefix = "D" + UUID.randomUUID().toString().substring(0, 13) + "-";
        List<Book> books = createBooks(isbnPrefix);

        System.out.println("\n=== Вставка книг ===");
        for (Book book : books) {
            System.out.println(bookDao.save(book));
        }

        System.out.println("\n=== Поиск по ID ===");
        long id = books.get(0).getId();
        Book found = bookDao.findById(id)
                .orElseThrow(() -> new SQLException("Книга с ID " + id + " не найдена"));
        System.out.println(found);

        System.out.println("\n=== Поиск по автору ===");
        List<Book> authorBooks = bookDao.findByAuthor("Толстой");
        System.out.println("Найдено книг: " + authorBooks.size());
        authorBooks.forEach(System.out::println);

        System.out.println("\n=== Обновление года ===");
        int oldYear = found.getYear();
        found.setYear(1870);
        System.out.println("Год изменён с " + oldYear + " на " + found.getYear()
                + ": " + bookDao.update(found));

        System.out.println("\n=== Удаление по ISBN ===");
        String isbn = books.get(1).getIsbn();
        System.out.println("Книга с ISBN " + isbn + " удалена: " + bookDao.deleteByIsbn(isbn));

        System.out.println("\n=== Все книги ===");
        List<Book> allBooks = bookDao.findAll();
        allBooks.forEach(System.out::println);
        System.out.println("Всего книг: " + allBooks.size());

        System.out.println("\n=== Пакетная вставка ===");
        List<Book> batch = new ArrayList<>();
        for (int i = 1; i <= 1000; i++) {
            batch.add(new Book("Учебная книга " + i, "Учебный автор",
                    2020, isbnPrefix + (books.size() + i), "Учебное издательство"));
        }
        System.out.println("Вставлено одним пакетом: " + bookDao.batchInsert(batch));
    }

    private static List<Book> createBooks(String isbn) {
        return List.of(
                new Book("Война и мир", "Толстой Л.Н.", 1869, isbn + 1, "АСТ"),
                new Book("Преступление и наказание", "Достоевский Ф.М.", 1866, isbn + 2, "Эксмо"),
                new Book("Java: полное руководство", "Шилдт Г.", 2019, isbn + 3, "Вильямс"),
                new Book("Чистый код", "Мартин Р.", 2012, isbn + 4, "Вильямс"),
                new Book("Рефакторинг", "Фаулер М.", 2012, isbn + 5, "Вильямс"),
                new Book("Анна Каренина", "Толстой Л.Н.", 1878, isbn + 6, "АСТ"),
                new Book("Идиот", "Достоевский Ф.М.", 1869, isbn + 7, "Эксмо"),
                new Book("Отцы и дети", "Тургенев И.С.", 1862, isbn + 8, "АСТ"),
                new Book("Герой нашего времени", "Лермонтов М.Ю.", 1840, isbn + 9, "Эксмо"),
                new Book("Мёртвые души", "Гоголь Н.В.", 1842, isbn + 10, "АСТ")
        );
    }
}
