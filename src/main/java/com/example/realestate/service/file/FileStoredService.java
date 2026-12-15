package com.example.realestate.service.file;

import com.example.realestate.exception.FileStorageException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileStoredService {

    @Value("${file.upload.path}")
    private String uploadPath;

    //UUID 생성
    public String addUuid(String fileName){
        return UUID.randomUUID().toString()+"_"+fileName;
    }

    //파일 경로
    public String filePath(String fileName){
        Path path = Paths.get(uploadPath);
        Path filePath = path.resolve(fileName);

        return filePath.toString();
    }

    //파일 저장
    public void storeFile(MultipartFile file, String fileName) {

        try{
            Path path = Paths.get(uploadPath);
            Path filePath = path.resolve(fileName);
            file.transferTo(filePath.toFile());
        } catch(IOException e){
            throw new FileStorageException("파일 저장에 실패하였습니다.", e);
        }

    }

    //파일 삭제
    public void deleteFile(String filePath) {

        try{
            Path path = Paths.get(filePath);

            Files.deleteIfExists(path);
        } catch (IOException e){
            throw new FileStorageException("파일 삭제에 실패하였습니다.", e);
        }

    }
}
