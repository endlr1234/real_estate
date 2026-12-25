package com.example.realestate.controller;

import com.example.realestate.config.SecurityConfig;
import com.example.realestate.dto.MemberDto;
import com.example.realestate.security.CustomAccessDeniedHandler;
import com.example.realestate.security.CustomLogoutHandler;
import com.example.realestate.security.LoginFailureHandler;
import com.example.realestate.security.LoginSuccessHandler;
import com.example.realestate.service.MemberService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultHandler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.then;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MemberController.class)
@Import(SecurityConfig.class)
class MemberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MemberService memberService;

    @MockitoBean
    private LoginSuccessHandler loginSuccessHandler;

    @MockitoBean
    private LoginFailureHandler loginFailureHandler;

    @MockitoBean
    private CustomAccessDeniedHandler customAccessDeniedHandler;

    @MockitoBean
    private CustomLogoutHandler customLogoutHandler;

    @Test
    @DisplayName("회원가입 성공")
    void signUp() throws Exception {

        // given

        // when & then
        mockMvc.perform(post("/member/signup")
                        .with(csrf())
                        .param("loginId", "spring")
                        .param("password", "1234")
                        .param("passwordConfirm", "1234")
                        .param("name", "홍길동")
                        .param("email", "spring@test.com")
                        .param("phone", "010-1234-5678"))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/member/login"));

        then(memberService).should()
                .createMember(any(MemberDto.class));
    }

    @Test
    @DisplayName("회원가입 실패 - 필수값 누락")
    void signUpFail() throws Exception {

        // when & then
        mockMvc.perform(post("/member/signup")
                        .with(csrf())
                        .param("loginId", "")
                        .param("password", "1234")
                        .param("passwordConfirm", "1234")
                        .param("name", "홍길동")
                        .param("email", "spring@test.com")
                        .param("phone", "010-1234-5678"))
                .andExpect(status().isOk())
                .andExpect(view().name("member/signUp"))
                .andExpect(model().attributeHasFieldErrors(
                        "memberDto", "loginId"
                ));

        then(memberService).shouldHaveNoInteractions();
    }

    @Test
    @WithMockUser(username = "spring")
    @DisplayName("회원 정보 수정")
    void edit() throws Exception {

        // when & then
        mockMvc.perform(post("/member/edit")
                        .with(csrf())
                        .param("loginId", "spring")
                        .param("password", "1234")
                        .param("passwordConfirm", "1234")
                        .param("name", "홍길동")
                        .param("email", "spring@test.com")
                        .param("phone", "010-1234-5678"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/member/login"));

        then(memberService).should()
                .updateMember(any(MemberDto.class), eq("spring"));
    }

    @Test
    @WithMockUser(username = "spring")
    @DisplayName("회원 수정 실패 - 필수값 누락")
    void editFail() throws Exception {

        // when & then
        mockMvc.perform(post("/member/edit")
                        .with(csrf())
                        .param("loginId", "spring")
                        .param("password", "1234")
                        .param("passwordConfirm", "1234")
                        .param("name", "")
                        .param("email", "spring@test.com")
                        .param("phone", "010-1234-5678"))
                .andExpect(status().isOk())
                .andExpect(view().name("member/edit"))
                .andExpect(model().attributeHasFieldErrors(
                        "memberDto", "name"
                ));

        then(memberService).shouldHaveNoInteractions();
    }

}