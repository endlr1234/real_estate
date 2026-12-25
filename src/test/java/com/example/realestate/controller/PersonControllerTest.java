package com.example.realestate.controller;

import com.example.realestate.dto.PersonDto;
import com.example.realestate.service.PersonService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PersonController.class)
class PersonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PersonService personService;

    // 고객 명단 조회
    @Test
    @WithMockUser(username = "spring")
    @DisplayName("고객 명단 조회")
    void personList() throws Exception {
        // given
        List<PersonDto> personDtoList = List.of();

        given(personService.findAllByLoginId("spring"))
                .willReturn(personDtoList);

        // when & then
        mockMvc.perform(get("/person"))
                .andExpect(status().isOk())
                .andExpect(view().name("person/personList"))
                .andExpect(model().attribute("personDtoList", personDtoList));

        then(personService).should()
                .findAllByLoginId("spring");
    }

    // 고객 삭제
    @Test
    @WithMockUser(username = "spring")
    @DisplayName("고객 삭제")
    void deletePerson() throws Exception {
        // given
        Long personId = 1L;

        // when & then
        mockMvc.perform(post("/person/{personId}/delete", personId)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/person"));

        then(personService).should()
                .delete(personId, "spring");
    }

    // 고객 검색
    @Test
    @WithMockUser(username = "spring")
    @DisplayName("고객 검색")
    void search() throws Exception {
        // given
        String searchName = "홍길동";
        List<PersonDto> personDtoList = List.of();

        given(personService.findAllByNameContaining(searchName, "spring"))
                .willReturn(personDtoList);

        // when & then
        mockMvc.perform(get("/person/search")
                        .param("searchName", searchName))
                .andExpect(status().isOk())
                .andExpect(view().name("person/personList"))
                .andExpect(model().attribute("personDtoList", personDtoList))
                .andExpect(model().attribute("searchName", searchName));

        then(personService).should()
                .findAllByNameContaining(searchName, "spring");
    }

    // 모달용 고객 명단 조회
    @Test
    @WithMockUser(username = "spring")
    @DisplayName("모달용 고객 명단 조회")
    void personListJson() throws Exception {
        // given
        List<PersonDto> personDtoList = List.of();

        given(personService.findAllByLoginId("spring"))
                .willReturn(personDtoList);

        // when & then
        mockMvc.perform(get("/person/personsJson"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());

        then(personService).should()
                .findAllByLoginId("spring");
    }
}