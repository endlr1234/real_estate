package com.example.realestate.service;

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
    public Long createBuilding(Building building) {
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

}
