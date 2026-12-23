package com.example.realestate.service;

import com.example.realestate.dto.MemberDto;
import com.example.realestate.dto.PersonDto;
import com.example.realestate.entity.Member;
import com.example.realestate.entity.Person;
import com.example.realestate.repository.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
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
    private PersonRepository personRepository;

    private static final String LOGIN_ID = "spring";

    @BeforeEach
    void beforeEach() {
        Member member = Member.builder()
                .loginId(LOGIN_ID)
                .password("abc123")
                .name("hello")
                .email("hello@naver.com")
                .phone("010-1234-5678")
                .build();

        MemberDto memberDto = MemberDto.from(member);

        memberService.createMember(memberDto);
    }

    @Test
    void 고객_등록() {
        //given
        Person person = Person.builder()
                .name("고객1")
                .phone("010-1234-1234")
                .idNumber("123456-1234567")
                .build();

        PersonDto personDto = PersonDto.from(person);

        //when
        Long personId = personService.createPerson(personDto, LOGIN_ID);

        //then
        Person findPerson = personService.findById(personId,LOGIN_ID);
        assertThat(personId).isEqualTo(findPerson.getId());
    }

    @Test
    void 전체_조회(){
        //given
        Person person = Person.builder()
                .name("고객1")
                .phone("010-1234-1234")
                .idNumber("123456-1234567")
                .build();

        PersonDto personDto = PersonDto.from(person);

        Person person2 = Person.builder()
                .name("고객2")
                .phone("010-1234-1234")
                .idNumber("123456-1234567")
                .build();

        PersonDto personDto2 = PersonDto.from(person);

        Person person3 = Person.builder()
                .name("고객3")
                .phone("010-1234-1234")
                .idNumber("123456-1234567")
                .build();

        PersonDto personDto3 = PersonDto.from(person);

        //when
        Long personId = personService.createPerson(personDto, LOGIN_ID);
        Long personId2 = personService.createPerson(personDto2, LOGIN_ID);
        Long personId3 = personService.createPerson(personDto3, LOGIN_ID);

        //then
        List<PersonDto> findPersons = personService.findAllByLoginId(LOGIN_ID);
        assertThat(findPersons.size()).isEqualTo(3);
    }

    @Test
    void 삭제(){
        //given
        Person person = Person.builder()
                .name("고객1")
                .phone("010-1234-1234")
                .idNumber("123456-1234567")
                .build();

        PersonDto personDto = PersonDto.from(person);

        //when
        Long personId = personService.createPerson(personDto, LOGIN_ID);
        personService.delete(personId,LOGIN_ID);

        //then
        Person findPerson = personService.findById(personId,LOGIN_ID);
        assertThat(findPerson).isNull();
    }

    @Test
    void 수정(){
        //given
        Person person = Person.builder()
                .name("고객1")
                .phone("010-1234-1234")
                .idNumber("123456-1234567")
                .build();

        PersonDto personDto = PersonDto.from(person);

        //when
        Long personId = personService.createPerson(personDto, "spring");
        Person updatePerson = personService.findById(person.getId(),LOGIN_ID);
        updatePerson.update("고객2", "010-4321-4321",null,null);

        //then
        Person findPerson = personService.findById(personId,LOGIN_ID);
        assertThat(findPerson.getId()).isEqualTo(personId);
        assertThat(findPerson.getName()).isEqualTo("고객2");
        assertThat(findPerson.getPhone()).isEqualTo("010-4321-4321");
        assertThat(findPerson.getIdNumber()).isNull();
        assertThat(findPerson.getMemo()).isNull();
    }

    @Test
    void 검색(){
        //given
        Person person = Person.builder()
                .name("고객1")
                .phone("010-1234-1234")
                .idNumber("123456-1234567")
                .build();

        PersonDto personDto = PersonDto.from(person);

        Person person2 = Person.builder()
                .name("고객2")
                .phone("010-1234-1234")
                .idNumber("123456-1234567")
                .build();

        PersonDto personDto2 = PersonDto.from(person);

        Person person3 = Person.builder()
                .name("고객3")
                .phone("010-1234-1234")
                .idNumber("123456-1234567")
                .build();

        PersonDto personDto3 = PersonDto.from(person);

        //when
        Long personId = personService.createPerson(personDto, "spring");
        Long personId2 = personService.createPerson(personDto2, "spring");
        Long personId3 = personService.createPerson(personDto3, "spring");

        //then
        assertThat(personService.findAllByNameContaining("고",LOGIN_ID).size()).isEqualTo(3);
        assertThat(personService.findAllByNameContaining("고객1",LOGIN_ID).size()).isEqualTo(1);
        assertThat(personService.findAllByNameContaining("고객4",LOGIN_ID).size()).isEqualTo(0);
        assertThat(personService.findAllByNameContaining("",LOGIN_ID).size()).isEqualTo(3);
    }


}