package com.example.realestate.dto;

import com.example.realestate.entity.MaxAmountRatio;
import com.example.realestate.entity.Room;
import com.example.realestate.entity.RoomStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class RoomDto {
    private Long id;

    @NotNull
    private String number; //호실번호

    private Long tenantId; //세입자 ID
    private String tenantName;//세입자 이름
    private String tenantPhone;//세입자 핸드폰
    private RoomStatus status; //매물 상태
    private int belongingFloor; //소속 층수
    private String text; //특이사항 메모
    private LocalDateTime memoUpdatedAt;// 메모 수정 시간
    private boolean advertised;//광고 여부
    private LocalDate contractDate; //호실 계약일
    private LocalDate expirationDate; //호실 계약 만료일
    private Long maximumSecuredAmount;//채권최고액
    private Long unsubstantiatedAmount;//실채무
    private MaxAmountRatio maxAmountRatio;//채권최고액 배율


    List<LessorDto> lessors;//소유주 목록

    public static RoomDto from(Room room) {
        return new RoomDto(
                        room.getId(),
                        room.getNumber(),
                        room.getTenant() != null ? room.getTenant().getId() : null,
                        room.getTenant() != null ? room.getTenant().getName() : null,
                        room.getTenant() != null ? room.getTenant().getPhone() : null,
                        room.getStatus(),
                        room.getBelongingFloor(),
                        room.getText(),
                        room.getUpdatedAt(),
                        room.isAdvertised(),
                        room.getContractDate(),
                        room.getExpirationDate(),
                        room.getMaximumSecuredAmount(),
                        room.getUnsubstantiatedAmount(),
                        room.getMaxAmountRatio(),
                        room.getLessors().stream().map(LessorDto::from).toList()
                );
    }
}
