package com.example.realestate.repository;

import com.example.realestate.entity.Building;
import com.example.realestate.entity.Member;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;


@DataJpaTest
class BuildingRepositoryTest {

    @Autowired
    private BuildingRepository buildingRepository;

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

        //when
        buildingRepository.save(building);

        //then
        Building findBuilding = buildingRepository.findById(building.getId()).orElse(null);
        assertThat(findBuilding.getName()).isEqualTo(building.getName());

    }

}