import com.zaxxer.hikari.HikariDataSource;
import config.DataSourceProvider;
import dao.BookDao;
import etl.dlq.DeadLetterQueue;
import etl.load.BookLoader;
import etl.pipeline.BookEtlPipeline;
import etl.pipeline.EtlResult;
import etl.reader.DataSourceReader;
import etl.transform.AuthorNormalizer;
import etl.transform.BookFilter;
import etl.transform.CategoryEnricher;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

public class Main {
    private static final String RESOURCES = "src/main/resources/";

    public static void main(String[] args) throws IOException, SQLException {
        String[] files = args.length == 0
                ? new String[]{RESOURCES + "books.csv", RESOURCES + "books.json"}
                : args;
        CategoryEnricher enricher = new CategoryEnricher(RESOURCES + "categories.csv");
        try (HikariDataSource dataSource = DataSourceProvider.open()) {
            BookDao dao = new BookDao(dataSource);
            dao.ensureTableExists();
            BookEtlPipeline pipeline = new BookEtlPipeline(new DataSourceReader(),
                    new AuthorNormalizer(), new BookFilter(), enricher, new BookLoader(dao),
                    new DeadLetterQueue(Path.of("logs", "etl_errors.csv")));

            System.out.println("=== Первый запуск ETL ===");
            Pass first = runAll(pipeline, files);
            List<String> firstSnapshot = dao.snapshot();

            System.out.println("=== Повторный запуск ETL ===");
            Pass second = runAll(pipeline, files);
            List<String> secondSnapshot = dao.snapshot();

            boolean unchanged = first.complete() && second.complete() && first.loaded() > 0
                    && first.loaded() == second.loaded() && firstSnapshot.equals(secondSnapshot);
            System.out.printf("Строк в таблице: %d → %d%n", firstSnapshot.size(), secondSnapshot.size());
            System.out.println("Идемпотентность: " + (unchanged ? "OK" : "не подтверждена"));
            System.out.println("Журнал ошибок: logs/etl_errors.csv");
            if (!unchanged) {
                throw new IllegalStateException("Не удалось подтвердить идемпотентность загрузки");
            }
        }
    }

    private static Pass runAll(BookEtlPipeline pipeline, String[] files) throws IOException {
        int loaded = 0;
        boolean complete = true;
        for (String file : files) {
            String format = file.substring(file.lastIndexOf('.') + 1).toUpperCase(Locale.ROOT);
            EtlResult result = pipeline.run(file, format);
            loaded += result.loaded();
            complete &= result.loaded() == result.transformed()
                    && (result.extracted() > 0 || result.errors() == 0);

            System.out.printf("%s%n  Извлечено: %d, преобразовано: %d, загружено: %d, ошибок: %d%n",
                    file, result.extracted(), result.transformed(), result.loaded(), result.errors());
            System.out.printf("  Успешность: %.2f%%, время: %d мс%n",
                    result.successRate(), result.durationMs());
            result.categoryStats().forEach((category, count) ->
                    System.out.printf("  %s: %d%n", category, count));
        }
        return new Pass(loaded, complete);
    }

    private record Pass(int loaded, boolean complete) {
    }
}
