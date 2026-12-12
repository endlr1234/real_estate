package com.example.realestate.repository;

import com.example.realestate.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PersonRepository extends JpaRepository<Person,Integer> {

    Person save(Person person);

    Optional<Person> findById(Long id);

    List<Person> findAllByNameContaining(String name);

    List<Person> findAll();

    void deleteById(Long id);
}
