package com.example.realestate.service.file;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class RoomFileServiceTest {

    @Autowired
    private RoomFileService roomFileService;

    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    private RoomRepository roomRepository;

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

        Building building = Building.builder()
                .unit("101")
                .startFloor(1)
                .endFloor(10)
                .room(4)
                .name("apt")
                .member(member)
                .address("busan")
                .build();

        buildingRepository.save(building);
    }

    @Test
    @DisplayName("파일 업로드")
    void uploadFile() throws IOException {
        // given
        Member member = memberRepository.findByLoginId("spring").orElse(null);
        Building building = buildingRepository.findAllByMember(member).getFirst();
        Room room = new Room("101",1, building);

        roomRepository.save(room);

        em.flush();
        em.clear();

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "계약서.pdf",
                "application/pdf",
                "테스트 파일 내용".getBytes(StandardCharsets.UTF_8)
        );

        List<MultipartFile> files = new ArrayList<>();
        files.add(file);



        //when
        roomFileService.uploadFile(room.getId(), files, member.getLoginId());

        em.flush();
        em.clear();

        RoomFile findRoomFile = roomFileService.getRoomFiles(room.getId(), member.getLoginId()).getFirst();
        Path savedPath = Paths.get(findRoomFile.getFilePath());

        //then
        assertThat(findRoomFile.getOriginalFileName()).isEqualTo(file.getOriginalFilename());
        assertThat(findRoomFile.getRoom().getId()).isEqualTo(room.getId());
        assertThat(findRoomFile.getFileSize()).isEqualTo(file.getSize());
        assertThat(Files.exists(savedPath)).isTrue();
        assertThat(Files.size(savedPath)).isEqualTo(file.getSize());
    }

    @Test
    @DisplayName("파일 삭제")
    void deleteById() {
        // given
        Member member = memberRepository.findByLoginId("spring").orElse(null);
        Building building = buildingRepository.findAllByMember(member).getFirst();
        Room room = new Room("101",1, building);

        roomRepository.save(room);

        em.flush();
        em.clear();

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "계약서.pdf",
                "application/pdf",
                "테스트 파일 내용".getBytes(StandardCharsets.UTF_8)
        );

        List<MultipartFile> files = new ArrayList<>();
        files.add(file);



        //when
        roomFileService.uploadFile(room.getId(), files, member.getLoginId());

        em.flush();
        em.clear();

        RoomFile findRoomFile = roomFileService.getRoomFiles(room.getId(), member.getLoginId()).getFirst();
        roomFileService.deleteById(findRoomFile.getId(), member.getLoginId());

        List<RoomFile> deleteCheck = roomFileService.getRoomFiles(room.getId(), member.getLoginId());

        //then
        assertThat(deleteCheck).isEmpty();
    }
}