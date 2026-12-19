package etl.pipeline;

import model.Book;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class EtlResult {
    private final int extracted;
    private final List<Book> books;

    public EtlResult(int extracted, List<Book> books) {
        this.extracted = extracted;
        this.books = List.copyOf(books);
    }

    public int getExtracted() {
        return extracted;
    }

    public int getExcluded() {
        return extracted - books.size();
    }

    public List<Book> getBooks() {
        return books;
    }

    public Map<String, Integer> getCategoryStats() {
        Map<String, Integer> stats = new TreeMap<>();
        for (Book book : books) {
            stats.merge(book.getCategory(), 1, Integer::sum);
        }
        return stats;
    }
}
