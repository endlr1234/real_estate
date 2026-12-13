package com.example.realestate.dto;

import com.example.realestate.entity.Room;
import com.example.realestate.entity.RoomStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class RoomDto {
    private Long id;

    @NotNull
    private String number; //호실번호

    private Long lessorId;
    private String lessorName;//집주인 이름
    private String lessorPhone;//집주인 핸드폰

    private Long tenantId;
    private String tenantName;//세입자 이름
    private String tenantPhone;//세입자 핸드폰

    private RoomStatus status; //매물 상태
    private int belongingFloor; //소속 층수
    private String text;

    public static RoomDto from(Room room) {
        return new RoomDto(
                room.getId(),
                room.getNumber(),
                room.getLessor() != null ? room.getLessor().getId() : null,
                room.getLessor() != null ? room.getLessor().getName() : null,
                room.getLessor() != null ? room.getLessor().getPhone() : null,
                room.getTenant() != null ? room.getTenant().getId() : null,
                room.getTenant() != null ? room.getTenant().getName() : null,
                room.getTenant() != null ? room.getTenant().getPhone() : null,
                room.getStatus(),
                room.getBelongingFloor(),
                room.getText()

        );
    }
}
