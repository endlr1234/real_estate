package com.example.realestate.service;

import com.example.realestate.dto.BuildingDto;
import com.example.realestate.entity.Building;
import com.example.realestate.entity.Room;
import com.example.realestate.repository.BuildingRepository;
import com.example.realestate.repository.RoomRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class BuildingServiceTest {

    @Autowired
    private BuildingService buildingService;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private BuildingRepository buildingRepository;

    @PersistenceContext
    private EntityManager em;

    @Test
    void createBuildingTest(){
        //given
        Building building = Building.builder()
                .unit("101")
                .startFloor(1)
                .endFloor(10)
                .room(4)
                .name("apt")
                .address("busan")
                .build();

        BuildingDto buildingDto = BuildingDto.from(building);

        //when
        Long findId = buildingService.createBuilding(buildingDto);

        em.flush();
        em.clear();

        //then
        Building findBuilding = buildingRepository.findById(findId).orElse(null);
        assertThat(findId).isEqualTo(findBuilding.getId());
        List<Room> findAllRooms = roomRepository.findAllByBuilding(findBuilding);
        int holeFloor = findBuilding.getEndFloor() - findBuilding.getStartFloor();
        assertThat(findAllRooms.size()).isEqualTo(holeFloor* findBuilding.getRoom());
    }

    @Test
    void deleteBuildingTest(){
        //given
        Building building = Building.builder()
                .unit("101")
                .startFloor(1)
                .endFloor(10)
                .room(4)
                .name("apt")
                .address("busan")
                .build();

        BuildingDto buildingDto = BuildingDto.from(building);
        Long buildingId = buildingService.createBuilding(buildingDto);

        em.flush();
        em.clear();

        //when
        Building foundBuilding = buildingRepository.findById(buildingId).orElse(null);
        buildingRepository.deleteById(buildingId);

        em.flush();
        em.clear();

        //then
        Building findBuilding = buildingRepository.findById(buildingId).orElse(null);
        assertThat(findBuilding).isNull();
        List<Room> findAllRooms = roomRepository.findAllByBuilding(foundBuilding);
        assertThat(findAllRooms.size()).isEqualTo(0);
    }

}