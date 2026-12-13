package com.example.realestate.service;

import com.example.realestate.dto.MemberDto;
import com.example.realestate.entity.Member;
import com.example.realestate.entity.MemberRole;
import com.example.realestate.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    //회원 저장
    public Long createMember(MemberDto memberDto) {

        Member member = Member.builder()
                .loginId(memberDto.getLoginId())
                .password(passwordEncoder.encode(memberDto.getPassword()))
                .name(memberDto.getName())
                .email(memberDto.getEmail())
                .phone(memberDto.getPhone())
                .memberRole(MemberRole.USER)
                .build();

        Member savedMember = memberRepository.save(member);

        return savedMember.getId();
    }

    public Member findByLoginId(String loginId) {

        return memberRepository.findByLoginId(loginId)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));
    }

    public boolean existsByLoginId(String loginId) {
        return memberRepository.existsByLoginId(loginId);
    }

}
