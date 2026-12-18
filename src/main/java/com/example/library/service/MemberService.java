package com.example.library.service;

import com.example.library.dto.MemberRequest;
import com.example.library.dto.MemberResponse;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.model.Member;
import com.example.library.repository.MemberRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public List<MemberResponse> getAll() {
        return memberRepository.findAll().stream().map(this::toResponse).toList();
    }

    public MemberResponse getById(Long id) {
        return toResponse(find(id));
    }

    public MemberResponse create(MemberRequest request) {
        Member member = new Member(request.name(), request.email(), LocalDate.now());
        return toResponse(memberRepository.save(member));
    }

    public MemberResponse update(Long id, MemberRequest request) {
        Member member = find(id);
        member.setName(request.name());
        member.setEmail(request.email());
        return toResponse(memberRepository.save(member));
    }

    public void delete(Long id) {
        Member member = find(id);
        memberRepository.delete(member);
        memberRepository.flush();
    }

    public Member find(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member " + id + " not found"));
    }

    private MemberResponse toResponse(Member m) {
        return new MemberResponse(m.getId(), m.getName(), m.getEmail(), m.getJoinedOn());
    }
}