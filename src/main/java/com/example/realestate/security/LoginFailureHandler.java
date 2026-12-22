package com.example.realestate.security;

import com.example.realestate.entity.Member;
import com.example.realestate.entity.MemberStatus;
import com.example.realestate.repository.MemberRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class LoginFailureHandler implements AuthenticationFailureHandler {

    private final MemberRepository memberRepository;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {
        String errorMessage = "아이디 또는 비밀번호를 확인해주세요.";

        if (exception instanceof DisabledException) {

            String loginId = request.getParameter("loginId");

            Member member = memberRepository.findByLoginId(loginId)
                    .orElse(null);

            if (member != null) {
                if (member.getMemberStatus() == MemberStatus.PENDING) {
                    errorMessage = "가입 승인 대기 중입니다.";
                } else if (member.getMemberStatus() == MemberStatus.REJECTED) {
                    errorMessage = "가입이 거절된 계정입니다.";
                }
            }
        }

        request.getSession().setAttribute("loginError", errorMessage);

        response.sendRedirect("/member/login?error");
    }
}
