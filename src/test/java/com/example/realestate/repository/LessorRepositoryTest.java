package com.example.realestate.repository;

import com.example.realestate.entity.Building;
import com.example.realestate.entity.Lessor;
import com.example.realestate.entity.Room;
import com.example.realestate.enums.Gender;
import com.example.realestate.enums.Mobile;
import jakarta.persistence.EntityManager;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.*;


@DataJpaTest
class LessorRepositoryTest {

    @Autowired
    private LessorRepository lessorRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    private EntityManager em;

    @Test
    @DisplayName("소유자 저장")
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

        buildingRepository.save(building);
        roomRepository.save(room);

        Lessor lessor = Lessor.builder()
                .lessorName("doit")
                .lessorPhone("010-1234-4321")
                .gender(Gender.MALE)
                .mobile(Mobile.KT)
                .build();

        lessorRepository.save(lessor);

        em.flush();
        em.clear();
        //when
        Lessor findLessor = em.find(Lessor.class, 1L);

        //then
        assertThat(findLessor.getId()).isEqualTo(lessor.getId());
        assertThat(findLessor.getLessorName()).isEqualTo(lessor.getLessorName());

    }
}