package com.example.library.dto;

public record BookResponse(Long id, String title, String isbn, int publishedYear, int copies, Long authorId, String authorName) {}