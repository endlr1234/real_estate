package com.example.realestate.service.file;

import com.example.realestate.entity.Room;
import com.example.realestate.entity.file.RoomFile;
import com.example.realestate.repository.RoomRepository;
import com.example.realestate.repository.file.RoomFileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomFileService {
    private final RoomFileRepository roomFileRepository;
    private final RoomRepository roomRepository;
    private final FileStoredService fileStoredService;

    //파일 업로드
    public Long uploadFile(Long roomId, List<MultipartFile> files) {
        Room findRoom = roomRepository.findById(roomId).orElse(null);

        for(MultipartFile file : files) {
            String storedFileName = fileStoredService.addUuid(file.getOriginalFilename());

            RoomFile roomFile = RoomFile.builder()
                    .originalFileName(file.getOriginalFilename())
                    .storedFileName(storedFileName)
                    .filePath(fileStoredService.filePath(storedFileName))
                    .fileSize(file.getSize())
                    .fileType(file.getContentType())
                    .room(findRoom)
                    .build();

            roomFileRepository.save(roomFile);

            fileStoredService.storeFile(file,storedFileName);
        }

        return roomId;
    }

    //파일 전체 목록 조회
    public List<RoomFile> getRoomFiles(Long roomId) {
        return roomFileRepository.findAllByRoomId(roomId);
    }

    //파일 다운로드 경로
    public RoomFile findById(Long fileId){
        return roomFileRepository.findById(fileId).orElse(null);
    }

    //파일 삭제(다수 가능)
    public void deleteById(Long roomfileId) {
        RoomFile roomFile = roomFileRepository.findById(roomfileId).orElse(null);
        fileStoredService.deleteFile(roomFile.getFilePath());

        roomFileRepository.deleteById(roomfileId);
    }
}
