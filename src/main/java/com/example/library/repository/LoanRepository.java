package com.example.library.repository;

import com.example.library.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    long countByBookIdAndReturnedFalse(Long bookId);
    boolean existsByBookIdAndMemberIdAndReturnedFalse(Long bookId, Long memberId);
    List<Loan> findByMemberId(Long memberId);
}