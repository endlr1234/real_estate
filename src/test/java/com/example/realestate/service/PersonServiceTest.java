package com.example.realestate.service;

import com.example.realestate.dto.MemberDto;
import com.example.realestate.dto.PersonDto;
import com.example.realestate.entity.Member;
import com.example.realestate.entity.Person;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class PersonServiceTest {

    @Autowired
    private PersonService personService;

    @Autowired
    private MemberService memberService;

    @Autowired
    private EntityManager em;

    private static final String LOGIN_ID = "spring";

    @BeforeEach
    void beforeEach() {
        Member member = Member.builder()
                .loginId(LOGIN_ID)
                .password("abc123")
                .name("hello")
                .email("hello@naver.com")
                .phone("010-3456-7890")
                .build();

        MemberDto memberDto = MemberDto.from(member);

        memberService.createMember(memberDto);
    }

    @Test
    @DisplayName("고객 등록")
    void createPerson() {
        //given
        Person person = Person.builder()
                .name("고객1")
                .phone("010-1094-1234")
                .idNumber("123456-1289567")
                .build();

        PersonDto personDto = PersonDto.from(person);

        //when
        Long personId = personService.createPerson(personDto, LOGIN_ID);

        em.flush();
        em.clear();

        //then
        Person findPerson = personService.findById(personId,LOGIN_ID);
        assertThat(personId).isEqualTo(findPerson.getId());
    }

    @Test
    @DisplayName("회원이 관리하는 전체 고객 조회")
    void findAllByLoginId() {
        //given
        Person person = Person.builder()
                .name("고객1")
                .phone("010-1874-1234")
                .idNumber("128956-4444567")
                .build();

        PersonDto personDto = PersonDto.from(person);

        Person person2 = Person.builder()
                .name("고객2")
                .phone("010-4321-1234")
                .idNumber("123456-3654321")
                .build();

        PersonDto personDto2 = PersonDto.from(person2);

        Person person3 = Person.builder()
                .name("고객3")
                .phone("010-1234-7890")
                .idNumber("654321-1239767")
                .build();

        PersonDto personDto3 = PersonDto.from(person3);

        //when
        Long personId = personService.createPerson(personDto, LOGIN_ID);
        Long personId2 = personService.createPerson(personDto2, LOGIN_ID);
        Long personId3 = personService.createPerson(personDto3, LOGIN_ID);

        em.flush();
        em.clear();

        //then
        List<PersonDto> findPersons = personService.findAllByLoginId(LOGIN_ID);
        assertThat(findPersons.size()).isEqualTo(3);
    }

    @Test
    @DisplayName("고객 삭제")
    void deletePerson() {
        //given
        Person person = Person.builder()
                .name("고객1")
                .phone("010-1904-1234")
                .idNumber("123906-1234567")
                .build();

        PersonDto personDto = PersonDto.from(person);
        Long personId = personService.createPerson(personDto, LOGIN_ID);

        em.flush();
        em.clear();

        //when
        personService.delete(personId,LOGIN_ID);

        //then
        Person findPerson = personService.findById(personId,LOGIN_ID);
        assertThat(findPerson).isNull();
    }

    @Test
    @DisplayName("고객 정보 수정")
    void editPerson() {
        //given
        Person person = Person.builder()
                .name("고객1")
                .phone("010-1234-1234")
                .idNumber("123456-1234567")
                .build();

        PersonDto personDto = PersonDto.from(person);

        Long personId = personService.createPerson(personDto, "spring");

        em.flush();
        em.clear();

        //when
        Person updatePerson = personService.findById(personId,LOGIN_ID);
        updatePerson.update("고객2", "010-4321-4321",null,null);

        em.flush();
        em.clear();

        Person findPerson = personService.findById(personId,LOGIN_ID);

        //then
        assertThat(findPerson.getId()).isEqualTo(personId);
        assertThat(findPerson.getName()).isEqualTo("고객2");
        assertThat(findPerson.getPhone()).isEqualTo("010-4321-4321");
        assertThat(findPerson.getIdNumber()).isNull();
        assertThat(findPerson.getMemo()).isNull();
    }

    @Test
    @DisplayName("고객 이름 검색")
    void findByAllByNameContaining() {
        //given
        Person person = Person.builder()
                .name("고객1")
                .phone("010-2345-1234")
                .idNumber("154326-3334567")
                .build();

        PersonDto personDto = PersonDto.from(person);

        Person person2 = Person.builder()
                .name("고객2")
                .phone("010-3456-1234")
                .idNumber("123456-7234561")
                .build();

        PersonDto personDto2 = PersonDto.from(person2);

        Person person3 = Person.builder()
                .name("고객3")
                .phone("010-4567-7890")
                .idNumber("654321-1234567")
                .build();

        PersonDto personDto3 = PersonDto.from(person3);

        //when
        Long personId = personService.createPerson(personDto, "spring");
        Long personId2 = personService.createPerson(personDto2, "spring");
        Long personId3 = personService.createPerson(personDto3, "spring");

        em.flush();
        em.clear();

        //then
        assertThat(personService.findAllByNameContaining("고",LOGIN_ID).size()).isEqualTo(3);
        assertThat(personService.findAllByNameContaining("고객1",LOGIN_ID).size()).isEqualTo(1);
        assertThat(personService.findAllByNameContaining("고객4",LOGIN_ID).size()).isEqualTo(0);
        assertThat(personService.findAllByNameContaining("",LOGIN_ID).size()).isEqualTo(3);
    }


}