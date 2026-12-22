package com.example.realestate.controller;

import com.example.realestate.dto.RoomDto;
import com.example.realestate.entity.Room;
import com.example.realestate.service.NotificationService;
import com.example.realestate.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/room")
public class RoomController {

    private final RoomService roomService;

    //사이드패널에 들어갈 상세정보
    @GetMapping("/{roomId}/detail")
    public RoomDto getRoomDetail(@PathVariable("roomId") Long id, @AuthenticationPrincipal UserDetails userDetails) {

        Room room = roomService.findById(id, userDetails.getUsername());

        return RoomDto.from(room);
    }

    //사이드패널에서 상세정보 수정
    @PostMapping("/{roomId}/edit")
    public ResponseEntity<Map<String, Object>> updateRoom(
            @PathVariable("roomId") Long id,
            @RequestBody RoomDto roomDto,
            @AuthenticationPrincipal UserDetails userDetails) {

        Map<String, Object> result = roomService.updateRoom(id,userDetails.getUsername(), roomDto);

        return  ResponseEntity.ok(result);
    }

}
