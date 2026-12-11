package com.example.realestate.repository;

import com.example.realestate.entity.Building;
import com.example.realestate.entity.Member;
import com.example.realestate.entity.Room;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
class RoomRepositoryTest {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private BuildingRepository buildingRepository;

    @PersistenceContext
    private EntityManager em;

    @Test
    void save(){
        //given
        Building building = Building.builder()
                .unit("101")
                .startFloor(1)
                .endFloor(10)
                .room(8)
                .name("apt")
                .address("busan")
                .build();
        Room room = new Room("101",1, building);

        //when
        buildingRepository.save(building);
        roomRepository.save(room);

        em.flush();
        em.clear();

        //then
        Room findRoom = roomRepository.findById(room.getId()).orElse(null);
        assertThat(findRoom.getNumber()).isEqualTo(room.getNumber());
    }

    @Test
    void findAllByBuilding(){
        //given
        Building building = Building.builder()
                .unit("101")
                .startFloor(1)
                .endFloor(10)
                .room(8)
                .name("apt")
                .address("busan")
                .build();

        buildingRepository.save(building);

        Room room = Room.builder()
                .number("101")
                .building(building)
                .build();

        Room room2 = Room.builder()
                .number("102")
                .building(building)
                .build();;

        Room room3 = Room.builder()
                .number("103")
                .building(building)
                .build();

        //when
        roomRepository.save(room);
        roomRepository.save(room2);
        roomRepository.save(room3);

        em.flush();
        em.clear();

        //then
        List<Room> findAllRooms = roomRepository.findAllByBuilding(building);
        assertThat(findAllRooms.size()).isEqualTo(3);
    }

}