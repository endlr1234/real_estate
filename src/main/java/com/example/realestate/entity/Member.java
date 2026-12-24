package com.example.realestate.entity;

import com.example.realestate.enums.MemberRole;
import com.example.realestate.enums.MemberStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member extends BaseEntity{

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MEMBER_ID")
    private Long id;

    @Column(unique = true)
    private String loginId; //로그인 아이디

    private String password; //비멀번호
    private String name; //가입자 이름

    @Column(unique = true)
    private String email; //이메일

    @Column(unique = true)
    private String phone; //핸드폰번호

    @Enumerated(EnumType.STRING)
    private MemberRole memberRole = MemberRole.USER;

    @Enumerated(EnumType.STRING)
    private MemberStatus memberStatus = MemberStatus.PENDING;

    @OneToMany(mappedBy = "member", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<Building> buildings = new ArrayList<>();

    @OneToMany(mappedBy = "member", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<Person> persons = new ArrayList<>();

    @Builder
    public Member(String loginId, String password, String name, String email, String phone, MemberRole memberRole, MemberStatus memberStatus) {
        this.loginId = loginId;
        this.password = password;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.memberRole = memberRole;
        this.memberStatus = memberStatus;
    }

    //회원 수정
    public void updateMember(String password, String name, String email, String phone){
        if(password != null && !password.isEmpty()){
            this.password = password;
        }
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    //비밀번호 인코딩
    public void encodePassword(String password) {
        this.password = password;
    }

    //회원 승인 거절 메서드
    public void confirmMember(MemberStatus memberStatus) {
        this.memberStatus = memberStatus;
    }

}
