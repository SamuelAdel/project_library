package com.example.library.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthorRequest(
        @NotBlank(message = "name is required") String name,
        String country
) {}