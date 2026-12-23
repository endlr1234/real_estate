package com.example.realestate.repository;

import com.example.realestate.entity.Member;
import com.example.realestate.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PersonRepository extends JpaRepository<Person,Integer> {

    Person save(Person person);

    Optional<Person> findByIdAndMember(Long id, Member member);

    List<Person> findAllByNameContainingAndMember(String name, Member member);

    List<Person> findAllByMember(Member member);

    void deleteByIdAndMember(Long id, Member member);
}
