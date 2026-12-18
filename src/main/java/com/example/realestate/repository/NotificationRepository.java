package com.example.realestate.repository;

import com.example.realestate.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Notification save(Notification notification);

    void deleteAllByRoomId(Long roomId);
}
