import config.DataSourceProvider;
import config.DatabaseSetup;
import dao.BookDao;
import model.Book;
import service.BookService;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Main {
    public static void main(String[] args) throws SQLException {
        try (DataSourceProvider connections = new DataSourceProvider()) {
            long firstAuthor;
            long secondAuthor;
            long testAuthor;
            try (Connection conn = connections.getConnection()) {
                DatabaseSetup.createTables(conn);
                firstAuthor = DatabaseSetup.addAuthor(conn, "Первый автор");
                secondAuthor = DatabaseSetup.addAuthor(conn, "Второй автор");
                testAuthor = DatabaseSetup.addAuthor(conn, "Автор тестовых книг");
            }

            BookDao dao = new BookDao(connections);
            BookService service = new BookService(connections);
            String prefix = UUID.randomUUID().toString().replace("-", "").substring(0, 13);

            showTransfer(dao, service, firstAuthor, secondAuthor, prefix);
            compareInserts(dao, testAuthor, prefix);
            showUpsert(service, firstAuthor, secondAuthor, prefix);
            compareConnections(connections);
        }
    }

    private static void showTransfer(BookDao dao, BookService service, long from, long to,
                                     String prefix) throws SQLException {
        System.out.println("=== Переназначение книг ===");
        dao.batchInsert(List.of(
                new Book("Первая книга", from, 2021, prefix + "-T1", "Маяк"),
                new Book("Вторая книга", from, 2022, prefix + "-T2", "Маяк"),
                new Book("Третья книга", to, 2023, prefix + "-T3", "Маяк")
        ));
        System.out.printf("До переноса: у первого автора %d, у второго %d%n",
                dao.countBooks(from), dao.countBooks(to));
        System.out.println("Переназначено книг: " + service.transferBooks(from, to));
        System.out.printf("После переноса: у первого автора %d, у второго %d%n",
                dao.countBooks(from), dao.countBooks(to));

        dao.batchInsert(List.of(
                new Book("Книга с совпадающим ISBN", from, 2021, prefix + "-T1", "Маяк"),
                new Book("Книга без конфликта", from, 2024, prefix + "-T4", "Маяк")
        ));
        try {
            service.transferBooks(from, to);
            throw new IllegalStateException("Ожидался конфликт ISBN");
        } catch (SQLException e) {
            if (!"23505".equals(e.getSQLState())) {
                throw e;
            }
            System.out.println("Откат транзакции: у целевого автора уже есть книга с таким ISBN");
        }
        System.out.printf("После отката: у первого автора %d, у второго %d%n%n",
                dao.countBooks(from), dao.countBooks(to));
    }

    private static void compareInserts(BookDao dao, long author, String prefix) throws SQLException {
        System.out.println("=== Пакетная вставка ===");
        List<Book> rowBooks = makeBooks(author, prefix, "R");
        List<Book> batchBooks = makeBooks(author, prefix, "B");

        long start = System.nanoTime();
        int rowCount = dao.insertRowByRow(rowBooks);
        double rowMillis = elapsedMillis(start);

        start = System.nanoTime();
        int batchCount = dao.batchInsert(batchBooks);
        double batchMillis = elapsedMillis(start);

        System.out.printf("Построчная вставка: %d записей за %.2f мс%n", rowCount, rowMillis);
        System.out.printf("Пакетная вставка: %d записей за %.2f мс%n", batchCount, batchMillis);
        System.out.printf("Отношение времени построчной вставки к пакетной: %.2fx%n%n",
                rowMillis / batchMillis);
    }

    private static List<Book> makeBooks(long author, String prefix, String group) {
        List<Book> books = new ArrayList<>();
        for (int i = 1; i <= 10_000; i++) {
            books.add(new Book("Книга " + i, author, 2000 + i % 25,
                    prefix + "-" + group + i, "Издательство " + i % 10));
        }
        return books;
    }

    private static void showUpsert(BookService service, long from, long to, String prefix)
            throws SQLException {
        System.out.println("=== UPSERT ===");
        String isbn = prefix + "-U1";
        long insertedId = service.saveOrUpdate(new Book("Новая книга", from, 2023, isbn, "Маяк"));
        long updatedId = service.saveOrUpdate(
                new Book("Обновлённая книга", to, 2025, isbn, "Горизонт"));
        System.out.printf("ISBN %s: вставка дала id=%d, обновление дало id=%d%n%n",
                isbn, insertedId, updatedId);
    }

    private static void compareConnections(DataSourceProvider connections) throws SQLException {
        System.out.println("=== Сравнение соединений (100 запросов) ===");
        double directMillis = measureQueries(connections, false);
        double poolMillis = measureQueries(connections, true);
        System.out.printf("Без пула: %.2f мс%nС пулом HikariCP: %.2f мс%n", directMillis, poolMillis);
        System.out.printf("Отношение времени без пула ко времени с пулом: %.2fx%n",
                directMillis / poolMillis);
    }

    private static double measureQueries(DataSourceProvider connections, boolean usePool)
            throws SQLException {
        long start = System.nanoTime();
        for (int i = 0; i < 100; i++) {
            try (Connection conn = usePool ? connections.getConnection() : connections.getDirectConnection();
                 Statement stmt = conn.createStatement()) {
                stmt.executeQuery("SELECT 1");
            }
        }
        return elapsedMillis(start);
    }

    private static double elapsedMillis(long start) {
        return (System.nanoTime() - start) / 1_000_000.0;
    }
}
