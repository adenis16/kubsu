import etl.pipeline.EtlPipeline;
import etl.pipeline.EtlResult;
import etl.reader.CsvParserStrategy;
import etl.reader.DataSourceReader;
import etl.reader.JsonParserStrategy;
import etl.reader.ParserStrategy;
import etl.transform.AuthorNormalizer;
import etl.transform.BookFilter;
import etl.transform.CategoryEnricher;
import model.Book;

import java.io.IOException;

public class Main {
    private static final String RESOURCES = "src/main/resources/";

    public static void main(String[] args) {
        CsvParserStrategy csv = new CsvParserStrategy();
        try {
            EtlPipeline pipeline = new EtlPipeline(
                    new DataSourceReader(csv),
                    new AuthorNormalizer(),
                    new BookFilter(),
                    new CategoryEnricher(RESOURCES + "categories.csv")
            );

            process(pipeline, "books.csv", csv);
            process(pipeline, "books.json", new JsonParserStrategy());
        } catch (IOException e) {
            System.err.println("Ошибка чтения справочника категорий: " + e.getMessage());
        }
    }

    private static void process(EtlPipeline pipeline, String file, ParserStrategy strategy) {
        try {
            EtlResult result = pipeline.run(RESOURCES + file, strategy);
            System.out.printf("%n%s — прочитано: %d, исключено: %d, осталось: %d%n",
                    file, result.getExtracted(), result.getExcluded(), result.getBooks().size());

            for (Book book : result.getBooks()) {
                System.out.printf("  %s | %s | %d | %s | %s%n",
                        book.getTitle(), book.getAuthor(), book.getYear(),
                        book.getIsbn(), book.getCategory());
            }

            System.out.println("Статистика по категориям:");
            result.getCategoryStats().forEach((category, count) ->
                    System.out.printf("  %s: %d%n", category, count));
        } catch (IOException e) {
            System.err.printf("Ошибка чтения %s: %s%n", file, e.getMessage());
        }
    }
}
