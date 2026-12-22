package com.example.realestate.service;

import com.example.realestate.dto.MemberDto;
import com.example.realestate.entity.Member;
import com.example.realestate.entity.MemberRole;
import com.example.realestate.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class MemberServiceTest {

    @Autowired
    private MemberService memberService;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void 회원가입(){
        //given
        Member member = Member.builder()
                .loginId("spring")
                .password("abc123")
                .name("hello")
                .email("hello@naver.com")
                .phone("010-1234-5678")
                .build();

        MemberDto memberDto = MemberDto.from(member);

        //when
        Long memberId = memberService.createMember(memberDto);

        //then
        Member findMember = memberRepository.findById(memberId).orElse(null);
        assertThat(findMember.getLoginId()).isEqualTo("spring");
        assertThat(passwordEncoder.matches("abc123", findMember.getPassword())).isTrue();
        assertThat(findMember.getName()).isEqualTo("hello");
        assertThat(findMember.getEmail()).isEqualTo("hello@naver.com");
        assertThat(findMember.getPhone()).isEqualTo("010-1234-5678");
        assertThat(findMember.getMemberRole()).isEqualTo(MemberRole.USER);

    }

}