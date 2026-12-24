package com.example.realestate.repository;

import com.example.realestate.entity.Building;
import com.example.realestate.entity.Member;
import com.example.realestate.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {
    Room save(Room room);

    Optional<Room> findByIdAndBuilding_Member(Long id, Member member);

    List<Room> findAllByBuilding(Building building);

}
