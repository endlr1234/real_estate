package com.example.realestate.dto;

import com.example.realestate.entity.Person;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class PersonDto {

    private Long id;

    @NotNull
    private String name;

    @Pattern(
            regexp = "^01[016789][0-9]{7,8}$",
            message = "올바른 전화번호 형식으로 입력해주세요."
    )
    private String phone;

    @Pattern(
            regexp = "^[0-9]{13}$",
            message = "주민등록번호는 숫자 13자리로 입력해주세요."
    )
    private String idNumber;


    private String memo;

    public static PersonDto from(Person person) {
        return new PersonDto(
                person.getId(),
                person.getName(),
                person.getPhone(),
                person.getIdNumber(),
                person.getMemo()
        );
    }

    public PersonDto() {
    }
}
