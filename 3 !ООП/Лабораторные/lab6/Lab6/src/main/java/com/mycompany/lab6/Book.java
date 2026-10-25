/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lab6;
import java.time.Year;
/**
 *
 * @author Денис
 */
public class Book {
    private int id;
    private String title;
    private String author;
    private int year;
    private String isbn;
    private String publisher;
    
    public Book(int id, String title, String author, int year, String isbn, String publisher) {
        setId(id);
        setTitle(title);
        setAuthor(author);
        setYear(year);
        setIsbn(isbn);
        setPublisher(publisher);
    }
    
    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) {
        if (title == null || title.isEmpty())
            throw new InvalidBookDataException("Invalid title");
        this.title = title;
    }
    
    public String getAuthor() { return author; }
    public void setAuthor(String author) {
        if (author == null || author.isEmpty()) 
            throw new InvalidBookDataException("Invalid author");
        this.author = author;
    }
    
    public int getYear() { return year; }
    public void setYear(int year) {
        if (year <= 0 || year > Year.now().getValue())
            throw new InvalidBookDataException("Invalid year");
        this.year = year;
    }
    
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) {
        if (isbn == null || isbn.isEmpty()) 
            throw new InvalidBookDataException("Invalid isbn");
        this.isbn = isbn;
    }
    
    public String getPublisher() { return author; }
    public void setPublisher(String publisher) {
        if (publisher == null || publisher.isEmpty()) 
            throw new InvalidBookDataException("Invalid publisher");
        this.publisher = publisher;
    }
}
