package com.supdevinci.rebelalliancemissionplanner;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Test d'intégration : toute l'application, avec les vrais beans (aucun mock)
@SpringBootTest
@AutoConfigureMockMvc
class MissionScenarioTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void creerPuisRelireUneMission() throws Exception {
        String corps = """
                {"nom":"Raid","planeteId":1,"vaisseauId":12,"equipageIds":[1]}
                """;

        String adresse = mockMvc.perform(post("/api/missions").contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(adresse))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Raid"))
                .andExpect(jsonPath("$.statutEnum").value("PLANIFIEE"));

        // Le vaisseau est maintenant pris
        mockMvc.perform(post("/api/missions").contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isConflict());
    }
}
