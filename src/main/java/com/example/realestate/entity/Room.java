package com.example.realestate.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Room extends BaseEntity{

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ROOM_ID")
    private Long id;

    private String number; //호실번호
    private int belongingFloor; //소속 층수
    private boolean advertised = false;// 광고 여부

    @Column(columnDefinition = "TEXT")
    private String text; //호실 설명

    @Enumerated(EnumType.STRING)
    private RoomStatus status = RoomStatus.NONE;//호실 상태



    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BUILDING_ID")
    private Building building; //건물

    private String lessorName;//소유주 이름
    private String lessorPhone;//소유주 휴대폰번호

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TENANT_ID")
    private Person tenant; //세입자

    @Builder
    public Room(String number, String lessor,String lessorPhone, Person tenant, Building building) {
        this.number = number;
        this.lessorName = lessor;
        this.lessorPhone = lessorPhone;
        this.tenant = tenant;
        this.building = building;
    }

    public Room(String number,int belongingFloor, Building building) {
        this.number = number;
        this.belongingFloor = belongingFloor;
        this.building = building;
    }

    public void update(String lessor,String lessorPhone, Person tenant, RoomStatus status, String text,boolean advertised) {
        this.lessorName = lessor;
        this.lessorPhone = lessorPhone;
        this.tenant = tenant;
        this.status = status;
        this.text = text;
        this.advertised = advertised;
    }
}
