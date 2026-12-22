package com.example.realestate.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notification extends BaseEntity{

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private boolean advertised = false;
    private LocalDate advertisedDate;
    private String message;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MEMBER_ID")
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ROOM_ID")
    private Room room;

    public Notification(LocalDate advertisedDate, String message, Member member, Room room) {
        this.advertisedDate = advertisedDate;
        this.message = message;
        this.member = member;
        this.room = room;
    }

    public void updateAdvertised(boolean advertised) {
        this.advertised = advertised;
    }
}
