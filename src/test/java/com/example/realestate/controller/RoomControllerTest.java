package com.example.realestate.controller;

import com.example.realestate.dto.RoomDto;
import com.example.realestate.entity.Room;
import com.example.realestate.service.RoomService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RoomController.class)
class RoomControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RoomService roomService;

    // 호실 상세정보 조회
    @Test
    @WithMockUser(username = "spring")
    @DisplayName("호실 상세정보 조회")
    void getRoomDetail() throws Exception {
        // given
        Long roomId = 1L;

        Room room = mock(Room.class);

        given(roomService.findById(roomId, "spring"))
                .willReturn(room);

        // when & then
        mockMvc.perform(get("/room/{roomId}/detail", roomId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        then(roomService).should()
                .findById(roomId, "spring");
    }

    // 호실 상세정보 수정
    @Test
    @WithMockUser(username = "spring")
    @DisplayName("호실 상세정보 수정")
    void updateRoom() throws Exception {
        // given
        Long roomId = 1L;

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);

        given(roomService.updateRoom(eq(roomId), eq("spring"), any(RoomDto.class)))
                .willReturn(result);

        // when & then
        mockMvc.perform(post("/room/{roomId}/edit", roomId)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true));

        then(roomService).should()
                .updateRoom(eq(roomId), eq("spring"), any(RoomDto.class));
    }
}