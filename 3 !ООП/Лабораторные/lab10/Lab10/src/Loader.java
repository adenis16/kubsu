import java.io.BufferedReader;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

public class Loader implements Callable<List<Book>> {
    private final String filePath;

    public Loader(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public List<Book> call() throws Exception {
        List<Book> books = new ArrayList<>();
        String thread = Thread.currentThread().getName();
        int errors = 0;

        try (BufferedReader reader = new BufferedReader(
                new FileReader(filePath, StandardCharsets.UTF_8))) {
            String line;
            boolean header = true;

            while ((line = reader.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }

                // Чтобы cancel(true) действительно прервал загрузку
                if (Thread.currentThread().isInterrupted()) {
                    throw new InterruptedException("Загрузка прервана");
                }

                String[] fields = line.split(",");
                if (fields.length < 6) {
                    errors++;
                    continue;
                }

                try {
                    long id = Long.parseLong(fields[0].trim());
                    String title = fields[1].trim();
                    String author = fields[2].trim();
                    int year = Integer.parseInt(fields[3].trim());
                    String isbn = fields[4].trim();
                    String publisher = fields[5].trim();
                    books.add(new Book(id, title, author, year, isbn, publisher));
                } catch (NumberFormatException e) {
                    errors++;
                }
            }
        }

        System.out.println(thread + ": " + filePath
                + " — " + books.size() + " книг, ошибок: " + errors);
        return books;
    }
}
