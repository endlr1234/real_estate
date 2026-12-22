package com.example.realestate.security;

import com.example.realestate.entity.Building;
import com.example.realestate.entity.Member;
import com.example.realestate.entity.MemberRole;
import com.example.realestate.service.BuildingService;
import com.example.realestate.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final MemberService memberService;
    private final BuildingService buildingService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {

        log.info("로그인 성공: loginId = {}", authentication.getName());
        // 로그인한 회원의 아이디 가져오기
        String loginId = authentication.getName();

        // 회원 정보 조회
        Member member = memberService.findByLoginId(loginId);

        log.info("로그인 ID: {}", loginId);
        log.info("조회된 회원 ID: {}", member.getId());
        log.info("조회된 회원 권한: {}", member.getMemberRole());

        // 이후 해당 회원의 건물 존재 여부에 따라 이동

        if (member.getMemberRole() == MemberRole.ADMIN) {
            response.sendRedirect("/admin");
        } else if (buildingService.existsByMember(member)) {
            Building firstBuilding = buildingService.findFirstByMember(member);
            response.sendRedirect("/building/"+firstBuilding.getId() + "/rooms");
        } else {
            response.sendRedirect("/building/no-building");
        }
    }
}
