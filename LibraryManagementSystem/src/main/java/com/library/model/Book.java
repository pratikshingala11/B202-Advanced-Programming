package com.library.model;

public class Book {

    private String bookId;
    private String title;
    private String author;
    private String category;
    private int publicationYear;

    public Book(String bookId, String title, String author, String category, int publicationYear) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.publicationYear = publicationYear;
    }

    public String getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public int getPublicationYear() { return publicationYear; }

    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setCategory(String category) { this.category = category; }
    public void setPublicationYear(int publicationYear) { this.publicationYear = publicationYear; }

    @Override
    public String toString() {
        return String.format("Book[ID=%s, Title=%s, Author=%s, Category=%s, Year=%d]",
                bookId, title, author, category, publicationYear);
    }
}
