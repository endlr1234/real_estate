package com.example.realestate.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Getter
@Setter
public class RoomFileUploadDto {

    private List<MultipartFile> files;
}
