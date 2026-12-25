package com.example.realestate.controller;

import com.example.realestate.dto.NotificationDto;
import com.example.realestate.service.NotificationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationService notificationService;

    // 오늘 알림 조회
    @Test
    @WithMockUser(username = "spring")
    @DisplayName("오늘 알림 조회")
    void getTodayNotifications() throws Exception {
        // given
        List<NotificationDto> notificationDtos = List.of();

        given(notificationService.findTodayNotifications("spring"))
                .willReturn(notificationDtos);

        // when & then
        mockMvc.perform(get("/noti/today"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());

        then(notificationService).should()
                .findTodayNotifications("spring");
    }

    // 완료된 알림 목록 조회
    @Test
    @WithMockUser(username = "spring")
    @DisplayName("완료된 알림 목록 조회")
    void getCompletedNotifications() throws Exception {
        // given
        List<NotificationDto> notificationDtos = List.of();

        given(notificationService.findAdvertised("spring"))
                .willReturn(notificationDtos);

        // when & then
        mockMvc.perform(get("/noti/completed"))
                .andExpect(status().isOk())
                .andExpect(view().name("notification/completed"))
                .andExpect(model().attribute("notifications", notificationDtos));

        then(notificationService).should()
                .findAdvertised("spring");
    }

    // 알림 삭제
    @Test
    @WithMockUser(username = "spring")
    @DisplayName("알림 삭제")
    void deleteNotification() throws Exception {
        // given
        Long notificationId = 1L;

        // when & then
        mockMvc.perform(post("/noti/{notificationId}/delete", notificationId)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/noti/completed"));

        then(notificationService).should()
                .deleteById(notificationId, "spring");
    }
}