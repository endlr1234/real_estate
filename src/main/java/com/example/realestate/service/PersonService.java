package com.example.realestate.service;

import com.example.realestate.dto.PersonDto;
import com.example.realestate.entity.Person;
import com.example.realestate.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonService {

    private final PersonRepository personRepository;

    //사람 정보 저장
    @Transactional
    public Long createPerson(Person person) {
        personRepository.save(person);
        return person.getId();
    }

    //전체 조회
    public List<Person> findAll() {
        return personRepository.findAll();
    }

    //이름으로 검색
    public List<Person> findAllByNameContaining(String name) {
        return personRepository.findAllByNameContaining(name);
    }

    //Id값으로 검생
    public Person findById(Long personId) {
        return personRepository.findById(personId).orElse(null);
    }

    //인원삭제
    @Transactional
    public void delete(Long id) {
        personRepository.deleteById(id);
    }

    //정보 수정
    @Transactional
    public void update(Long id, PersonDto personDto) {
        Person findPerson = personRepository.findById(id).orElse(null);
        findPerson.update(
                personDto.getName(),
                personDto.getPhone(),
                personDto.getIdNumber(),
                personDto.getMemo()
        );
    }
}
