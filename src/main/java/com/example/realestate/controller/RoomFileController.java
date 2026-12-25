package com.example.realestate.controller;

import com.example.realestate.dto.RoomFileDeleteDto;
import com.example.realestate.dto.RoomFileDto;
import com.example.realestate.dto.RoomFileUploadDto;
import com.example.realestate.entity.file.RoomFile;
import com.example.realestate.service.file.RoomFileService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriUtils;

import java.net.MalformedURLException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/roomfile")
public class RoomFileController {

    private final RoomFileService roomFileService;

    //파일 리스트
    @GetMapping("/{roomId}/files")
    public ResponseEntity<List<RoomFileDto>> fileList(@PathVariable("roomId") Long roomId, @AuthenticationPrincipal UserDetails userDetails) {

        List<RoomFileDto> roomFileDtos = roomFileService.getRoomFiles(roomId, userDetails.getUsername()).stream()
                .map(RoomFileDto::from)
                .toList();

        return ResponseEntity.ok(roomFileDtos);
    }

    //파일 업로드
    @PostMapping("/{roomId}/files")
    public  ResponseEntity<Void> uploadFiles(@PathVariable("roomId") Long roomId,
                                             @ModelAttribute("roomFileUpload") RoomFileUploadDto roomFileUploadDto,
                                             @AuthenticationPrincipal UserDetails userDetails) {
        roomFileService.uploadFile(roomId, roomFileUploadDto.getFiles(), userDetails.getUsername());

        return ResponseEntity.ok().build();
    }

    //파일 다운로드
    @GetMapping("/{fileId}/download")
    public ResponseEntity<Resource> downloadFile(@PathVariable("fileId") Long fileId,
                                                 @AuthenticationPrincipal UserDetails userDetails) throws MalformedURLException {
        RoomFile roomFile = roomFileService.findById(fileId, userDetails.getUsername());

        UrlResource urlResource = new UrlResource("file:" + roomFile.getFilePath());

        String encodedUploadFileName = UriUtils.encode(roomFile.getOriginalFileName(), StandardCharsets.UTF_8);
        String contentDisposition = "attachment; filename=\"" + encodedUploadFileName + "\"";

        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition).body(urlResource);
    }

    //파일 삭제
    @DeleteMapping("/{roomId}/files")
    public ResponseEntity<Void> deleteFile(@PathVariable("roomId") Long roomId,
                                           @RequestBody RoomFileDeleteDto roomFileDeleteDto,
                                           @AuthenticationPrincipal UserDetails userDetails) {
        for(Long fileId : roomFileDeleteDto.getFileIds()){
            roomFileService.deleteById(fileId, userDetails.getUsername());
        }

        return ResponseEntity.ok().build();
    }

}
