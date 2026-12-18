package com.example.realestate.service;

import com.example.realestate.entity.Member;
import com.example.realestate.entity.Notification;
import com.example.realestate.entity.Room;
import com.example.realestate.repository.NotificationRepository;
import com.example.realestate.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private static final List<Integer> NOTIFICATION_MONTHS = List.of(3, 6);

    private final NotificationRepository notificationRepository;
    private final MemberService memberService;
    private final RoomRepository roomRepository;

    //알림 생성
    public void createExpirationNotification(String memberLoginId, Long roomId, LocalDate expirationDate) {
            Member member = memberService.findByLoginId(memberLoginId);
            Room room = roomRepository.findById(roomId).orElse(null);

            for(Integer month : NOTIFICATION_MONTHS) {
                LocalDate notiDate = expirationDate.minusMonths(month);
                String notiMessage = room.getNumber()+"호 계약 만료기간이 "+Integer.toString(month)+"개월 남았습니다";
                Notification notification = new Notification(notiDate,notiMessage,member,room);
                notificationRepository.save(notification);
                log.info("알림 저장 완료 noti = {}, message = {}", notification.getId(), notification.getMessage());
            }
    }

    public void deleteAllByRoomId(Long roomId) {
        notificationRepository.deleteAllByRoomId(roomId);
    }

}
