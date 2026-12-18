package com.example.library.service;

import com.example.library.dto.BookRequest;
import com.example.library.dto.BookResponse;
import com.example.library.exception.ConflictException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.model.Author;
import com.example.library.model.Book;
import com.example.library.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorService authorService;

    public BookService(BookRepository bookRepository, AuthorService authorService) {
        this.bookRepository = bookRepository;
        this.authorService = authorService;
    }

    public List<BookResponse> getAll() {
        return bookRepository.findAll().stream().map(this::toResponse).toList();
    }

    public BookResponse getById(Long id) {
        return toResponse(find(id));
    }

    public List<BookResponse> getByAuthor(Long authorId) {
        authorService.find(authorId); // 404 لو المؤلف مش موجود
        return bookRepository.findByAuthorId(authorId).stream().map(this::toResponse).toList();
    }

    public BookResponse create(BookRequest request) {
        Author author = authorService.find(request.authorId());
        if (bookRepository.existsByIsbn(request.isbn())) {
            throw new ConflictException("A book with isbn " + request.isbn() + " already exists");
        }
        Book book = new Book(request.title(), request.isbn(), request.publishedYear(), request.copies(), author);
        return toResponse(bookRepository.save(book));
    }

    public BookResponse update(Long id, BookRequest request) {
        Book book = find(id);
        Author author = authorService.find(request.authorId());
        if (bookRepository.existsByIsbnAndIdNot(request.isbn(), id)) {
            throw new ConflictException("A book with isbn " + request.isbn() + " already exists");
        }
        book.setTitle(request.title());
        book.setIsbn(request.isbn());
        book.setPublishedYear(request.publishedYear());
        book.setCopies(request.copies());
        book.setAuthor(author);
        return toResponse(bookRepository.save(book));
    }

    public void delete(Long id) {
        Book book = find(id);
        bookRepository.delete(book);
        bookRepository.flush();
    }

    public Book find(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book " + id + " not found"));
    }

    private BookResponse toResponse(Book b) {
        return new BookResponse(b.getId(), b.getTitle(), b.getIsbn(), b.getPublishedYear(),
                b.getCopies(), b.getAuthor().getId(), b.getAuthor().getName());
    }
}