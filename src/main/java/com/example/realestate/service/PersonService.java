package com.example.realestate.service;

import com.example.realestate.dto.PersonDto;
import com.example.realestate.entity.Member;
import com.example.realestate.entity.Person;
import com.example.realestate.repository.MemberRepository;
import com.example.realestate.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PersonService {

    private final PersonRepository personRepository;
    private final MemberService memberService;

    //고객 정보 저장
    @Transactional
    public Long createPerson(PersonDto personDto, String loginId) {

        Person person = Person.builder()
                .name(personDto.getName())
                .phone(personDto.getPhone())
                .idNumber(personDto.getIdNumber())
                .memo(personDto.getMemo())
                .member(findMember(loginId))
                .build();
        personRepository.save(person);
        log.info("고객 정보 저장 완료 personId = {}, personName = {}", person.getId(), person.getName());
        return person.getId();
    }

    //전체 조회
    public List<PersonDto> findAllByLoginId(String loginId) {
        return personRepository.findAllByMember(findMember(loginId)).stream()
                .map(PersonDto::from)
                .toList();
    }

    //이름으로 검색
    public List<PersonDto> findAllByNameContaining(String name, String loginId) {
        return personRepository.findAllByNameContainingAndMember(name, findMember(loginId)).stream()
                .map(PersonDto::from)
                .toList();
    }

    //Id값으로 검생
    public Person findById(Long personId, String loginId) {
        return personRepository.findByIdAndMember(personId, findMember(loginId)).orElse(null);
    }

    //인원삭제
    @Transactional
    public void delete(Long id,String loginId) {
        personRepository.deleteByIdAndMember(id, findMember(loginId));
        log.info("고객 삭제 완료 personId = {}", id);
    }

    //정보 수정
    @Transactional
    public void update(Long id, PersonDto personDto, String loginId) {
        Person findPerson = personRepository.findByIdAndMember(id, findMember(loginId)).orElse(null);
        findPerson.update(
                personDto.getName(),
                personDto.getPhone(),
                personDto.getIdNumber(),
                personDto.getMemo()
        );

        log.info("고객정보 수정 완료 PersonId = {}", id);
    }

    //회원 조회
    private Member findMember(String LoginId) {
        return memberService.findByLoginId(LoginId);
    }
}
