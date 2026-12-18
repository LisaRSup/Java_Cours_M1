package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.exception.RessourceIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.service.VaisseauService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VaisseauController.class)
class VaisseauControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VaisseauService vaisseauService;

    @Test
    void liste() throws Exception {
        when(vaisseauService.findAll()).thenReturn(List.of(new Vaisseau(1, "X-wing", 0, Set.of())));

        mockMvc.perform(get("/api/vaisseaux"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void parId() throws Exception {
        when(vaisseauService.findById(1)).thenReturn(new Vaisseau(1, "X-wing", 0, Set.of()));

        mockMvc.perform(get("/api/vaisseaux/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void introuvable404() throws Exception {
        when(vaisseauService.findById(99)).thenThrow(new RessourceIntrouvableException("Introuvable : 99"));

        mockMvc.perform(get("/api/vaisseaux/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Introuvable : 99"));
    }
}
