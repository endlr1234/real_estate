package com.example.realestate.service;

import com.example.realestate.dto.BuildingDto;
import com.example.realestate.dto.LessorDto;
import com.example.realestate.dto.RoomDto;
import com.example.realestate.entity.*;
import com.example.realestate.enums.*;
import com.example.realestate.repository.LessorRepository;
import com.example.realestate.repository.MemberRepository;
import com.example.realestate.repository.PersonRepository;
import com.example.realestate.repository.RoomRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class RoomServiceTest {

    @Autowired
    private RoomService roomService;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private BuildingService buildingService;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private LessorRepository lessorRepository;

    @Autowired
    private EntityManager em;

    @BeforeEach
    void beforeEach() {
        Member member = Member.builder()
                .loginId("spring")
                .password("abc123")
                .name("hello")
                .email("hello@naver.com")
                .phone("010-3456-7890")
                .memberRole(MemberRole.USER)
                .memberStatus(MemberStatus.APPROVED)
                .build();

        memberRepository.save(member);

        Building building = Building.builder()
                .unit("101")
                .startFloor(1)
                .endFloor(1)
                .room(1)
                .name("apt")
                .member(member)
                .address("busan")
                .build();

        BuildingDto buildingDto = BuildingDto.from(building);
        buildingService.createBuilding(buildingDto, member.getLoginId());

        Person person = Person.builder()
                .name("고객")
                .phone("010-1094-1234")
                .idNumber("123456-1289567")
                .member(member)
                .build();

        personRepository.save(person);
    }

    @Test
    @DisplayName("호실 정보 수정, 알림 생성, 채권 최고액 계산")
    void updateRoom() {
        //given
        Member member = memberRepository.findByLoginId("spring").orElse(null);
        Building building = buildingService.findFirstByMember(member);
        Person tenant = personRepository.findAllByMember(member).getFirst();
        Room room = roomRepository.findAllByBuilding(building).getFirst();

        Lessor lessor = Lessor.builder()
                .gender(Gender.MALE)
                .lessorName("hello")
                .mobile(Mobile.KT)
                .lessorPhone("010-1094-1234")
                .room(room)
                .build();

        Lessor lessor2 = Lessor.builder()
                .gender(Gender.MALE)
                .lessorName("hello2")
                .mobile(Mobile.SKT)
                .lessorPhone("010-9410-1234")
                .room(room)
                .build();

        lessorRepository.save(lessor);
        lessorRepository.save(lessor2);

        em.flush();
        em.clear();

        List<Lessor> lessors = new ArrayList<>();
        lessors.add(lessor);
        lessors.add(lessor2);

        RoomDto roomDto = new RoomDto(
                room.getId(),
                room.getNumber(),
                tenant.getId(),
                tenant.getName(),
                tenant.getPhone(),
                RoomStatus.JEONSE,
                room.getBelongingFloor(),
                "memo",
                LocalDateTime.now(),
                false,
                LocalDate.of(2026,12,24),
                LocalDate.of(2026, 12, 28),
                1200000000L,
                0L,
                MaxAmountRatio.RATIO_120,
                lessors.stream().map(LessorDto::from).toList()
        );

        //when
        roomService.updateRoom(room.getId(), member.getLoginId(), roomDto);

        em.flush();
        em.clear();

        Room findRoom = roomService.findById(room.getId(), member.getLoginId());

        //then
        assertThat(findRoom.getNumber()).isEqualTo(room.getNumber());
        assertThat(findRoom.getTenant().getId()).isEqualTo(tenant.getId());
        assertThat(findRoom.getTenant().getName()).isEqualTo(tenant.getName());
        assertThat(findRoom.getTenant().getIdNumber()).isEqualTo(tenant.getIdNumber());
        assertThat(findRoom.getStatus()).isEqualTo(RoomStatus.JEONSE);
        assertThat(findRoom.getText()).isEqualTo("memo "+LocalDate.now());
        assertThat(findRoom.isAdvertised()).isEqualTo(false);
        assertThat(findRoom.getContractDate()).isEqualTo(LocalDate.of(2026,12,24));
        assertThat(findRoom.getExpirationDate()).isEqualTo(LocalDate.of(2026, 12, 28));
        assertThat(findRoom.getLessors()).hasSize(2);
        assertThat(findRoom.getMaximumSecuredAmount()).isEqualTo(1200000000L);
        assertThat(findRoom.getMaxAmountRatio()).isEqualTo(MaxAmountRatio.RATIO_120);

        //채권 최고액 계산
        assertThat(findRoom.getUnsubstantiatedAmount()).isEqualTo(1000000000L);

        //알림 생성 확인
        assertThat(findRoom.getNotifications()).hasSize(2);

    }
}