package com.example.realestate.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class RoomFileDeleteDto {

    List<Long> fileIds;
}
