package com.example.realestate.repository.file;

import com.example.realestate.entity.Building;
import com.example.realestate.entity.Member;
import com.example.realestate.entity.Room;
import com.example.realestate.entity.file.RoomFile;
import com.example.realestate.enums.MemberRole;
import com.example.realestate.enums.MemberStatus;
import com.example.realestate.repository.BuildingRepository;
import com.example.realestate.repository.MemberRepository;
import com.example.realestate.repository.RoomRepository;
import jakarta.persistence.EntityManager;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class RoomFileRepositoryTest {

    private static final String LOGIN_ID = "spring";

    @Autowired
    private RoomFileRepository roomFileRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private BuildingRepository buildingRepository;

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


        Building building = Building.builder()
                .unit("101")
                .startFloor(1)
                .endFloor(10)
                .room(8)
                .name("apt")
                .address("busan")
                .member(member)
                .build();
        Room room = new Room("101",1, building);

        buildingRepository.save(building);
        roomRepository.save(room);
    }

    @Test
    @DisplayName("회원정보와 id값으로 조회")
    void findByIdAndRoom_Building_Member() {
        //given
        Member member = memberRepository.findByLoginId(LOGIN_ID).orElse(null);
        Building building = buildingRepository.findAllByMember(member).stream().findFirst().orElse(null);
        Room room = roomRepository.findAllByBuilding(building).stream().findFirst().orElse(null);

        RoomFile roomFile = RoomFile.builder()
                .originalFileName("file.txt")
                .storedFileName(UUID.randomUUID()+"file.txt")
                .filePath("C:/")
                .fileType(".txt")
                .fileSize(100L)
                .room(room)
                .build();

        roomFileRepository.save(roomFile);



        //when
        RoomFile findRoomFile = roomFileRepository.findByIdAndRoom_Building_Member(roomFile.getId(),member).orElse(null);

        //then
        assertThat(findRoomFile.getOriginalFileName()).isEqualTo(roomFile.getOriginalFileName());

    }

    @Test
    @DisplayName("호실에 연관된 모든 파일 조회")
    void findAllByRoomIdAndRoom_Building_Member() {
        //given
        Member member = memberRepository.findByLoginId(LOGIN_ID).orElse(null);
        Building building = buildingRepository.findAllByMember(member).stream().findFirst().orElse(null);
        Room room = roomRepository.findAllByBuilding(building).stream().findFirst().orElse(null);

        RoomFile roomFile = RoomFile.builder()
                .originalFileName("file.txt")
                .storedFileName(UUID.randomUUID()+"file.txt")
                .filePath("C:/")
                .fileType(".txt")
                .fileSize(100L)
                .room(room)
                .build();

        RoomFile roomFile2 = RoomFile.builder()
                .originalFileName("file.txt")
                .storedFileName(UUID.randomUUID()+"file.txt")
                .filePath("C:/")
                .fileType(".txt")
                .fileSize(100L)
                .room(room)
                .build();

        RoomFile roomFile3 = RoomFile.builder()
                .originalFileName("file.txt")
                .storedFileName(UUID.randomUUID()+"file.txt")
                .filePath("C:/")
                .fileType(".txt")
                .fileSize(100L)
                .room(room)
                .build();

        roomFileRepository.save(roomFile);
        roomFileRepository.save(roomFile2);
        roomFileRepository.save(roomFile3);



        //when
        List<RoomFile> findRoomFiles = roomFileRepository.findAllByRoomIdAndRoom_Building_Member(room.getId(),member);

        //then
        assertThat(findRoomFiles).hasSize(3);
    }

    @Test
    @DisplayName("파일 삭제")
    void deleteById() {
        //given
        Member member = memberRepository.findByLoginId(LOGIN_ID).orElse(null);
        Building building = buildingRepository.findAllByMember(member).stream().findFirst().orElse(null);
        Room room = roomRepository.findAllByBuilding(building).stream().findFirst().orElse(null);

        RoomFile roomFile = RoomFile.builder()
                .originalFileName("file.txt")
                .storedFileName(UUID.randomUUID()+"file.txt")
                .filePath("C:/")
                .fileType(".txt")
                .fileSize(100L)
                .room(room)
                .build();

        roomFileRepository.save(roomFile);

        //when
        roomFileRepository.deleteById(roomFile.getId());
        RoomFile findRoomFile = roomFileRepository.findByIdAndRoom_Building_Member(roomFile.getId(),member).orElse(null);

        //then
        assertThat(findRoomFile).isNull();
    }
}