package com.example.realestate.dto;

import com.example.realestate.entity.Member;
import com.example.realestate.entity.MemberRole;
import com.example.realestate.entity.MemberStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AdminMemberDto {
    private Long id;
    private String loginId; //로그인 아이디
    private String password; //비멀번호
    private String name; //가입자 이름
    private String email; //이메일
    private String phone; //핸드폰번호
    private MemberRole memberRole; //회원 권한
    private MemberStatus memberStatus;//승인 여부

    public static AdminMemberDto from(Member member) {
        return new AdminMemberDto(
                member.getId(),
                member.getLoginId(),
                member.getPassword(),
                member.getName(),
                member.getEmail(),
                member.getPhone(),
                member.getMemberRole(),
                member.getMemberStatus()
        );
    }
}
