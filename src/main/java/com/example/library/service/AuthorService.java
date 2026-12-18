package com.example.library.service;

import com.example.library.dto.AuthorRequest;
import com.example.library.dto.AuthorResponse;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.model.Author;
import com.example.library.repository.AuthorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthorService {

    private final AuthorRepository authorRepository;

    public AuthorService(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    public List<AuthorResponse> getAll() {
        return authorRepository.findAll().stream().map(this::toResponse).toList();
    }

    public AuthorResponse getById(Long id) {
        return toResponse(find(id));
    }

    public AuthorResponse create(AuthorRequest request) {
        Author author = new Author(request.name(), request.country());
        return toResponse(authorRepository.save(author));
    }

    public AuthorResponse update(Long id, AuthorRequest request) {
        Author author = find(id);
        author.setName(request.name());
        author.setCountry(request.country());
        return toResponse(authorRepository.save(author));
    }

    public void delete(Long id) {
        Author author = find(id);
        authorRepository.delete(author);
        authorRepository.flush(); // عشان الـ 409 يتعمل هنا لو فيه كتب بتشاور عليه
    }

    public Author find(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author " + id + " not found"));
    }

    private AuthorResponse toResponse(Author a) {
        return new AuthorResponse(a.getId(), a.getName(), a.getCountry());
    }
}