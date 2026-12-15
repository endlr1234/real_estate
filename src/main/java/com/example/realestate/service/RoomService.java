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

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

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
    public Map<String, Object> updateRoom(Long id, RoomDto roomDto){
        Room findRoom = roomRepository.findById(id).orElseThrow();

        Person tenant = roomDto.getTenantId() != null
                ? personRepository.findById(roomDto.getTenantId()).orElseThrow()
                : null;

        if (!Objects.equals(findRoom.getText(), roomDto.getText()) && !roomDto.getText().equals("")) {
            String getText = roomDto.getText();
            getText = getText+" "+LocalDate.now().toString();
            roomDto.setText(getText);
        }

        findRoom.update(
                roomDto.getLessorName(),
                roomDto.getLessorPhone(),
                tenant,
                roomDto.getStatus(),
                roomDto.getText(),
                roomDto.isAdvertised()
        );

        log.info("호실 정보 수정 완료 roomId = {}, roomNumber = {}", findRoom.getId(), findRoom.getNumber());

        return createUpdateRoomReponse(findRoom, tenant);
    }

    //빌딩에 포함된 룸 전체 불러오기
    public List<Room> findAllRooms(Building building) {
        return roomRepository.findAllByBuilding(building);
    }

    //룸 검색
    public Room findById(Long id){
        return roomRepository.findById(id).orElse(null);
    }

    //룸 업데이트 응답
    private static Map<String, Object> createUpdateRoomReponse(Room findRoom, Person tenant) {
        Map<String, Object> result = new HashMap<>();
        result.put("id", findRoom.getId());
        result.put("number", findRoom.getNumber());
        result.put("status", findRoom.getStatus());
        result.put("lessorName", findRoom.getLessorName());
        result.put("lessorPhone", findRoom.getLessorPhone());
        result.put("tenantName", tenant != null ? tenant.getName() : "없음");
        result.put("tenantId", tenant != null ? tenant.getId() : null);
        result.put("text", findRoom.getText());
        result.put("advertised", findRoom.isAdvertised());
        return result;
    }
}
