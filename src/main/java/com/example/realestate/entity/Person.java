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
public class Person extends BaseEntity{

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PERSON_ID")
    private Long id;

    private String name;
    private String phone;
    private String idNumber;
    private String memo;

    //수정 메서드
    public void update(String name, String phone, String idNumber, String memo) {
        this.name = name;
        this.phone = phone;
        this.idNumber = idNumber;
        this.memo = memo;
    }

    @Builder
    public Person(String name, String phone, String idNumber, String memo) {
        this.name = name;
        this.phone = phone;
        this.idNumber = idNumber;
        this.memo = memo;
    }
}
