package com.example.realestate.repository;

import com.example.realestate.entity.Member;
import com.example.realestate.entity.Person;
import com.example.realestate.enums.MemberRole;
import com.example.realestate.enums.MemberStatus;
import jakarta.persistence.EntityManager;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class PersonRepositoryTest {

    private static final String LOGIN_ID = "spring";

    @Autowired
    PersonRepository personRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private EntityManager em;

    @BeforeEach
    void beforeEach() {
        Member member = Member.builder()
                .loginId(LOGIN_ID)
                .password("spring")
                .name("doit")
                .memberRole(MemberRole.USER)
                .memberStatus(MemberStatus.APPROVED)
                .email("endlr@naver.com")
                .build();

        memberRepository.save(member);
    }

    @Test
    @DisplayName("id값과 회원값으로 조회")
    void findByIdAndMember() {
        //given
        Member member = memberRepository.findByLoginId(LOGIN_ID).orElse(null);

        Person person = Person.builder()
                .name("doit")
                .phone("010-1234-4321")
                .member(member)
                .build();

        personRepository.save(person);

        em.flush();
        em.clear();

        //when
        Person findPerson = personRepository.findByIdAndMember(person.getId(), member).orElse(null);

        //then
        assertThat(findPerson.getName()).isEqualTo(person.getName());

    }

    @Test
    @DisplayName("이름으로 관련 모든 고객조회")
    void findAllByNameContainingAndMember() {
        //given
        Member member = memberRepository.findByLoginId(LOGIN_ID).orElse(null);

        Person person = Person.builder()
                .name("doit")
                .phone("010-1234-4321")
                .member(member)
                .build();

        Person person2 = Person.builder()
                .name("ddoit")
                .phone("010-1234-4321")
                .member(member)
                .build();

        Person person3 = Person.builder()
                .name("bkbk")
                .phone("010-1234-4321")
                .member(member)
                .build();

        personRepository.save(person);
        personRepository.save(person2);
        personRepository.save(person3);

        em.flush();
        em.clear();

        //when
        List<Person> personsD = personRepository.findAllByNameContainingAndMember("d", member);

        //then
        assertThat(personsD).hasSize(2);

        //when
        List<Person> personsB = personRepository.findAllByNameContainingAndMember("b", member);

        //then
        assertThat(personsB).hasSize(1);
    }

    @Test
    @DisplayName("회원이 가진 모든 고객 조회")
    void findAllByMember() {
        //given
        Member member = memberRepository.findByLoginId(LOGIN_ID).orElse(null);

        Person person = Person.builder()
                .name("doit")
                .phone("010-1234-4321")
                .member(member)
                .build();

        Person person2 = Person.builder()
                .name("ddoit")
                .phone("010-1234-4321")
                .member(member)
                .build();

        Person person3 = Person.builder()
                .name("bkbk")
                .phone("010-1234-4321")
                .member(member)
                .build();

        personRepository.save(person);
        personRepository.save(person2);
        personRepository.save(person3);

        em.flush();
        em.clear();

        //when
        List<Person> persons = personRepository.findAllByMember(member);

        //then
        assertThat(persons).hasSize(3);
    }

    @Test
    @DisplayName("고객 삭제")
    void deleteByIdAndMember() {
        //given
        Member member = memberRepository.findByLoginId(LOGIN_ID).orElse(null);

        Person person = Person.builder()
                .name("doit")
                .phone("010-1234-4321")
                .member(member)
                .build();

        personRepository.save(person);

        em.flush();
        em.clear();

        //when
        personRepository.deleteByIdAndMember(person.getId(), member);
        Person findPerson = personRepository.findByIdAndMember(person.getId(), member).orElse(null);

        //then
        assertThat(findPerson).isNull();
    }
}