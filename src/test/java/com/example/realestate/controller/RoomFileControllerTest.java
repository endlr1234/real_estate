package com.example.realestate.controller;

import com.example.realestate.entity.file.RoomFile;
import com.example.realestate.service.file.RoomFileService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RoomFileController.class)
class RoomFileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RoomFileService roomFileService;

    // 파일 목록 조회
    @Test
    @WithMockUser(username = "spring")
    @DisplayName("파일 목록 조회")
    void fileList() throws Exception {
        // given
        Long roomId = 1L;

        given(roomFileService.getRoomFiles(roomId, "spring"))
                .willReturn(List.of());

        // when & then
        mockMvc.perform(get("/roomfile/{roomId}/files", roomId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        then(roomFileService).should()
                .getRoomFiles(roomId, "spring");
    }

    // 파일 업로드
    @Test
    @WithMockUser(username = "spring")
    @DisplayName("파일 업로드")
    void uploadFiles() throws Exception {
        // given
        Long roomId = 1L;

        MockMultipartFile file = new MockMultipartFile(
                "files",
                "test.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "test file".getBytes()
        );

        // when & then
        mockMvc.perform(multipart("/roomfile/{roomId}/files", roomId)
                        .file(file)
                        .with(csrf()))
                .andExpect(status().isOk());

        then(roomFileService).should()
                .uploadFile(eq(roomId), anyList(), eq("spring"));
    }

    // 파일 다운로드
    @Test
    @WithMockUser(username = "spring")
    @DisplayName("파일 다운로드")
    void downloadFile() throws Exception {
        // given
        Long fileId = 1L;

        RoomFile roomFile = mock(RoomFile.class);

        // 테스트용 임시 파일 생성
        Path tempFile = Files.createTempFile("test-", ".jpg");
        Files.write(tempFile, "test file".getBytes(StandardCharsets.UTF_8));

        given(roomFileService.findById(fileId, "spring"))
                .willReturn(roomFile);

        given(roomFile.getFilePath())
                .willReturn(tempFile.toString());

        given(roomFile.getOriginalFileName())
                .willReturn("테스트.jpg");

        try {
            // when & then
            mockMvc.perform(get("/roomfile/{fileId}/download", fileId))
                    .andExpect(status().isOk())
                    .andExpect(header().string(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"%ED%85%8C%EC%8A%A4%ED%8A%B8.jpg\""
                    ))
                    .andExpect(content().bytes("test file".getBytes(StandardCharsets.UTF_8)));

            then(roomFileService).should()
                    .findById(fileId, "spring");

        } finally {
            // 테스트 종료 후 임시 파일 삭제
            Files.deleteIfExists(tempFile);
        }
    }

    // 파일 삭제
    @Test
    @WithMockUser(username = "spring")
    @DisplayName("파일 삭제")
    void deleteFile() throws Exception {
        // given
        Long roomId = 1L;

        String requestBody = """
                {
                    "fileIds": [1, 2, 3]
                }
                """;

        // when & then
        mockMvc.perform(delete("/roomfile/{roomId}/files", roomId)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk());

        then(roomFileService).should().deleteById(1L, "spring");
        then(roomFileService).should().deleteById(2L, "spring");
        then(roomFileService).should().deleteById(3L, "spring");
    }
}