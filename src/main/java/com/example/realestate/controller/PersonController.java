package com.example.realestate.controller;

import com.example.realestate.dto.PersonDto;
import com.example.realestate.entity.Person;
import com.example.realestate.service.PersonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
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
    public String personList(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        model.addAttribute("personDtoList", personService.findAllByLoginId(userDetails.getUsername()));

        return "person/personList";
    }

    //고객 등록폼
    @GetMapping("/create")
    public String createPersonForm(Model model) {
        model.addAttribute("personDto", new PersonDto());
        return "person/createPerson";
    }

    //고객 등록
    @PostMapping("/create")
    public String createPerson(@Valid @ModelAttribute("personDto") PersonDto personDto,
                               BindingResult bindingResult,
                               @AuthenticationPrincipal UserDetails  userDetails) {

        if(bindingResult.hasErrors()) {
            return "person/createPerson";
        }

        personService.createPerson(personDto, userDetails.getUsername());

        return "redirect:/person";
    }

    //고객 상세정보 폼
    @GetMapping("/{personId}/detail")
    public String personDetail(@PathVariable("personId") Long personId,
                               Model model,
                               @AuthenticationPrincipal UserDetails userDetails) {

        PersonDto personDto = PersonDto.from(personService.findById(personId, userDetails.getUsername()));
        model.addAttribute("personDto", personDto);
        return "person/personDetail";
    }

    //고객 삭제 폼
    @GetMapping("/{personId}/delete")
    public String deletePersonForm(@PathVariable("personId") Long personId,
                                   Model model,
                                   @AuthenticationPrincipal UserDetails userDetails) {

        PersonDto personDto = PersonDto.from(personService.findById(personId, userDetails.getUsername()));
        model.addAttribute("personDto", personDto);

        return "person/deletePerson";
    }

    //고객 삭제
    @PostMapping("/{personId}/delete")
    public String deletePerson(@PathVariable("personId") Long personId,
                               @AuthenticationPrincipal UserDetails userDetails) {

        personService.delete(personId, userDetails.getUsername());

        return "redirect:/person";
    }

    //고객 정보 수정폼 호출
    @GetMapping("/{personId}/edit")
    public String editPersonForm(@PathVariable("personId") Long personId,
                                 Model model,
                                 @AuthenticationPrincipal UserDetails userDetails) {

        PersonDto personDto = PersonDto.from(personService.findById(personId, userDetails.getUsername()));
        model.addAttribute("personDto", personDto);
        return "person/editPerson";
    }

    //고개 정보 수정
    @PostMapping("/{personId}/edit")
    public String editPerson(@PathVariable("personId") Long personId,
                             @ModelAttribute PersonDto personDto,
                             BindingResult bindingResult,
                             @AuthenticationPrincipal UserDetails userDetails) {

        if(bindingResult.hasErrors()) {
            return "person/editPerson";
        }

        personService.update(personId, personDto, userDetails.getUsername());
        return "redirect:/person/" + personId + "/detail";
    }

    //고객 검색
    @GetMapping("/search")
    public String search(@RequestParam("searchName") String searchName,
                         Model model,
                         @AuthenticationPrincipal UserDetails userDetails) {

        model.addAttribute("personDtoList", personService.findAllByNameContaining(searchName, userDetails.getUsername()));
        model.addAttribute("searchName", searchName);

        return "person/personList";
    }

    //모달용 고객 명단 호출(Json)
    @GetMapping("/personsJson")
    @ResponseBody
    public ResponseEntity<List<PersonDto>> personListJson(@AuthenticationPrincipal UserDetails  userDetails) {

        return ResponseEntity.ok(personService.findAllByLoginId(userDetails.getUsername()));
    }

    // 모달 전용 고객 등록
    @PostMapping("/create-modal")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createPersonModal(@Valid @ModelAttribute("personDto") PersonDto personDto,
                                                                 BindingResult bindingResult,
                                                                 @AuthenticationPrincipal UserDetails  userDetails) {

        // 입력값 검증 실패
        if (bindingResult.hasErrors()) {

            Map<String, Object> errors = new HashMap<>();

            bindingResult.getFieldErrors().forEach(error ->
                    errors.put(error.getField(), error.getDefaultMessage())
            );

            return ResponseEntity.badRequest().body(errors);
        }

            personService.createPerson(personDto,userDetails.getUsername());

            return ResponseEntity.ok().build();
    }

}
