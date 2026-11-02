/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.lab7;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.*;



/**
 *
 * @author Денис
 */
public class Lab7 {

    public static void main(String[] args) throws IOException {
        
        String file = "src/main/resources/books.csv";
        List<Book> books = new ArrayList<>();
        int errors = 0;
        int number = 0;

        //List<String> lines = Files.readAllLines(
        //        Path.of(file), StandardCharsets.UTF_8);

        //List<String> books = new ArrayList<>();
        //Set<String> isbnList = new HashSet<>();

        //int errors = 0;
        //int duplicates = 0;

        // Чтение через BufferedReader
        try (BufferedReader reader = Files.newBufferedReader(Path.of(file))) {

            String line;

            while ((line = reader.readLine()) != null) {
                number++;
                
                if (number == 1) continue;

                try {
                    List<String> fields = parse(line);
                    Book newBook = new Book();

                    if (fields.size() != 6)
                        throw new Exception("Неверное количество полей");
                    
                    int id = Integer.parseInt(fields.get(0));
                    newBook.setId(id);
                    
                    String title = fields.get(1);
                    if (title.isEmpty())
                        throw new InvalidBookDataException("Empty title");
                    else
                        newBook.setTitle(title);

                    String author = fields.get(2);
                    if (author.isEmpty())
                        throw new InvalidBookDataException("Empty author");
                    else
                        newBook.setAuthor(author);

                    Integer year = Integer.parseInt(fields.get(3));
                    if (year <= 0 || year > 2026)
                        throw new InvalidBookDataException("Wrong year");
                    else
                        newBook.setYear(year);
                    
                    String isbn = fields.get(4);
                    if (isbn.isEmpty())
                        throw new InvalidBookDataException("Empty ISBN");
                    else
                        newBook.setIsbn(isbn);
                    
                    String publisher = fields.get(5);
                    if (publisher.isEmpty())
                        throw new InvalidBookDataException("Empty publisher");
                    else
                        newBook.setPublisher(publisher);

                    books.add(newBook);

                } catch (Exception e) {
                    errors++;
                    System.out.println("Ошибка в строке " + number
                            + ": " + e.getMessage());
                }
            }
        }

        System.out.println("Результат");
        System.out.println("Всего строк: " + number);
        System.out.println("Успешно прочитано: " + books.size());
        System.out.println("Ошибок: " + errors);
    
    
        // Чтение через Stream API
        System.out.println("\n=== Stream API ===");
        List<String> lines = Files.readAllLines(Path.of(file), StandardCharsets.UTF_8);

        List<String> streamBooks = lines.stream()
                .skip(1)
                .filter(line -> {
                    try {
                        List<String> f = parse(line);
                        return f.size() == 6
                                && !f.get(1).isEmpty()
                                && !f.get(4).isEmpty()
                                && Integer.parseInt(f.get(0)) > 0
                                && Integer.parseInt(f.get(3)) > 0
                                && Integer.parseInt(f.get(3)) <= 2026;
                    } catch (Exception e) {
                        return false;
                    }
                })
                .collect(Collectors.toList());

        System.out.println("Найдено строк без ошибок: "
                + streamBooks.size());

        // Запись результата
        List<Book> sortedbooks = books.stream()
        .sorted(Comparator.comparing(Book::getYear))
        .toList();
        try (BufferedWriter writer = Files.newBufferedWriter(
                Path.of("src/main/resources/books_clean.csv"))) {

            writer.write("id,title,author,year,isbn,publisher");
            writer.newLine();

            for (Book book : sortedbooks) {
                writer.write(Integer.toString(book.getId()) + ',');
                writer.write(book.getTitle() + ',');
                writer.write(book.getAuthor() + ',');
                writer.write(Integer.toString(book.getYear()) + ',');
                writer.write(book.getIsbn() + ',');
                writer.write(book.getPublisher());
                writer.newLine();
            }
        }

        System.out.println("\nФайл books_clean.csv создан!");
      
    }
    
    public static List<String> parse(String line) {
        List<String> result = new ArrayList<>();
        String field = "";
        boolean quotes = false;

        for (char c : line.toCharArray()) {
            if (c == '"') 
                quotes = !quotes;
            else { if (c == ',' && !quotes) {
                result.add(field.trim());
                field = "";
            } else field += c;
            }
        }

    result.add(field.trim());
    return result;
}

}


