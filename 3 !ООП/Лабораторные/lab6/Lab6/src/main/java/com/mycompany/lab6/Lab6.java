/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.lab6;

/**
 *
 * @author Денис
 */
public class Lab6 {

    public static void main(String[] args) {
    System.out.println("=== Exception Handling and Logging ===\n");
    
    BookRepository repository = new BookRepository();
    
    try {
        System.out.println("1. Saving a book:");
        Book book = new Book(1, "War and Peace", "Leo Tolstoy", 1869, "978-5-17-118456-0", "AST");
        repository.save(book);
        System.out.println("Book saved successfully\n");
    } catch (InvalidBookDataException e) {
        System.err.println("Error creating book: " + e.getMessage());
    }
    
    System.out.println("2. Attempting to find a non-existent book:");
    try {
        Book found = repository.findById(999L);
        System.out.println("Book found: " + found);
    } catch (BookNotFoundException e) {
        System.err.println(e.getMessage());
    }
    System.out.println();
    
    System.out.println("3. Creating a book with invalid data:");
    try {
        Book invalidBook = new Book(2, "", "Author", -1, "ISBN", "Publisher");
        System.err.println("Error: A book with invalid data was created!");
    } catch (InvalidBookDataException e) {
        System.err.println("Validation error: " + e.getMessage());
    }
    System.out.println();
    
    System.out.println("4. Reading data from a file:");
    processFile("books.csv");
    }

    private static void processFile(String filePath) {
    System.out.println("Processing file: " + filePath);
    System.out.println("File processed successfully (simulation)");
    }
}
