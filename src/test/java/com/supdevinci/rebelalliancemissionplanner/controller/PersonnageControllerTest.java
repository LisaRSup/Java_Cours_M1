package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.dto.PersonnageDTO;
import com.supdevinci.rebelalliancemissionplanner.exception.RessourceIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.service.PersonnageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PersonnageController.class)
class PersonnageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PersonnageService personnageService;

    @Test
    void liste() throws Exception {
        when(personnageService.findAll()).thenReturn(List.of(new PersonnageDTO(1, "Luke Skywalker")));

        mockMvc.perform(get("/api/personnages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void parId() throws Exception {
        when(personnageService.findById(1)).thenReturn(new PersonnageDTO(1, "Luke Skywalker"));

        mockMvc.perform(get("/api/personnages/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void introuvable404() throws Exception {
        when(personnageService.findById(99)).thenThrow(new RessourceIntrouvableException("Introuvable : 99"));

        mockMvc.perform(get("/api/personnages/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Introuvable : 99"));
    }
}
