package com.example.realestate.service;

import com.example.realestate.dto.NotificationDto;
import com.example.realestate.entity.Member;
import com.example.realestate.entity.Notification;
import com.example.realestate.entity.Room;
import com.example.realestate.exception.ResourceNotFoundException;
import com.example.realestate.repository.NotificationRepository;
import com.example.realestate.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private static final List<Integer> NOTIFICATION_MONTHS = List.of(6, 3);

    private final NotificationRepository notificationRepository;
    private final MemberService memberService;
    private final RoomRepository roomRepository;

    //계약 만료이 기준 알림 생성
    public void createExpirationNotification(String memberLoginId, Long roomId, LocalDate expirationDate) {
            Member member = findMember(memberLoginId);
            Room room = roomRepository.findById(roomId)
                    .orElseThrow(() -> new ResourceNotFoundException("호실을 찾을 수 없습니다."));

            for(Integer month : NOTIFICATION_MONTHS) {
                LocalDate notiDate = expirationDate.minusMonths(month);
                String notiMessage = room.getNumber()+"호 계약 만료기간이 "+Integer.toString(month)+"개월 남았습니다.\n만료일 : "+expirationDate.toString();
                Notification notification = new Notification(notiDate,notiMessage,member,room);
                notificationRepository.save(notification);
                log.info("알림 저장 완료 noti = {}, message = {}", notification.getId(), notification.getMessage());
            }
    }

    //회원이 오늘이전에 가지고 있는 알림 반환(알림되지 않은 항목)
    @Transactional
    public List<NotificationDto> findTodayNotifications(String memberLoginId) {
        List<Notification> notifications = notificationRepository.findAllByMemberAndAdvertisedFalseAndAdvertisedDateLessThanEqual(
                findMember(memberLoginId),
                LocalDate.now());

        return notifications.stream()
                .filter(notification -> !notification.isAdvertised())
                .map(notification -> {
                    NotificationDto dto = NotificationDto.from(notification);

                    notification.updateAdvertised(true);

                    return dto;
                })
                .toList();
    }

    //알림 완료된 알림 목록 조회
    public List<NotificationDto> findAdvertised(String loginId){
        List<Notification> notifications = notificationRepository.findAllByMemberAndAdvertisedTrue(findMember(loginId));

        return notifications.stream()
                .map(NotificationDto::from)
                .toList();
    }

    //호실 연관 전체 알림 삭제
    public void deleteAllByRoomId(Long roomId){
        notificationRepository.deleteAllByRoomId(roomId);
    }

    //알림 삭제
    public void deleteById(Long id, String loginId){
        notificationRepository.deleteByIdAndMember(id,findMember(loginId));
    }

    //회원 찾기
    private Member findMember(String memberLoginId) {
        return memberService.findByLoginId(memberLoginId);
    }
}
