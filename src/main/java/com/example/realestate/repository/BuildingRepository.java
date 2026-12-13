package com.example.realestate.repository;

import com.example.realestate.entity.Building;
import com.example.realestate.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BuildingRepository extends JpaRepository<Building, Long> {
    public Building save(Building building);

    public Optional<Building> findById(Long buildingId);

    public Optional<Building> findByIdAndMemberId(Long buildingId, Long memberId);

    public List<Building> findAllByMember(Member member);

    public void deleteById(Long id);

    boolean existsByMember(Member member);

    Optional<Building> findFirstByMemberOrderByIdAsc(Member member);
}
