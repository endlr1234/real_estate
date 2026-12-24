package com.example.realestate.service;

import com.example.realestate.dto.MemberDto;
import com.example.realestate.entity.Member;
import com.example.realestate.enums.MemberRole;
import com.example.realestate.enums.MemberStatus;
import com.example.realestate.repository.MemberRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class MemberServiceTest {

    @Autowired
    private MemberService memberService;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager em;

    @Test
    @DisplayName("회원가입")
    void createMember(){
        //given
        Member member = Member.builder()
                .loginId("spring")
                .password("abc123")
                .name("hello")
                .email("hello@naver.com")
                .phone("010-2345-6789")
                .build();

        MemberDto memberDto = MemberDto.from(member);

        //when
        Long memberId = memberService.createMember(memberDto);

        em.flush();
        em.clear();

        //then
        Member findMember = memberRepository.findById(memberId).orElse(null);
        assertThat(findMember.getLoginId()).isEqualTo("spring");
        assertThat(passwordEncoder.matches("abc123", findMember.getPassword())).isTrue();
        assertThat(findMember.getName()).isEqualTo("hello");
        assertThat(findMember.getEmail()).isEqualTo("hello@naver.com");
        assertThat(findMember.getPhone()).isEqualTo("010-2345-6789");
        assertThat(findMember.getMemberRole()).isEqualTo(MemberRole.USER);

    }

    @Test
    @DisplayName("회원 승인 거절 확인")
    void confirmMember(){
        //given
        Member member = Member.builder()
                .loginId("spring2")
                .password("abc123")
                .name("hello")
                .email("hello2@naver.com")
                .phone("010-4132-5678")
                .build();

        MemberDto memberDto = MemberDto.from(member);
        Long memberId = memberService.createMember(memberDto);

        em.flush();
        em.clear();

        //when
        member.confirmMember(MemberStatus.APPROVED);

        //then
        assertThat(member.getMemberStatus()).isEqualTo(MemberStatus.APPROVED);

        //when
        member.confirmMember(MemberStatus.REJECTED);

        //then
        assertThat(member.getMemberStatus()).isEqualTo(MemberStatus.REJECTED);
    }

    @Test
    @DisplayName("회원 수정")
    void updateMember(){
        //given
        Member member = Member.builder()
                .loginId("spring3")
                .password("abc123")
                .name("hello")
                .email("hello3@naver.com")
                .phone("010-1234-5876")
                .build();

        MemberDto memberDto = MemberDto.from(member);
        Long memberId = memberService.createMember(memberDto);

        em.flush();
        em.clear();

        //when
        Member findMember = memberRepository.findById(memberId).orElse(null);
        Member editMember = Member.builder()
                .loginId(findMember.getLoginId())
                .password("bca321")
                .name("hollow")
                .email("hawl@naver.com")
                .phone("010-5678-1234")
                .build();

        MemberDto editMemberDto = MemberDto.from(editMember);
        memberService.updateMember(editMemberDto, findMember.getLoginId());

        em.flush();
        em.clear();

        Member findEditMember = memberRepository.findById(findMember.getId()).orElse(null);

        //then
        assertThat(findEditMember.getLoginId()).isEqualTo(editMember.getLoginId());
        assertThat(passwordEncoder.matches(editMember.getPassword(), findEditMember.getPassword())).isTrue();
        assertThat(findEditMember.getName()).isEqualTo(editMember.getName());
        assertThat(findEditMember.getPhone()).isEqualTo(editMember.getPhone());
        assertThat(findEditMember.getEmail()).isEqualTo(editMember.getEmail());
    }

}