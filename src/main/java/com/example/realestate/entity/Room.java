package com.example.realestate.entity;

import com.example.realestate.entity.file.RoomFile;
import com.example.realestate.enums.MaxAmountRatio;
import com.example.realestate.enums.RoomStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
    private LocalDate contractDate; //호실 계약일
    private LocalDate expirationDate; //호실 계약 만료일

    @Column(columnDefinition = "TEXT")
    private String text; //호실 설명

    @Enumerated(EnumType.STRING)
    private RoomStatus status = RoomStatus.NONE;//호실 상태

    private Long maximumSecuredAmount;//채권최고액
    private Long unsubstantiatedAmount;//실채무

    @Enumerated(EnumType.STRING)
    private MaxAmountRatio maxAmountRatio = MaxAmountRatio.RATIO_120;// 채무율

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BUILDING_ID")
    private Building building; //건물

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TENANT_ID")
    private Person tenant; //세입자

    @OneToMany(mappedBy = "room",cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<Lessor> lessors = new ArrayList<>();// 소유주

    @OneToMany(mappedBy = "room", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<Notification> notifications = new ArrayList<>();//알림

    @OneToMany(mappedBy = "room", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<RoomFile> roomFiles = new ArrayList<>();

    @Builder
    public Room(String number, Person tenant, Building building) {
        this.number = number;
        this.tenant = tenant;
        this.building = building;
    }

    //건물 생성 호실 추가
    public Room(String number,int belongingFloor, Building building) {
        this.number = number;
        this.belongingFloor = belongingFloor;
        this.building = building;
    }

    public void update(Person tenant,
                       RoomStatus status,
                       String text,
                       boolean advertised,
                       LocalDate contractDate,
                       LocalDate expirationDate,
                       Long maximumSecuredAmount,
                       Long unsubstantiatedAmount,
                       MaxAmountRatio maxAmountRatio) {
        if (tenant != null) {
            this.tenant = tenant;
        }

        this.status = status;
        this.text = text;
        this.advertised = advertised;

        if (contractDate != null) {
            this.contractDate = contractDate;
        }

        if (expirationDate != null) {
            this.expirationDate = expirationDate;
        }

        if (maximumSecuredAmount != null) {
            this.maximumSecuredAmount = maximumSecuredAmount;
        }

        if (unsubstantiatedAmount != null) {
            this.unsubstantiatedAmount = unsubstantiatedAmount;
        }

        if (maxAmountRatio != null) {
            this.maxAmountRatio = maxAmountRatio;
        }
    }

}
