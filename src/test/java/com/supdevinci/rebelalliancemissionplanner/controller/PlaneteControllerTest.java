package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.exception.RessourceIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.service.PlaneteService;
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

@WebMvcTest(PlaneteController.class)
class PlaneteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PlaneteService planeteService;

    @Test
    void liste() throws Exception {
        when(planeteService.findAll()).thenReturn(List.of(new Planete(1, "Tatooine")));

        mockMvc.perform(get("/api/planetes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void parId() throws Exception {
        when(planeteService.findById(1)).thenReturn(new Planete(1, "Tatooine"));

        mockMvc.perform(get("/api/planetes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void introuvable404() throws Exception {
        when(planeteService.findById(99)).thenThrow(new RessourceIntrouvableException("Introuvable : 99"));

        mockMvc.perform(get("/api/planetes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Introuvable : 99"));
    }
}
