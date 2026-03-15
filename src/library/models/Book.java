package library.models;

import java.io.Serializable;
public class Book implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String isbn;
    private String title;
    private String author;
    private String category;
    private String publisher;
    private int year;
    private int totalCopies;
    private int availableCopies;
    private double price;
    private String addedAt;

    public Book() {}

    public Book(String isbn, String title, String author, String category,
                String publisher, int year, int totalCopies, double price) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.category = category;
        this.publisher = publisher;
        this.year = year;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
        this.price = price;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getAddedAt() { return addedAt; }
    public void setAddedAt(String addedAt) { this.addedAt = addedAt; }

    public boolean isAvailable() { return availableCopies > 0; }

    @Override
    public String toString() { return title + " (" + isbn + ")"; }
}
