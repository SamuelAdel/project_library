package com.example.library.dto;

import jakarta.validation.constraints.NotNull;

public record LoanRequest(
        @NotNull(message = "bookId is required") Long bookId,
        @NotNull(message = "memberId is required") Long memberId
) {}