package com.example.realestate.repository.file;

import com.example.realestate.entity.Member;
import com.example.realestate.entity.file.RoomFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoomFileRepository extends JpaRepository<RoomFile, Long> {

    RoomFile save(RoomFile roomFile);

    Optional<RoomFile> findByIdAndRoom_Building_Member(Long id, Member member);

    List<RoomFile> findAllByRoomIdAndRoom_Building_Member(Long roomId, Member member);

    void deleteById(Long fileId);

}
