package com.example.realestate.service;

import com.example.realestate.dto.RoomDto;
import com.example.realestate.entity.Building;
import com.example.realestate.entity.Person;
import com.example.realestate.entity.Room;
import com.example.realestate.repository.PersonRepository;
import com.example.realestate.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomService {

    private final RoomRepository roomRepository;
    private final PersonRepository personRepository;

    //빌딩의 층수와 호실정보로 룸생성
    public void createRoom(Building building) {
        for(int i = building.getStartFloor(); i <= building.getEndFloor();i++){
            for(int j = 1; j <= building.getRoom();j++){
                String roomNumber = Integer.toString(i*100+j);
                roomRepository.save(new Room(roomNumber, i, building));
            }
        }
        log.info("호실 생성 완료 ");

    }

    //룸 정보 수정
    @Transactional
    public void updateRoom(Long id, RoomDto roomDto){
        Room findRoom = roomRepository.findById(id).orElseThrow();
        Person lessor = roomDto.getLessorId() != null
                ? personRepository.findById(roomDto.getLessorId()).orElseThrow()
                : null;

        Person tenant = roomDto.getTenantId() != null
                ? personRepository.findById(roomDto.getTenantId()).orElseThrow()
                : null;

        findRoom.update(
                lessor,
                tenant,
                roomDto.getStatus(),
                roomDto.getText()
        );

        log.info("호실 정보 수정 완료 roomId = {}, roomNumber = {}", findRoom.getId(), findRoom.getNumber());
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
