package com.example.library.model;

import jakarta.persistence.*;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String isbn;
    private int publishedYear;
    private int copies;

    @ManyToOne
    @JoinColumn(name = "author_id")
    private Author author;

    protected Book() {}

    public Book(String title, String isbn, int publishedYear, int copies, Author author) {
        this.title = title;
        this.isbn = isbn;
        this.publishedYear = publishedYear;
        this.copies = copies;
        this.author = author;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getIsbn() { return isbn; }
    public int getPublishedYear() { return publishedYear; }
    public int getCopies() { return copies; }
    public Author getAuthor() { return author; }

    public void setTitle(String title) { this.title = title; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public void setPublishedYear(int publishedYear) { this.publishedYear = publishedYear; }
    public void setCopies(int copies) { this.copies = copies; }
    public void setAuthor(Author author) { this.author = author; }
}