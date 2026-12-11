package com.example.realestate.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Entity
@Getter
public class Member {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MEMBER_ID")
    private Long id;

    private String loginId; //로그인 아이디
    private String password; //비멀번호
    private String name; //가입자 이름
    private String email; //이메일
    private String phone; //핸드폰번호
}
