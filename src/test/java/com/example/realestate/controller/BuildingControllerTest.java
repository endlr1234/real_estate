package com.example.realestate.controller;

import com.example.realestate.dto.BuildingDto;
import com.example.realestate.dto.RoomDto;
import com.example.realestate.entity.Building;
import com.example.realestate.entity.Member;
import com.example.realestate.service.BuildingService;
import com.example.realestate.service.MemberService;
import com.example.realestate.service.RoomService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(BuildingController.class)
class BuildingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BuildingService buildingService;

    @MockitoBean
    private MemberService memberService;

    @MockitoBean
    private RoomService roomService;

    @Test
    @WithMockUser(username = "spring")
    @DisplayName("건물 등록 성공")
    void createBuilding() throws Exception {

        // given
        given(buildingService.createBuilding(any(BuildingDto.class), eq("spring")))
                .willReturn(1L);

        // when & then
        mockMvc.perform(post("/building/create")
                        .with(csrf())
                        .param("name", "테스트 건물")
                        .param("unit", "101동")
                        .param("address", "해운대구")
                        .param("startFloor", "1")
                        .param("endFloor", "5")
                        .param("room", "4"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/building/1/rooms"));

        verify(buildingService).createBuilding(
                any(BuildingDto.class),
                eq("spring")
        );
    }

    @Test
    @WithMockUser(username = "spring")
    @DisplayName("시작층이 끝층보다 높으면 건물 등록 실패")
    void createBuildingInvalidFloor() throws Exception {

        // given

        // when & then
        mockMvc.perform(post("/building/create")
                        .with(csrf())
                        .param("name", "테스트 건물")
                        .param("unit", "101동")
                        .param("address", "해운대구")
                        .param("startFloor", "5")
                        .param("endFloor", "3")
                        .param("room", "4"))
                .andExpect(status().isOk())
                .andExpect(view().name("building/createBuilding"))
                .andExpect(model().attributeHasFieldErrorCode(
                        "buildingDto",
                        "endFloor",
                        "invalid"
                ));

        then(buildingService).shouldHaveNoInteractions();
    }

    @Test
    @WithMockUser(username = "spring")
    @DisplayName("건물 호실 전체 조회")
    void buildingRooms() throws Exception {
        // given

        // given
        Long buildingId = 1L;

        Building building = Building.builder()
                .name("테스트 건물")
                .build();

        List<RoomDto> roomDtos = List.of();
        List<Building> buildings = List.of(building);

        given(buildingService.findBuilding(1L, "spring"))
                .willReturn(building);

        given(roomService.findAllRooms(building))
                .willReturn(roomDtos);

        given(buildingService.findAllBuildingsByMember("spring"))
                .willReturn(buildings);

        // when & then
        mockMvc.perform(get("/building/{buildingId}/rooms", buildingId))
                .andExpect(status().isOk())
                .andExpect(view().name("building/rooms"))
                .andExpect(model().attributeExists(
                        "buildingRoom",
                        "building",
                        "buildings"
                ))
                .andExpect(request().sessionAttribute("buildingId", buildingId));

        // 서비스 호출 검증
        then(buildingService).should()
                .findBuilding(1L, "spring");

        then(roomService).should()
                .findAllRooms(building);

        then(buildingService).should()
                .findAllBuildingsByMember("spring");
    }

    @Test
    @WithMockUser(username = "spring")
    @DisplayName("건물 정보 수정")
    void editBuilding() throws Exception {

        // given
        Long buildingId = 1L;

        // when & then
        mockMvc.perform(post("/building/{buildingId}/edit", buildingId)
                        .with(csrf())
                        .param("name", "수정된 건물")
                        .param("unit", "101동")
                        .param("address", "해운대구")
                        .param("startFloor", "1")
                        .param("endFloor", "5")
                        .param("room", "4"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/building/1/rooms"));

        then(buildingService).should()
                .updateBuilding(eq(1L), any(BuildingDto.class), eq("spring"));
    }

    @Test
    @WithMockUser(username = "spring")
    @DisplayName("건물 정보 수정 실패 - 필수값 누락")
    void editBuildingValidationFail() throws Exception {

        // when & then
        mockMvc.perform(post("/building/{buildingId}/edit", 1L)
                        .with(csrf())
                        .param("name", "")
                        .param("dong", "101동")
                        .param("address", "서울시 강남구")
                        .param("startFloor", "1")
                        .param("endFloor", "5")
                        .param("room", "4"))
                .andExpect(status().isOk())
                .andExpect(view().name("building/editBuilding"))
                .andExpect(model().attributeHasFieldErrors(
                        "buildingDto", "name"
                ));

        then(buildingService).shouldHaveNoInteractions();
    }

    @Test
    @WithMockUser(username = "spring")
    @DisplayName("건물 삭제 후 다른 건물이 남아 있으면 첫 번째 건물로 이동")
    void deleteBuildingWithRemainingBuilding() throws Exception {

        // given
        Long buildingId = 1L;

        Member member = Member.builder()
                .loginId("spring")
                .build();

        Building firstBuilding = Building.builder()
                .name("남은 건물")
                .build();

        given(memberService.findByLoginId("spring"))
                .willReturn(member);

        given(buildingService.existsByMember(member))
                .willReturn(true);

        given(buildingService.findFirstByMember(member))
                .willReturn(firstBuilding);

        // when & then
        mockMvc.perform(post("/building/{buildingId}/delete", buildingId)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/building/null/rooms"));

        then(buildingService).should()
                .deleteBuilding(1L, "spring");

        then(memberService).should()
                .findByLoginId("spring");

        then(buildingService).should()
                .existsByMember(member);

        then(buildingService).should()
                .findFirstByMember(member);
    }

    @Test
    @WithMockUser(username = "spring")
    @DisplayName("건물 삭제 후 남은 건물이 없으면 건물 없음 페이지로 이동")
    void deleteBuildingWithoutRemainingBuilding() throws Exception {

        // given
        Long buildingId = 1L;

        Member member = Member.builder()
                .loginId("spring")
                .build();

        given(memberService.findByLoginId("spring"))
                .willReturn(member);

        given(buildingService.existsByMember(member))
                .willReturn(false);

        // when & then
        mockMvc.perform(post("/building/{buildingId}/delete", buildingId)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/building/no-building"));

        then(buildingService).should()
                .deleteBuilding(1L, "spring");

        then(memberService).should()
                .findByLoginId("spring");

        then(buildingService).should()
                .existsByMember(member);

        then(buildingService).should(never())
                .findFirstByMember(any(Member.class));
    }
}