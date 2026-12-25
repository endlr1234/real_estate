package com.example.realestate.dto;

import com.example.realestate.entity.Member;
import jakarta.persistence.Column;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MemberDto {
    private Long id;

    @NotBlank
    @Column(unique = true)
    private String loginId; //로그인 아이디

    @NotBlank
    private String password; //비멀번호

    @NotBlank
    private String passwordConfirm;//비밀번호 확인

    @NotBlank
    private String name; //가입자 이름

    @Email
    @Column(unique = true)
    private String email; //이메일

    @NotBlank
    @Column(unique = true)
    @Pattern(
            regexp = "^$|^01[016789]-?\\d{3,4}-?\\d{4}$",
            message = "올바른 전화번호 형식으로 입력해주세요."
    )
    private String phone; //핸드폰번호

    public static MemberDto from(Member member) {
        MemberDto dto = new MemberDto();

        dto.setId(member.getId());
        dto.setLoginId(member.getLoginId());
        dto.setPassword(member.getPassword());
        dto.setName(member.getName());
        dto.setEmail(member.getEmail());
        dto.setPhone(member.getPhone());

        return dto;
    }

    public static MemberDto editFrom(Member member) {
        MemberDto dto = new MemberDto();

        dto.setLoginId(member.getLoginId());
        dto.setName(member.getName());
        dto.setEmail(member.getEmail());
        dto.setPhone(member.getPhone());

        return dto;
    }

    @AssertTrue(message = "비밀번호가 일치하지 않습니다.")
    public boolean isPasswordMatched() {
        if (password == null || passwordConfirm == null) {
            return true;
        }

        return password.equals(passwordConfirm);
    }
}
