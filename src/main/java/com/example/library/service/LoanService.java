package com.example.library.service;

import com.example.library.dto.LoanRequest;
import com.example.library.dto.LoanResponse;
import com.example.library.exception.ConflictException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.model.Book;
import com.example.library.model.Loan;
import com.example.library.model.Member;
import com.example.library.repository.LoanRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookService bookService;
    private final MemberService memberService;

    public LoanService(LoanRepository loanRepository, BookService bookService, MemberService memberService) {
        this.loanRepository = loanRepository;
        this.bookService = bookService;
        this.memberService = memberService;
    }

    public List<LoanResponse> getAll() {
        return loanRepository.findAll().stream().map(this::toResponse).toList();
    }

    public LoanResponse getById(Long id) {
        return toResponse(find(id));
    }

    public List<LoanResponse> getByMember(Long memberId) {
        memberService.find(memberId); // 404 لو العضو مش موجود
        return loanRepository.findByMemberId(memberId).stream().map(this::toResponse).toList();
    }

    public LoanResponse create(LoanRequest request) {
        Book book = bookService.find(request.bookId());
        Member member = memberService.find(request.memberId());

        // Rule 3: نفس العضو ونفس الكتاب ولسه مرجّعوش
        if (loanRepository.existsByBookIdAndMemberIdAndReturnedFalse(book.getId(), member.getId())) {
            throw new ConflictException("This member already has this book and has not returned it yet");
        }

        // Rule 2: كل النسخ برّه
        long outCount = loanRepository.countByBookIdAndReturnedFalse(book.getId());
        if (outCount >= book.getCopies()) {
            throw new ConflictException("All copies of this book are currently borrowed");
        }

        LocalDate today = LocalDate.now();
        Loan loan = new Loan(book, member, today, today.plusDays(14));
        return toResponse(loanRepository.save(loan));
    }

    public LoanResponse returnBook(Long id) {
        Loan loan = find(id);
        // Rule 4: راجع أصلًا
        if (loan.isReturned()) {
            throw new ConflictException("This loan has already been returned");
        }
        loan.setReturned(true);
        return toResponse(loanRepository.save(loan));
    }

    public void delete(Long id) {
        Loan loan = find(id);
        loanRepository.delete(loan);
    }

    private Loan find(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan " + id + " not found"));
    }

    private LoanResponse toResponse(Loan l) {
        return new LoanResponse(l.getId(), l.getBook().getId(), l.getBook().getTitle(),
                l.getMember().getId(), l.getMember().getName(),
                l.getBorrowedOn(), l.getDueOn(), l.isReturned());
    }
}