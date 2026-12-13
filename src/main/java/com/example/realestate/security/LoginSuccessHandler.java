package com.example.realestate.security;

import com.example.realestate.entity.Building;
import com.example.realestate.entity.Member;
import com.example.realestate.service.BuildingService;
import com.example.realestate.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final MemberService memberService;
    private final BuildingService buildingService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {

        // 로그인한 회원의 아이디 가져오기
        String loginId = authentication.getName();

        // 회원 정보 조회
        Member member = memberService.findByLoginId(loginId);

        // 이후 해당 회원의 건물 존재 여부에 따라 이동

        if (buildingService.existsByMember(member)) {
            Building firstBuilding = buildingService.findFirstByMember(member);
            response.sendRedirect("/building/"+firstBuilding.getId() + "/rooms");
        } else {
            response.sendRedirect("/building/no-building");
        }
    }
}
