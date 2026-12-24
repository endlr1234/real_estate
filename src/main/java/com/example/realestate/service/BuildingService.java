package com.example.realestate.service;

import com.example.realestate.dto.BuildingDto;
import com.example.realestate.entity.Building;
import com.example.realestate.entity.Member;
import com.example.realestate.exception.ResourceNotFoundException;
import com.example.realestate.repository.BuildingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BuildingService {

    private final BuildingRepository buildingRepository;
    private final RoomService roomService;
    private final MemberService memberService;

    //건물 생성
    @Transactional
    public Long createBuilding(BuildingDto buildingDto, String loginId) {
        Member member = findMember(loginId);

        Building building = Building.builder()
                .name(buildingDto.getName())
                .unit(buildingDto.getUnit())
                .startFloor(buildingDto.getStartFloor())
                .endFloor(buildingDto.getEndFloor())
                .room(buildingDto.getRoom())
                .address(buildingDto.getAddress())
                .member(member)
                .build();

        buildingRepository.save(building);
        log.info("건물 생성 buildingId = {}, buildingName = {}", building.getId(), building.getName());

        roomService.createRoom(building);
        return building.getId();
    }

    //삭제
    @Transactional
    public void deleteBuilding(Long buildingId, String loginId) {
        Member member = findMember(loginId);
        buildingRepository.deleteByIdAndMember(buildingId, member);
        log.info("건물 삭제 완료 buildingId = {}", buildingId);
    }

    //건물 조회
    public Building findBuilding(Long buildingId, String loginId) {
        Member member = findMember(loginId);
        return buildingRepository.findByIdAndMember(buildingId, member)
                .orElseThrow(()-> new ResourceNotFoundException("존재하지 않는 건물입니다."));
    }

    //빌딩 목록
    public List<Building> findAllBuildingsByMember(String loginId) {
        Member member = findMember(loginId);
        return buildingRepository.findAllByMember(member);
    }

    //수정
    @Transactional
    public void updateBuilding(Long id,BuildingDto buildingDto, String loginId) {
        Member member = findMember(loginId);

        Building building = buildingRepository.findByIdAndMember(id, member)
                .orElseThrow(()-> new ResourceNotFoundException("존재하지 않는 건물입니다."));

        building.updateBuilding(
                buildingDto.getName(),
                buildingDto.getUnit(),
                buildingDto.getAddress()
                );

        log.info("건물 수정 완료 buildingId = {}", building.getId());
    }

    //생성된 건물이 있는지 확인
    public boolean existsByMember(Member member) {
        return buildingRepository.existsByMember(member);
    }

    //멤버가 가지고있는 첫번째 건물 가져오기
    public Building findFirstByMember(Member member) {
        return buildingRepository.findFirstByMemberOrderByIdAsc(member)
                .orElseThrow(()-> new ResourceNotFoundException("존재하지 않는 건물입니다."));
    }

    //회원 조회
    private Member findMember(String loginId) {
        return memberService.findByLoginId(loginId);
    }
}
