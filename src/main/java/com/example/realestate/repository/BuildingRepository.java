package com.example.realestate.repository;

import com.example.realestate.entity.Building;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BuildingRepository extends JpaRepository<Building, Long> {
    public Building save(Building building);

    public Building findById(long id);

    public List<Building> findAll();

    public void deleteById(long id);
}
