package com.example.realestate.service;

import com.example.realestate.dto.BuildingDto;
import com.example.realestate.entity.Building;
import com.example.realestate.entity.Member;
import com.example.realestate.repository.BuildingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BuildingService {

    private final BuildingRepository buildingRepository;
    private final RoomService roomService;

    //건물 생성
    @Transactional
    public Long createBuilding(BuildingDto buildingDto, Member member) {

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
        roomService.createRoom(building);
        return building.getId();
    }

    //삭제
    @Transactional
    public void deleteBuilding(Long buildingId) {
        buildingRepository.deleteById(buildingId);
    }

    public Building findBuilding(Long buildingId) {
        return buildingRepository.findById(buildingId).orElse(null);
    }

    //로그인한 사용자의 빌딩 검색
    public Building findBuildingByBuildingIdAndMemberId(Long buildingId, Long memberId) {
        return buildingRepository.findByIdAndMemberId(buildingId, memberId).orElse(null);
    }

    //빌딩 목록
    public List<Building> findAllBuildingsByMember(Member member) {
        return buildingRepository.findAllByMember(member);
    }

    //수정
    @Transactional
    public void updateBuilding(Long id,BuildingDto buildingDto) {
        Building building = buildingRepository.findById(id).orElse(null);

        building.updateBuilding(
                buildingDto.getName(),
                buildingDto.getUnit(),
                buildingDto.getAddress()
                );

    }

    //생성된 건물이 있는지 확인
    public boolean existsByMember(Member member) {
        return buildingRepository.existsByMember(member);
    }

    //멤버가 가지고있는 첫번째 건물 가져오기
    public Building findFirstByMember(Member member) {
        return buildingRepository.findFirstByMemberOrderByIdAsc(member).orElse(null);
    }
}
