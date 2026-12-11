package com.example.realestate.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class BuildingRoomDto {

    private BuildingDto building;

    private List<RoomDto> rooms;
}
