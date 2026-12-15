package com.example.realestate.dto;

import com.example.realestate.entity.file.RoomFile;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class RoomFileDto {

    private Long id;
    private String fileName;
    private Long fileSize;
    private LocalDateTime createdAt;

    public static RoomFileDto from(RoomFile roomFile) {
        return new RoomFileDto(
                roomFile.getId(),
                roomFile.getOriginalFileName(),
                roomFile.getFileSize(),
                roomFile.getCreatedAt()
        );
    }

}
