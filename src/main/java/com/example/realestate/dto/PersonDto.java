package com.example.realestate.dto;

import com.example.realestate.entity.Person;
import jakarta.validation.constraints.NotNull;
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

    private String phone;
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
