package com.example.realestate.dto;

import com.example.realestate.entity.Building;
import com.example.realestate.entity.Member;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class BuildingDto {

    private Long id;

    @NotBlank(message = "건물명을 입력해 주세요")
    private String name;

    @NotBlank(message = "동 이름을 입력해주세요")
    private String unit;

    @NotNull
    @Min(1)
    private int startFloor;

    @NotNull
    @Min(1)
    private int endFloor;

    @NotNull
    @Min(1)
    private int room;

    private String address;
    private Member member;

    public static BuildingDto from(Building building) {
        return new BuildingDto(
                building.getId(),
                building.getName(),
                building.getUnit(),
                building.getStartFloor(),
                building.getEndFloor(),
                building.getRoom(),
                building.getAddress(),
                building.getMember()
        );
    }

    public BuildingDto() {
    }
}
