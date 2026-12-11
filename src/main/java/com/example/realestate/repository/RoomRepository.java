package com.example.realestate.repository;

import com.example.realestate.entity.Building;
import com.example.realestate.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {
    public Room save(Room room);

    public Room findById(long id);

    public List<Room> findAllByBuilding(Building building);
}
