package com.example.realestate.controller;

import com.example.realestate.dto.PersonDto;
import com.example.realestate.entity.Person;
import com.example.realestate.service.PersonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/person")
@RequiredArgsConstructor
public class PersonController {

    private final PersonService personService;

    //고객 명단 호출
    @GetMapping
    public String personList(Model model) {
        List<Person> persons = personService.findAll();

        List<PersonDto> personDtoList = persons.stream()
                .map(PersonDto::from)
                .toList();

        model.addAttribute("personDtoList", personDtoList);
        return "person/personList";
    }

    //고객 명단 호출
    @GetMapping("/personsJson")
    @ResponseBody
    public ResponseEntity<List<PersonDto>> personListJson() {
        List<Person> persons = personService.findAll();

        List<PersonDto> personDtoList = persons.stream()
                .map(PersonDto::from)
                .toList();

        return ResponseEntity.ok(personDtoList);
    }

    //고객 등록폼
    @GetMapping("/create")
    public String createPersonForm(Model model) {
        model.addAttribute("personDto", new PersonDto());
        return "person/createPerson";
    }

    //고객 등록
    @PostMapping("/create")
    public String createPerson(@Valid @ModelAttribute("personDto") PersonDto personDto, BindingResult bindingResult) {

        if(bindingResult.hasErrors()) {
            return "person/createPerson";
        }

        Person person = Person.builder()
                .name(personDto.getName())
                .phone(personDto.getPhone())
                .idNumber(personDto.getIdNumber())
                .memo(personDto.getMemo())
                .build();

        personService.createPerson(person);

        return "redirect:/person";
    }

    //고객 상세정보 폼
    @GetMapping("/{personId}/detail")
    public String personDetail(@PathVariable("personId") Long personId, Model model) {
        PersonDto personDto = PersonDto.from(personService.findById(personId));
        model.addAttribute("personDto", personDto);
        return "person/personDetail";
    }

    //고객 삭제 폼
    @GetMapping("/{personId}/delete")
    public String deletePersonForm(@PathVariable("personId") Long personId, Model model) {
        PersonDto personDto = PersonDto.from(personService.findById(personId));
        model.addAttribute("personDto", personDto);

        return "person/deletePerson";
    }

    //고객 삭제
    @PostMapping("/{personId}/delete")
    public String deletePerson(@PathVariable("personId") Long personId) {
        personService.delete(personId);

        return "redirect:/person";
    }

    //고객 정보 수정폼 호출
    @GetMapping("/{personId}/edit")
    public String editPersonForm(@PathVariable("personId") Long personId, Model model) {

        PersonDto personDto = PersonDto.from(personService.findById(personId));
        model.addAttribute("personDto", personDto);
        return "person/editPerson";
    }

    //고개 정보 수정
    @PostMapping("/{personId}/edit")
    public String editPerson(@PathVariable("personId") Long personId,
                             @ModelAttribute PersonDto personDto,
                             BindingResult bindingResult) {

        if(bindingResult.hasErrors()) {
            return "person/editPerson";
        }

        personService.update(personId, personDto);
        return "redirect:/person/" + personId + "/detail";
    }

    //고객 검색
    @GetMapping("/search")
    public String search(@RequestParam("searchName") String searchName, Model model) {
        List<Person> persons = personService.findAllByNameContaining(searchName);

        List<PersonDto> personDtoList = persons.stream()
                .map(PersonDto::from)
                .toList();

        model.addAttribute("personDtoList", personDtoList);
        model.addAttribute("searchName", searchName);

        return "person/personList";
    }

    // 모달 전용 고객 등록
    @PostMapping("/create-modal")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createPersonModal(
            @RequestParam String name,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String idNumber, BindingResult bindingResult) {

        // 입력값 검증 실패
        if (bindingResult.hasErrors()) {

            Map<String, Object> errors = new HashMap<>();

            bindingResult.getFieldErrors().forEach(error ->
                    errors.put(error.getField(), error.getDefaultMessage())
            );

            return ResponseEntity.badRequest().body(errors);
        }

            Person person = Person.builder()
                    .name(name)
                    .phone(phone)
                    .idNumber(idNumber)
                    .build();

            personService.createPerson(person);

            return ResponseEntity.ok().build();
    }


}
