package com.example.realestate.repository;

import com.example.realestate.entity.Member;
import com.example.realestate.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Notification save(Notification notification);

    List<Notification> findAllByMemberId(Long userId);

    List<Notification> findAllByMemberIdAndAdvertisedFalseAndAdvertisedDateLessThanEqual(Long memberId, LocalDate advertisedDate);

    List<Notification> findAllByMemberIdAndAdvertisedTrue(Long memberId);

    void deleteAllByRoomId(Long roomId);

    void deleteByIdAndMember(Long id, Member member);
}
