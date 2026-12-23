package com.example.realestate.service;

import com.example.realestate.dto.LessorDto;
import com.example.realestate.dto.RoomDto;
import com.example.realestate.entity.*;
import com.example.realestate.enums.MaxAmountRatio;
import com.example.realestate.exception.ResourceNotFoundException;
import com.example.realestate.repository.LessorRepository;
import com.example.realestate.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomService {

    private final RoomRepository roomRepository;
    private final PersonService personService;
    private final NotificationService notificationService;
    private final LessorRepository lessorRepository;
    private final MemberService memberService;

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
    public Map<String, Object> updateRoom(Long roomId,String loginId, RoomDto roomDto){
        Room findRoom = roomRepository.findByIdAndBuilding_Member(roomId,findMember(loginId))
                .orElseThrow(() -> new ResourceNotFoundException("호실을 찾을 수 없습니다."));

        Person tenant = roomDto.getTenantId() != null
                ? personService.findById(roomDto.getTenantId(),loginId)
                : null;

        //메모내용 변경시 날짜값 입력
        insertMemoDateTime(roomDto, findRoom);

        //알림 생성
        if(findRoom.getExpirationDate() != roomDto.getExpirationDate() && roomDto.getExpirationDate() != null){
            notificationService.deleteAllByRoomId(roomId);
            notificationService.createExpirationNotification(loginId, roomId, roomDto.getExpirationDate());
        }

        //소유자 목록 갱신
        lessorUpdate(roomDto, findRoom);

        Long unsubstantiatedAmount = null;

        if(roomDto.getMaximumSecuredAmount() != null){
            unsubstantiatedAmount = calUnsubstantiatedAmount(roomDto.getMaximumSecuredAmount(),roomDto.getMaxAmountRatio());
        }

        findRoom.update(
                tenant,
                roomDto.getStatus(),
                roomDto.getText(),
                roomDto.isAdvertised(),
                roomDto.getContractDate(),
                roomDto.getExpirationDate(),
                roomDto.getMaximumSecuredAmount(),
                unsubstantiatedAmount,
                roomDto.getMaxAmountRatio()
        );

        log.info("호실 정보 수정 완료 roomId = {}, roomNumber = {}", findRoom.getId(), findRoom.getNumber());

        return createUpdateRoomResponse(findRoom, tenant);
    }

    //빌딩에 포함된 룸 전체 불러오기
    public List<RoomDto> findAllRooms(Building building) {
        return roomRepository.findAllByBuilding(building).stream()
                .map(RoomDto::from)
                .sorted(
                        Comparator.comparingInt(RoomDto::getBelongingFloor)
                                .reversed()
                                .thenComparingInt(
                                        room -> Integer.parseInt(room.getNumber())
                                )
                )
                .toList();
    }

    //룸 검색
    public Room findById(Long id, String loginId){
        return roomRepository.findByIdAndBuilding_Member(id, findMember(loginId))
                .orElseThrow(() -> new ResourceNotFoundException("호실을 찾을 수 없습니다."));
    }



    //메모 변경시 날짜값 입력
    private void insertMemoDateTime(RoomDto roomDto, Room findRoom) {
        if (!Objects.equals(findRoom.getText(), roomDto.getText()) && !roomDto.getText().equals("")) {
            String getText = roomDto.getText();
            getText = getText+" "+LocalDate.now().toString();
            roomDto.setText(getText);
        }
    }

    //실채무값 계산
    private Long calUnsubstantiatedAmount(Long maximumSecuredAmount, MaxAmountRatio maxAmountRatio){
        BigDecimal ratio = BigDecimal.valueOf(maxAmountRatio.getValue()).divide(BigDecimal.valueOf(100));
        BigDecimal actualDebt = BigDecimal.valueOf(maximumSecuredAmount).divide(ratio, 0, RoundingMode.HALF_UP);
        return actualDebt.longValue();
    }

    //룸 업데이트 응답
    private Map<String, Object> createUpdateRoomResponse(Room findRoom, Person tenant) {
        Map<String, Object> result = new HashMap<>();
        result.put("id", findRoom.getId());
        result.put("number", findRoom.getNumber());
        result.put("status", findRoom.getStatus());
        result.put("tenantName", tenant != null ? tenant.getName() : "없음");
        result.put("tenantId", tenant != null ? tenant.getId() : null);
        result.put("text", findRoom.getText());
        result.put("advertised", findRoom.isAdvertised());
        result.put("lessors", findRoom.getLessors().stream()
                .map(LessorDto::from)
                .toList());
        result.put("contractDate", findRoom.getContractDate());
        result.put("expirationDate", findRoom.getExpirationDate());
        result.put("maximumSecuredAmount", findRoom.getMaximumSecuredAmount());
        result.put("maxAmountRatio", findRoom.getMaxAmountRatio());
        result.put("unsubstantiatedAmount", findRoom.getUnsubstantiatedAmount());
        return result;
    }

    //소유자 업데이트
    private void lessorUpdate(RoomDto roomDto, Room findRoom) {
        List<Lessor> lessors = findRoom.getLessors();
        List<LessorDto> lessorDtos = roomDto.getLessors();

        lessors.removeIf(lessor ->
                lessorDtos.stream().noneMatch(lessorDto ->
                        Objects.equals(lessor.getId(), lessorDto.getId())
                )
        );

        for (LessorDto lessorDto : lessorDtos) {
            if(lessorDto.getId() != null){
                Lessor lessor = lessors.stream()
                        .filter(l -> Objects.equals(l.getId(), lessorDto.getId()))
                        .findFirst()
                        .orElse(null);

                lessor.update(
                        lessorDto.getLessorName(),
                        lessorDto.getLessorPhone(),
                        lessorDto.getGender(),
                        lessorDto.getMobile()
                );
            } else {
                Lessor newLessor = Lessor.builder()
                        .lessorName(lessorDto.getLessorName())
                        .lessorPhone(lessorDto.getLessorPhone())
                        .gender(lessorDto.getGender())
                        .mobile(lessorDto.getMobile())
                        .room(findRoom)
                        .build();
                lessorRepository.save(newLessor);
            }
        }
    }

    //회원 조회
    private Member findMember(String loginId) {
        return memberService.findByLoginId(loginId);
    }
}
