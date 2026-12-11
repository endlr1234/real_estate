package com.example.realestate.controller;

import com.example.realestate.dto.RoomDto;
import com.example.realestate.entity.Room;
import com.example.realestate.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/room")
public class RoomController {

    private final RoomService roomService;

    //사이드패널에 들어갈 상세정보
    @GetMapping("/{id}/detail")
    @ResponseBody
    public RoomDto getRoomDetail(@PathVariable Long id) {

        Room room = roomService.findById(id);

        return RoomDto.from(room);
    }

    //사이드패널에서 상세정보 수정
    @PostMapping("/{id}/update")
    public ResponseEntity<Void> updateRoom(
            @PathVariable Long id,
            @RequestBody RoomDto roomDto) {

        roomService.updateRoom(id, roomDto);

        return  ResponseEntity.ok().build();
    }

}
