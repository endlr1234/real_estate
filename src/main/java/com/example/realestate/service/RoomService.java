package com.example.realestate.service;

import com.example.realestate.dto.RoomDto;
import com.example.realestate.entity.Building;
import com.example.realestate.entity.Room;
import com.example.realestate.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;

    //빌딩의 층수와 호실정보로 룸생성
    public void createRoom(Building building) {
        for(int i = building.getStartFloor(); i <= building.getEndFloor();i++){
            for(int j = 1; j <= building.getRoom();j++){
                String roomNumber = Integer.toString(i*100+j);
                roomRepository.save(new Room(roomNumber, i, building));
            }
        }
    }

    //룸 정보 수정
    @Transactional
    public void updateRoom(Long id, RoomDto roomDto){
        Room findRoom = roomRepository.findById(id).orElseThrow();
        findRoom.update(
                roomDto.getLessor(),
                roomDto.getTenant(),
                roomDto.getStatus(),
                roomDto.getText()
        );
    }

    //빌딩에 포함된 룸 전체 불러오기
    public List<Room> findAllRooms(Building building) {
        return roomRepository.findAllByBuilding(building);
    }

    //룸 검색
    public Room findById(Long id){
        return roomRepository.findById(id).orElse(null);
    }
}
