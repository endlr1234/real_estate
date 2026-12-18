package com.example.realestate.controller;
import com.example.realestate.dto.BuildingDto;
import com.example.realestate.dto.BuildingRoomDto;
import com.example.realestate.dto.RoomDto;
import com.example.realestate.entity.Building;
import com.example.realestate.entity.Member;
import com.example.realestate.entity.Room;
import com.example.realestate.service.BuildingService;
import com.example.realestate.service.MemberService;
import com.example.realestate.service.RoomService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Comparator;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/building")
public class BuildingController {

    private final BuildingService buildingService;
    private final MemberService memberService;
    private final RoomService roomService;

    //건물 등록 폼 호출
    @GetMapping("/create")
    public String buildingForm(Model model) {
        model.addAttribute("buildingDto", new BuildingDto());
        return "building/createBuilding";
    }

    //건물 등록
    @PostMapping("/create")
    public String createBuilding(@Valid @ModelAttribute("buildingDto") BuildingDto buildingDto,
                                 BindingResult bindingResult,
                                 @AuthenticationPrincipal UserDetails userDetails){

        if (bindingResult.hasErrors()) {
            return "building/createBuilding";
        }

        if(buildingDto.getStartFloor() > buildingDto.getEndFloor()){
            bindingResult.rejectValue(
                    "endFloor",
                    "invalid",
                    "끝층은 시작층보다 높아야 합니다."
            );

            return "building/createBuilding";
        }

        Member member = memberService.findByLoginId(userDetails.getUsername());

        Long buildingId = buildingService.createBuilding(buildingDto, member);

        return "redirect:/building/"+buildingId+"/rooms";
    }

    //전체 호실 호출
    @GetMapping("/{buildingId}/rooms")
    public String buildingRooms(@PathVariable("buildingId") Long buildingId,
                                Model model,
                                @AuthenticationPrincipal UserDetails userDetails,
                                HttpSession httpSession) {
        Member member = memberService.findByLoginId(userDetails.getUsername());

        Building building = buildingService.findBuildingByBuildingIdAndMemberId(buildingId, member.getId());
        List<Room> rooms = roomService.findAllRooms(building);

        BuildingDto buildingDto = BuildingDto.from(building);
        List<RoomDto> roomDtos = rooms.stream()
                .map(RoomDto::from)
                .sorted(
                        Comparator.comparingInt(RoomDto::getBelongingFloor)
                                .reversed()
                                .thenComparingInt(
                                        room -> Integer.parseInt(room.getNumber())
                                )
                )
                .toList();

        //빌딩목록부분
        List<Building> findAllBuilding = buildingService.findAllBuildingsByMember(member);

        model.addAttribute("buildingRoom", new BuildingRoomDto(buildingDto, roomDtos));
        model.addAttribute("building", building);
        model.addAttribute("buildings", findAllBuilding);
        httpSession.setAttribute("buildingId", buildingId);

        return "building/rooms";
    }

    //빌딩 정보 수정 폼 호출
    @GetMapping("/{buildingId}/edit")
    public String editBuilding(@PathVariable("buildingId") Long buildingId, Model model) {
        BuildingDto buildingDto = BuildingDto.from(buildingService.findBuilding(buildingId));
        model.addAttribute("buildingDto", buildingDto);

        return "building/editBuilding";
    }

    //빌딩 정보 수정(이름, 동, 주소)
    @PostMapping("/{buildingId}/edit")
    public String editBuilding(@PathVariable("buildingId") Long id, @Valid @ModelAttribute BuildingDto buildingDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "building/editBuilding";
        }

        buildingService.updateBuilding(id,buildingDto);

        return "redirect:/building/"+ id +"/rooms";
    }

    //삭제 요청 폼
    @GetMapping("/{buildingId}/delete")
    public String deleteBuildingForm(@PathVariable("buildingId") Long buildingId, Model model) {
        BuildingDto buildingDto = BuildingDto.from(buildingService.findBuilding(buildingId));
        model.addAttribute("building", buildingDto);
        return "building/deleteBuilding";
    }

    //삭제
    @PostMapping("/{buildingId}/delete")
    public String deleteBuilding(@PathVariable("buildingId") Long buildingId,
                                 @AuthenticationPrincipal UserDetails userDetails) {

        buildingService.deleteBuilding(buildingId);

        Member member = memberService.findByLoginId(userDetails.getUsername());

        if(buildingService.existsByMember(member)){
            Building firstBuilding = buildingService.findFirstByMember(member);
            return "redirect:/building/"+ firstBuilding.getId() +"/rooms";
        }

        return "redirect:/building/no-building";
    }

    //등록 건물이 없을경우 호출
    @GetMapping("/no-building")
    public String noBuilding() {
        return "building/noBuilding";
    }

}
