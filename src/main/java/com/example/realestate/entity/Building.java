package com.example.realestate.entity;

import com.example.realestate.dto.BuildingDto;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Building extends BaseEntity{

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "BUILDING_ID")
    private Long id;

    private String name; // 건물명
    private String unit; // 동
    private int startFloor;//시작층수
    private int endFloor; //끝층수
    private int room; //호실
    private String address; //주소

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MEMBER_ID")
    private Member member; //회원

    @OneToMany(mappedBy = "building", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<Room> rooms = new ArrayList<>();

    @Builder
    public Building(String name, String unit, int startFloor, int endFloor, int room, String address, Member member) {
        this.name = name;
        this.unit = unit;
        this.startFloor = startFloor;
        this.endFloor = endFloor;
        this.room = room;
        this.address = address;
        this.member = member;
    }

    public void updateBuilding(String name, String unit,String address) {
        this.name = name;
        this.unit = unit;
        this.address = address;
    }

}
