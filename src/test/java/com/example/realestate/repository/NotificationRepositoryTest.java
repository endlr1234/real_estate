package com.example.realestate.repository;

import com.example.realestate.entity.Building;
import com.example.realestate.entity.Member;
import com.example.realestate.entity.Notification;
import com.example.realestate.entity.Room;
import com.example.realestate.enums.MemberRole;
import com.example.realestate.enums.MemberStatus;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class NotificationRepositoryTest {

    @Autowired
    private NotificationRepository notificationRepository;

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
                .loginId("spring")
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
    @DisplayName("회원의 금일과 이전에 알림이 안된 알림 조회")
    void findAllByMemberAndAdvertisedFalseAndAdvertisedDateLessThanEqual() {
        //given
        Member member = memberRepository.findByLoginId("spring").orElse(null);
        Building building = buildingRepository.findAllByMember(member).stream().findFirst().orElse(null);
        Room room = roomRepository.findAllByBuilding(building).stream().findFirst().orElse(null);

        Notification notification = new Notification(LocalDate.of(2026, 12, 20),"message1",member,room);
        Notification notification2 = new Notification(LocalDate.of(2026, 12, 22),"message2",member,room);
        Notification notification3 = new Notification(LocalDate.of(2026, 12, 25),"message3",member,room);

        notificationRepository.save(notification);
        notificationRepository.save(notification2);
        notificationRepository.save(notification3);

        em.flush();
        em.clear();

        //when
        List<Notification> notifications = notificationRepository.findAllByMemberAndAdvertisedFalseAndAdvertisedDateLessThanEqual(
                member,LocalDate.of(2026,12,22));

        //then
        assertThat(notifications).hasSize(2);
    }

    @Test
    @DisplayName("알림이 완료된 알림 조회")
    void findAllByMemberAndAdvertisedTrue() {
        //given
        Member member = memberRepository.findByLoginId("spring").orElse(null);
        Building building = buildingRepository.findAllByMember(member).stream().findFirst().orElse(null);
        Room room = roomRepository.findAllByBuilding(building).stream().findFirst().orElse(null);

        Notification notification = new Notification(LocalDate.of(2026, 12, 20),"message1",member,room);
        notification.updateAdvertised(true);

        Notification notification2 = new Notification(LocalDate.of(2026, 12, 22),"message2",member,room);
        Notification notification3 = new Notification(LocalDate.of(2026, 12, 25),"message3",member,room);

        notificationRepository.save(notification);
        notificationRepository.save(notification2);
        notificationRepository.save(notification3);

        em.flush();
        em.clear();

        //when
        List<Notification> notifications = notificationRepository.findAllByMemberAndAdvertisedTrue(member);

        //then
        assertThat(notifications).hasSize(1);
    }

    @Test
    @DisplayName("호실과 연관된 모든 알림 삭제")
    void deleteByAllRoomId(){
        //given
        Member member = memberRepository.findByLoginId("spring").orElse(null);
        Building building = buildingRepository.findAllByMember(member).stream().findFirst().orElse(null);
        Room room = roomRepository.findAllByBuilding(building).stream().findFirst().orElse(null);

        Notification notification = new Notification(LocalDate.of(2026, 12, 20),"message1",member,room);
        Notification notification2 = new Notification(LocalDate.of(2026, 12, 22),"message2",member,room);
        Notification notification3 = new Notification(LocalDate.of(2026, 12, 25),"message3",member,room);

        notificationRepository.save(notification);
        notificationRepository.save(notification2);
        notificationRepository.save(notification3);

        em.flush();
        em.clear();

        //when
        notificationRepository.deleteAllByRoomId(room.getId());
        List<Notification> notifications = notificationRepository.findAllByMemberAndAdvertisedTrue(member);

        //then
        assertThat(notifications).hasSize(0);
    }

    @Test
    @DisplayName("알림 삭제")
    void deleteByIdAndMember() {
        //given
        Member member = memberRepository.findByLoginId("spring").orElse(null);
        Building building = buildingRepository.findAllByMember(member).stream().findFirst().orElse(null);
        Room room = roomRepository.findAllByBuilding(building).stream().findFirst().orElse(null);

        Notification notification = new Notification(LocalDate.of(2026, 12, 20),"message1",member,room);
        notification.updateAdvertised(true);

        notificationRepository.save(notification);

        em.flush();
        em.clear();

        //when
        notificationRepository.deleteByIdAndMember(notification.getId(), member);
        List<Notification> notifications = notificationRepository.findAllByMemberAndAdvertisedTrue(member);

        //then
        assertThat(notifications).hasSize(0);
    }
}