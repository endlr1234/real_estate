package com.example.realestate.service;

import com.example.realestate.entity.Person;
import com.example.realestate.repository.PersonRepository;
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
    private PersonRepository personRepository;

    @Test
    void 고객_등록() {
        //given
        Person person = Person.builder()
                .name("고객1")
                .phone("010-1234-1234")
                .idNumber("123456-1234567")
                .build();

        //when
        Long personId = personService.createPerson(person);

        //then
        Person findPerson = personRepository.findById(personId).orElse(null);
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

        Person person2 = Person.builder()
                .name("고객2")
                .phone("010-1234-1234")
                .idNumber("123456-1234567")
                .build();

        Person person3 = Person.builder()
                .name("고객3")
                .phone("010-1234-1234")
                .idNumber("123456-1234567")
                .build();

        //when
        personService.createPerson(person);
        personService.createPerson(person2);
        personService.createPerson(person3);

        //then
        List<Person> findPersons = personRepository.findAll();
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

        //when
        Long personId = personService.createPerson(person);
        personService.delete(personId);

        //then
        Person findPerson = personRepository.findById(personId).orElse(null);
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

        //when
        Long personId = personService.createPerson(person);
        Person updatePerson = personRepository.findById(person.getId()).orElse(null);
        updatePerson.update("고객2", "010-4321-4321",null,null);

        //then
        Person findPerson = personRepository.findById(personId).orElse(null);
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

        Person person2 = Person.builder()
                .name("고객2")
                .phone("010-1234-1234")
                .idNumber("123456-1234567")
                .build();

        Person person3 = Person.builder()
                .name("고객3")
                .phone("010-1234-1234")
                .idNumber("123456-1234567")
                .build();

        //when
        personService.createPerson(person);
        personService.createPerson(person2);
        personService.createPerson(person3);

        //then
        assertThat(personService.findAllByNameContaining("고").size()).isEqualTo(3);
        assertThat(personService.findAllByNameContaining("고객1").size()).isEqualTo(1);
        assertThat(personService.findAllByNameContaining("고객4").size()).isEqualTo(0);
        assertThat(personService.findAllByNameContaining("").size()).isEqualTo(3);
    }


}