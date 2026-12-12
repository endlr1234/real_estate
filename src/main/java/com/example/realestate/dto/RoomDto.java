package com.example.realestate.dto;

import com.example.realestate.entity.Person;
import com.example.realestate.entity.Room;
import com.example.realestate.entity.RoomStatus;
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

    private Person lessor; //집주인 이름
    private Person tenant; //세입자 이름
    private RoomStatus status; //매물 상태
    private int belongingFloor; //소속 층수
    private String text;

    public static RoomDto from(Room room) {
        return new RoomDto(
                room.getId(),
                room.getNumber(),
                room.getLessor(),
                room.getTenant(),
                room.getStatus(),
                room.getBelongingFloor(),
                room.getText()
        );
    }
}
