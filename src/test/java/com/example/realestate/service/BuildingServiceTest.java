package com.example.realestate.service;

import com.example.realestate.dto.BuildingDto;
import com.example.realestate.entity.Building;
import com.example.realestate.entity.Member;
import com.example.realestate.entity.Room;
import com.example.realestate.enums.MemberRole;
import com.example.realestate.enums.MemberStatus;
import com.example.realestate.exception.ResourceNotFoundException;
import com.example.realestate.repository.BuildingRepository;
import com.example.realestate.repository.MemberRepository;
import com.example.realestate.repository.RoomRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class BuildingServiceTest {

    @Autowired
    private BuildingService buildingService;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private EntityManager em;

    @BeforeEach
    void beforeEach() {
        Member member = Member.builder()
                .loginId("spring")
                .password("spring")
                .name("조두익")
                .phone("010-0987-5678")
                .memberRole(MemberRole.USER)
                .memberStatus(MemberStatus.APPROVED)
                .email("en@naver.com")
                .build();

        memberRepository.save(member);
    }

    @Test
    @DisplayName("건물 및 호실 생성")
    void createBuildingTest(){
        //given
        Member member = memberRepository.findByLoginId("spring").orElse(null);

        Building building = Building.builder()
                .unit("101")
                .startFloor(1)
                .endFloor(10)
                .room(4)
                .name("apt")
                .member(member)
                .address("busan")
                .build();

        BuildingDto buildingDto = BuildingDto.from(building);

        //when
        Long findId = buildingService.createBuilding(buildingDto, member.getLoginId());
        Building findBuilding = buildingService.findBuilding(findId, member.getLoginId());
        List<Room> findAllRooms = roomRepository.findAllByBuilding(findBuilding);
        int holeFloor = findBuilding.getEndFloor() - findBuilding.getStartFloor()+1;

        //then
        assertThat(findId).isEqualTo(findBuilding.getId());
        assertThat(findAllRooms).hasSize(holeFloor* findBuilding.getRoom());
    }

    @Test
    @DisplayName("건물 및 호실 삭제, 건물 조회 실패")
    void deleteBuildingTest(){
        //given
        Member member = memberRepository.findByLoginId("spring").orElse(null);

        Building building = Building.builder()
                .unit("101")
                .startFloor(1)
                .endFloor(10)
                .room(4)
                .name("apt")
                .member(member)
                .address("busan")
                .build();

        BuildingDto buildingDto = BuildingDto.from(building);
        Long buildingId = buildingService.createBuilding(buildingDto, member.getLoginId());

        em.flush();
        em.clear();

        //when
        buildingService.deleteBuilding(buildingId, member.getLoginId());

        //then
        assertThatThrownBy(() -> {
            buildingService.findBuilding(buildingId, member.getLoginId());
        }).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("건물 이름, 동, 주소 변경")
    void updateBuildingTest(){
        //given
        Member member = memberRepository.findByLoginId("spring").orElse(null);

        Building building = Building.builder()
                .unit("101")
                .startFloor(1)
                .endFloor(10)
                .room(4)
                .name("apt")
                .member(member)
                .address("busan")
                .build();

        BuildingDto buildingDto = BuildingDto.from(building);
        Long buildingId = buildingService.createBuilding(buildingDto, member.getLoginId());

        //when
        BuildingDto updateBuilding = new BuildingDto();
        updateBuilding.setName("jpa");
        updateBuilding.setUnit("202");
        updateBuilding.setAddress("gimhae");

        buildingService.updateBuilding(buildingId, updateBuilding, member.getLoginId());
        Building findBuilding = buildingService.findBuilding(buildingId, member.getLoginId());

        //then
        assertThat(findBuilding.getName()).isEqualTo("jpa");
        assertThat(findBuilding.getUnit()).isEqualTo("202");
        assertThat(findBuilding.getAddress()).isEqualTo("gimhae");

    }

}