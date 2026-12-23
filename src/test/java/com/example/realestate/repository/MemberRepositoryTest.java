package com.example.realestate.repository;

import com.example.realestate.entity.Member;
import com.example.realestate.enums.MemberRole;
import com.example.realestate.enums.MemberStatus;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class MemberRepositoryTest {

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private EntityManager em;

    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    @DisplayName("id값으로 조회")
    void findById() {
        //given
        Member member = Member.builder()
                .loginId("spring")
                .password("spring")
                .name("doit")
                .memberRole(MemberRole.USER)
                .memberStatus(MemberStatus.APPROVED)
                .phone("010-1234-4321")
                .email("endlr@naver.com")
                .build();

        memberRepository.save(member);

        em.flush();
        em.clear();

        //when
        Member findMember = memberRepository.findById(member.getId()).orElse(null);

        //then
        assertThat(findMember.getLoginId()).isEqualTo(member.getLoginId());
    }

    @Test
    @DisplayName("로그인 ID로 조회")
    void findByLoginId() {
        //given
        Member member = Member.builder()
                .loginId("spring")
                .password("spring")
                .name("doit")
                .memberRole(MemberRole.USER)
                .memberStatus(MemberStatus.APPROVED)
                .phone("010-1234-4321")
                .email("endlr@naver.com")
                .build();

        memberRepository.save(member);

        em.flush();
        em.clear();

        //when
        Member findMember = memberRepository.findByLoginId(member.getLoginId()).orElse(null);

        //then
        assertThat(findMember.getLoginId()).isEqualTo(member.getLoginId());
    }

    @Test
    @DisplayName("로그인 ID로 회원이 존재하는지 확인")
    void existsByLoginId() {
        Member member = Member.builder()
                .loginId("spring")
                .password("spring")
                .name("doit")
                .memberRole(MemberRole.USER)
                .memberStatus(MemberStatus.APPROVED)
                .phone("010-1234-4321")
                .email("endlr@naver.com")
                .build();

        memberRepository.save(member);

        em.flush();
        em.clear();

        //when
        boolean isExistedTrue = memberRepository.existsByLoginId(member.getLoginId());

        //then
        assertThat(isExistedTrue).isEqualTo(true);

        //when
        boolean isExistedFalse = memberRepository.existsByLoginId("a");

        //then
        assertThat(isExistedFalse).isEqualTo(false);
    }

    @Test
    @DisplayName("전체 회원 조회")
    void findAll() {
        //given
        for(int i = 0; i < 15;i++){
            Member member = Member.builder()
                    .loginId(Integer.toString(i))
                    .password("spring")
                    .name("doit")
                    .memberRole(MemberRole.USER)
                    .memberStatus(MemberStatus.APPROVED)
                    .phone("010-1234-43"+Integer.toString(i))
                    .email(Integer.toString(i)+"@naver.com")
                    .build();

            memberRepository.save(member);
        }

        em.flush();
        em.clear();

        Pageable pageable = PageRequest.of(0, 10);

        //when
        Page<Member> members = memberRepository.findAll((Pageable) pageable);

        // then
        assertThat(members.getContent()).hasSize(10);
        assertThat(members.getTotalElements()).isEqualTo(15);
        assertThat(members.getTotalPages()).isEqualTo(2);
        assertThat(members.getNumber()).isEqualTo(0);
        assertThat(members.hasNext()).isTrue();

    }

    @Test
    @DisplayName("회원 삭제")
    void deleteById() {
        //given
        Member member = Member.builder()
                .loginId("spring")
                .password("spring")
                .name("doit")
                .memberRole(MemberRole.USER)
                .memberStatus(MemberStatus.APPROVED)
                .phone("010-1234-4321")
                .email("endlr@naver.com")
                .build();

        memberRepository.save(member);

        em.flush();
        em.clear();

        //when
        memberRepository.deleteById(member.getId());
        Member findMember = memberRepository.findById(member.getId()).orElse(null);

        //then
        assertThat(findMember).isNull();
    }

    @Test
    @DisplayName("비밀번호 인코딩 검증")
    void passwordEncoderTest(){
        //given
        Member member = Member.builder()
                .loginId("spring")
                .password(passwordEncoder.encode("spring"))
                .name("doit")
                .memberRole(MemberRole.USER)
                .memberStatus(MemberStatus.APPROVED)
                .phone("010-1234-4321")
                .email("endlr@naver.com")
                .build();

        memberRepository.save(member);

        em.flush();
        em.clear();

        //when
        Member findMember = memberRepository.findById(member.getId()).orElse(null);

        //then
        assertThat(member.getPassword()).isNotEqualTo("spring");
        assertThat(passwordEncoder.matches("spring", findMember.getPassword())).isTrue();
    }

    @Test
    @DisplayName("로그인ID, Email값 유니크 적용 여부")
    void checkUnique() {
        //given
        Member member = Member.builder()
                .loginId("spring")
                .password("spring")
                .name("doit")
                .memberRole(MemberRole.USER)
                .memberStatus(MemberStatus.APPROVED)
                .phone("010-1234-4321")
                .email("endlr@naver.com")
                .build();

        memberRepository.save(member);

        em.flush();
        em.clear();

        //when
        //로그인 ID가 같은경우
        Member member2 = Member.builder()
                .loginId("spring")
                .password("spring")
                .name("doit")
                .memberRole(MemberRole.USER)
                .memberStatus(MemberStatus.APPROVED)
                .phone("010-1234-4312")
                .email("en@naver.com")
                .build();

        //then
        assertThatThrownBy(() -> {
            memberRepository.saveAndFlush(member2);
        }).isInstanceOf(DataIntegrityViolationException.class);

        //when
        //email이 같은경우
        Member member3 = Member.builder()
                .loginId("sp")
                .password("spring")
                .name("doit")
                .memberRole(MemberRole.USER)
                .memberStatus(MemberStatus.APPROVED)
                .phone("010-1234-4123")
                .email("endlr@naver.com")
                .build();

        //then
        assertThatThrownBy(() -> {
            memberRepository.saveAndFlush(member3);
        }).isInstanceOf(DataIntegrityViolationException.class);

        //when
        //phone이 같은경우
        Member member4 = Member.builder()
                .loginId("sp")
                .password("spring")
                .name("doit")
                .memberRole(MemberRole.USER)
                .memberStatus(MemberStatus.APPROVED)
                .phone("010-1234-4321")
                .email("bk@naver.com")
                .build();

        //then
        assertThatThrownBy(() -> {
            memberRepository.saveAndFlush(member4);
        }).isInstanceOf(DataIntegrityViolationException.class);
    }
}