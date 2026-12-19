package model;

public class Book {
    private long id;
    private final String title;
    private final String author;
    private int year;
    private final String isbn;
    private final String publisher;

    public Book(String title, String author, int year, String isbn, String publisher) {
        this.title = title;
        this.author = author;
        this.year = year;
        this.isbn = isbn;
        this.publisher = publisher;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getPublisher() {
        return publisher;
    }

    @Override
    public String toString() {
        return id + ". " + title + " (" + author + ", " + year
                + "), ISBN " + isbn + ", издательство " + publisher;
    }
}
