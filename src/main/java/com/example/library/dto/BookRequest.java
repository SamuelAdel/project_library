package com.example.library.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BookRequest(
        @NotBlank(message = "title is required") String title,
        @NotBlank(message = "isbn is required") String isbn,
        @Min(value = 1450, message = "publishedYear must be >= 1450")
        @Max(value = 2100, message = "publishedYear must be <= 2100") int publishedYear,
        @Min(value = 1, message = "copies must be at least 1") int copies,
        @NotNull(message = "authorId is required") Long authorId
) {}