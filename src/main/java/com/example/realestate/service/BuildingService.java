package com.example.realestate.service;

import com.example.realestate.dto.BuildingDto;
import com.example.realestate.entity.Building;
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
    public Long createBuilding(BuildingDto buildingDto) {

        Building building = Building.builder()
                .name(buildingDto.getName())
                .unit(buildingDto.getUnit())
                .startFloor(buildingDto.getStartFloor())
                .endFloor(buildingDto.getEndFloor())
                .room(buildingDto.getRoom())
                .address(buildingDto.getAddress())
                .build();

        buildingRepository.save(building);
        roomService.createRoom(building);
        return building.getId();
    }

    @Transactional
    public void deleteBuilding(Long buildingId) {
        buildingRepository.deleteById(buildingId);
    }

    public Building findBuilding(Long buildingId) {
        return buildingRepository.findById(buildingId).orElse(null);
    }

    public List<Building> findAllBuildings() {
        return buildingRepository.findAll();
    }

    @Transactional
    public void updateBuilding(Long id,BuildingDto buildingDto) {
        Building building = buildingRepository.findById(id).orElse(null);

        building.updateBuilding(
                buildingDto.getName(),
                buildingDto.getUnit(),
                buildingDto.getAddress()
                );

    }
}
