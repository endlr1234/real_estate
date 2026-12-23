package com.example.realestate.repository;

import com.example.realestate.dto.MemberDto;
import com.example.realestate.entity.Building;
import com.example.realestate.entity.Member;
import com.example.realestate.enums.MemberRole;
import com.example.realestate.enums.MemberStatus;
import com.example.realestate.exception.ResourceNotFoundException;
import com.example.realestate.service.MemberService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


@DataJpaTest
class BuildingRepositoryTest {

    private static final String LOGIN_ID = "spring";

    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private EntityManager em;

    @BeforeEach
    void beforeEach() {
        Member member = Member.builder()
                .loginId(LOGIN_ID)
                .password("spring")
                .name("doit")
                .memberRole(MemberRole.USER)
                .memberStatus(MemberStatus.APPROVED)
                .email("endlr@naver.com")
                .build();

        memberRepository.save(member);
    }

    @Test
    @DisplayName("건물 id와 멤버 정보로 조회")
    void findByIdAndMember(){
        //given
        Member member = memberRepository.findByLoginId(LOGIN_ID).orElse(null);

        Building building = Building.builder()
                .unit("101")
                .startFloor(1)
                .endFloor(10)
                .room(8)
                .name("apt")
                .address("busan")
                .member(member)
                .build();

        buildingRepository.save(building);
        em.flush();
        em.clear();

        //when
        Building findBuilding = buildingRepository.findByIdAndMember(building.getId(), member).orElse(null);

        //then
        assertThat(findBuilding.getId()).isEqualTo(building.getId());
        assertThat(findBuilding.getName()).isEqualTo(building.getName());
        assertThat(findBuilding.getMember().getLoginId()).isEqualTo(building.getMember().getLoginId());
    }

    @Test
    @DisplayName("멤버 정보로 연관된 전체 건물 조회")
    void findAllByMember(){
        //given
        Member member = memberRepository.findByLoginId(LOGIN_ID).orElse(null);

        Building building = Building.builder()
                .unit("101")
                .startFloor(1)
                .endFloor(10)
                .room(8)
                .name("apt")
                .address("busan")
                .member(member)
                .build();

        Building building2 = Building.builder()
                .unit("102")
                .startFloor(1)
                .endFloor(10)
                .room(8)
                .name("apt")
                .address("busan")
                .member(member)
                .build();

        Building building3 = Building.builder()
                .unit("103")
                .startFloor(1)
                .endFloor(10)
                .room(8)
                .name("apt")
                .address("busan")
                .member(member)
                .build();

        buildingRepository.save(building);
        buildingRepository.save(building2);
        buildingRepository.save(building3);
        em.flush();
        em.clear();

        //when
        List<Building> buildings = buildingRepository.findAllByMember(member);

        //then
        assertThat(buildings.size()).isEqualTo(3);
    }

    @Test
    @DisplayName("건물 id와 멤버 정보로 건물 삭제")
    void deleteByIdAndMember(){
        //given
        Member member = memberRepository.findByLoginId(LOGIN_ID).orElse(null);

        Building building = Building.builder()
                .unit("101")
                .startFloor(1)
                .endFloor(10)
                .room(8)
                .name("apt")
                .address("busan")
                .member(member)
                .build();

        buildingRepository.save(building);
        em.flush();
        em.clear();

        //when
        Building findBuilding = buildingRepository.findByIdAndMember(building.getId(), member).orElse(null);
        buildingRepository.deleteByIdAndMember(findBuilding.getId(), member);

        //then
        Building deletedBuilding = buildingRepository.findByIdAndMember(building.getId(), member).orElse(null);
        assertThat(deletedBuilding).isNull();
    }

    @Test
    @DisplayName("회원의 건물 존재 여부")
    void existsByMember(){
        //given
        Member member = memberRepository.findByLoginId(LOGIN_ID).orElse(null);

        Building building = Building.builder()
                .unit("101")
                .startFloor(1)
                .endFloor(10)
                .room(8)
                .name("apt")
                .address("busan")
                .member(member)
                .build();

        buildingRepository.save(building);
        em.flush();
        em.clear();

        //when
        boolean existBuilding = buildingRepository.existsByMember(member);

        //then
        assertThat(existBuilding).isEqualTo(true);
    }

    @Test
    @DisplayName("가장 작은 id의 건물 조회")
    void findFirstByMemberOrderByIdAsc(){
        //given
        Member member = memberRepository.findByLoginId(LOGIN_ID).orElse(null);

        Building building = Building.builder()
                .unit("101")
                .startFloor(1)
                .endFloor(10)
                .room(8)
                .name("apt")
                .address("busan")
                .member(member)
                .build();

        Building building2 = Building.builder()
                .unit("102")
                .startFloor(1)
                .endFloor(10)
                .room(8)
                .name("apt")
                .address("busan")
                .member(member)
                .build();

        Building building3 = Building.builder()
                .unit("103")
                .startFloor(1)
                .endFloor(10)
                .room(8)
                .name("apt")
                .address("busan")
                .member(member)
                .build();

        buildingRepository.save(building);
        buildingRepository.save(building2);
        buildingRepository.save(building3);
        em.flush();
        em.clear();

        //when
        Building firstBuilding = buildingRepository.findFirstByMemberOrderByIdAsc(member).orElse(null);

        //then
        assertThat(firstBuilding.getUnit()).isEqualTo("101");

        //when
        buildingRepository.deleteByIdAndMember(firstBuilding.getId(), member);
        Building secondBuilding = buildingRepository.findFirstByMemberOrderByIdAsc(member).orElse(null);

        //then
        assertThat(secondBuilding.getUnit()).isEqualTo("102");
    }

}