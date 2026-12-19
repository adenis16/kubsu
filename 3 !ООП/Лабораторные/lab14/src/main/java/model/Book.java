package model;

public class Book {
    private long id;
    private String title;
    private String author;
    private int year;
    private String isbn;
    private String publisher;
    private String category;

    public Book() {
    }

    public Book(long id, String title, String author, int year, String isbn, String publisher) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.year = year;
        this.isbn = isbn;
        this.publisher = publisher;
    }

    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getYear() { return year; }
    public String getIsbn() { return isbn; }
    public String getPublisher() { return publisher; }
    public String getCategory() { return category; }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
