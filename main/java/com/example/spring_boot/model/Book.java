package com.example.spring_boot.model;

public class Book {
    private String isbn;
    private String title;
    private String author;
    private boolean isBorrowed;
    private Integer borrowedBy; // nullable


    public Book() {}

    public Book(String isbn, String title, String author, boolean isBorrowed, Integer borrowedBy) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.isBorrowed = isBorrowed;
        this.borrowedBy = borrowedBy;
    }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public boolean isBorrowed() { return isBorrowed; }
    public void setBorrowed(boolean borrowed) { isBorrowed = borrowed; }

    public Integer getBorrowedBy() { return borrowedBy; }
    public void setBorrowedBy(Integer borrowedBy) { this.borrowedBy = borrowedBy; }
}
