package com.example.library.dto;

import java.time.LocalDate;

public record LoanResponse(Long id, Long bookId, String bookTitle, Long memberId, String memberName,
                           LocalDate borrowedOn, LocalDate dueOn, boolean returned) {}