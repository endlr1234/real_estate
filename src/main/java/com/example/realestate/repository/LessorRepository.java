package com.example.realestate.repository;

import com.example.realestate.entity.Lessor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LessorRepository extends JpaRepository<Lessor,Long> {
    public Lessor save(Lessor lessor);
}
