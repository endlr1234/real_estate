package com.example.realestate.controller;

import com.example.realestate.dto.AdminMemberDto;
import com.example.realestate.enums.MemberStatus;
import com.example.realestate.service.MemberService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminController.class)
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MemberService memberService;

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    @DisplayName("전체 회원 조회")
    void member() throws Exception {

        // given
        Page<AdminMemberDto> members = new PageImpl<>(List.of());

        given(memberService.findAll(any(Pageable.class)))
                .willReturn(members);

        // when & then
        mockMvc.perform(get("/admin/member")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/member"))
                .andExpect(model().attributeExists("members"));

        then(memberService).should()
                .findAll(argThat(pageable ->
                        pageable.getPageNumber() == 0 &&
                                pageable.getPageSize() == 10
                ));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    @DisplayName("회원 승인")
    void approveMember() throws Exception {

        // given
        Long memberId = 1L;

        // when & then
        mockMvc.perform(post("/admin/member/{memberId}/approve", memberId)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/member"));

        then(memberService).should()
                .confirmMember(1L, MemberStatus.APPROVED);
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    @DisplayName("회원 거절")
    void rejectMember() throws Exception {

        // given
        Long memberId = 1L;

        // when & then
        mockMvc.perform(post("/admin/member/{memberId}/reject", memberId)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/member"));

        then(memberService).should()
                .confirmMember(1L, MemberStatus.REJECTED);
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    @DisplayName("회원 삭제")
    void deleteMember() throws Exception {

        // given
        Long memberId = 1L;

        // when & then
        mockMvc.perform(post("/admin/member/{memberId}/delete", memberId)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/member"));

        then(memberService).should()
                .deleteMember(1L);
    }
}