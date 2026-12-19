public class Book {
    private long id;
    private String title;
    private String author;
    private int year;
    private String isbn;
    private String publisher;

    public Book(long id, String title, String author, int year,
                String isbn, String publisher) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.year = year;
        this.isbn = isbn;
        this.publisher = publisher;
    }

    public String getIsbn() {
        return isbn;
    }

    @Override
    public String toString() {
        return id + ", " + title + ", " + author + ", " + year
                + ", " + isbn + ", " + publisher;
    }
}
