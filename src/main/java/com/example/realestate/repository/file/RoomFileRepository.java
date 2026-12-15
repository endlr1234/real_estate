package com.example.realestate.repository.file;

import com.example.realestate.entity.file.RoomFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoomFileRepository extends JpaRepository<RoomFile, Long> {

    RoomFile save(RoomFile roomFile);

    Optional<RoomFile> findById(Long id);

    List<RoomFile> findAllByRoomId(Long roomId);

    void deleteById(Long fileId);

}
