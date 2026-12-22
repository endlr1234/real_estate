package com.example.realestate.dto;

import com.example.realestate.entity.Gender;
import com.example.realestate.entity.Lessor;
import com.example.realestate.entity.Mobile;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class LessorDto {
    private Integer id;
    private String lessorName;
    private String lessorPhone;
    private Gender gender;
    private Mobile mobile;

    public static LessorDto from(Lessor lessor) {
        return new LessorDto(
                lessor.getId(),
                lessor.getLessorName(),
                lessor.getLessorPhone(),
                lessor.getGender(),
                lessor.getMobile()
        );
    }
}
