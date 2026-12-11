package com.example.realestate.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Room {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ROOM_ID")
    private Long id;

    private String number; //호실번호
    private String lessor; //집주인 이름
    private String tenant; //세입자 이름
    private int belongingFloor; //소속 층수

    @Column(columnDefinition = "TEXT")
    private String text; //호실 설명

    @Enumerated(EnumType.STRING)
    private RoomStatus status = RoomStatus.NONE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BUILDING_ID")
    private Building building; //건물

    @Builder
    public Room(String number, String lessor, String tenant, Building building) {
        this.number = number;
        this.lessor = lessor;
        this.tenant = tenant;
        this.building = building;
    }

    public Room(String number,int belongingFloor, Building building) {
        this.number = number;
        this.belongingFloor = belongingFloor;
        this.building = building;
    }

    public void update(String lessor, String tenant, RoomStatus status, String text){
        this.lessor = lessor;
        this.tenant = tenant;
        this.status = status;
        this.text = text;
    }
}
