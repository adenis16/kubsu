import java.util.*;
import java.util.concurrent.*;

public class Main {
    private static final int THREADS = 4;
    private static final long TIMEOUT_MS = 30000;

    public static void main(String[] args) throws InterruptedException {
        List<String> files = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            files.add("books/books" + i + ".csv");
        }

        System.out.println("=== Последовательная загрузка ===");
        long start = System.currentTimeMillis();
        List<Book> sequential = loadSequential(files);
        long sequentialTime = System.currentTimeMillis() - start;
        System.out.println("Книг: " + sequential.size() + ", время: " + sequentialTime + " мс");

        System.out.println("\n=== Параллельная загрузка (" + THREADS + " потока) ===");
        start = System.currentTimeMillis();
        List<Book> parallel = loadParallel(files);
        long parallelTime = System.currentTimeMillis() - start;
        System.out.println("Книг: " + parallel.size() + ", время: " + parallelTime + " мс");

        double speedup = (double) sequentialTime / parallelTime;
        System.out.println("\n=== Сравнение ===");
        System.out.println("Ускорение: " + String.format(Locale.US, "%.2f", speedup) + "x");
        System.out.println("Экономия времени: " + (sequentialTime - parallelTime) + " мс");
    }

    private static List<Book> loadSequential(List<String> files) {
        List<Book> all = new ArrayList<>();
        for (String file : files) {
            try {
                all.addAll(new Loader(file).call());
            } catch (Exception e) {
                System.out.println("Ошибка загрузки " + file + ": " + e.getMessage());
            }
        }
        return removeDuplicates(all);
    }

    private static List<Book> loadParallel(List<String> files) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        List<Future<List<Book>>> futures = new ArrayList<>();

        for (String file : files) {
            futures.add(executor.submit(new Loader(file)));
        }

        List<Book> all = new ArrayList<>();
        for (int i = 0; i < futures.size(); i++) {
            Future<List<Book>> future = futures.get(i);
            try {
                all.addAll(future.get(TIMEOUT_MS, TimeUnit.MILLISECONDS));
            } catch (TimeoutException e) {
                System.out.println("Таймаут при загрузке: " + files.get(i));
                future.cancel(true);
            } catch (ExecutionException e) {
                System.out.println("Ошибка загрузки " + files.get(i)
                        + ": " + e.getCause().getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        return removeDuplicates(all);
    }

    private static List<Book> removeDuplicates(List<Book> books) {
        Map<String, Book> unique = new LinkedHashMap<>();
        int duplicates = 0;

        for (Book book : books) {
            if (unique.containsKey(book.get())) {
                duplicates++;
            } else {
                unique.put(book.getIsbn(), book);
            }
        }

        System.out.println("Удалено дубликатов по ISBN: " + duplicates);
        return new ArrayList<>(unique.values());
    }
}
