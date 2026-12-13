package com.example.realestate.dto;

import com.example.realestate.entity.Member;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class MemberDto {
    private Long id;

    @NotBlank
    private String loginId; //로그인 아이디

    @NotBlank
    private String password; //비멀번호

    @NotBlank
    private String name; //가입자 이름

    private String email; //이메일

    @NotBlank
    private String phone; //핸드폰번호

    public static MemberDto from(Member member) {
       return new MemberDto(
               member.getId(),
               member.getLoginId(),
               member.getPassword(),
               member.getName(),
               member.getEmail(),
               member.getPhone()
       );
    }

    public MemberDto() {
    }
}
