package com.example.realestate.repository;

import com.example.realestate.entity.Building;
import com.example.realestate.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BuildingRepository extends JpaRepository<Building, Long> {
    Building save(Building building);

    Optional<Building> findByIdAndMember(Long buildingId, Member member);

    List<Building> findAllByMember(Member member);

    void deleteByIdAndMember(Long id, Member member);

    boolean existsByMember(Member member);

    Optional<Building> findFirstByMemberOrderByIdAsc(Member member);
}
