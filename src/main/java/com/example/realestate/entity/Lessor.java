package com.example.realestate.entity;

import com.example.realestate.enums.Gender;
import com.example.realestate.enums.Mobile;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Lessor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String lessorName;

    @Column(unique = true)
    private String lessorPhone;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Enumerated(EnumType.STRING)
    private Mobile mobile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ROOM_ID")
    private Room room;

    @Builder
    public Lessor(String lessorName, String lessorPhone, Gender gender, Mobile mobile, Room room) {
        this.lessorName = lessorName;
        this.lessorPhone = lessorPhone;
        this.gender = gender;
        this.mobile = mobile;
        this.room = room;
    }

    public void update(String lessorName, String lessorPhone, Gender gender, Mobile mobile) {
        this.lessorName = lessorName;
        this.lessorPhone = lessorPhone;
        this.gender = gender;
        this.mobile = mobile;
    }
}
