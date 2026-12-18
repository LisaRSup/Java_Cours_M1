package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.dto.CreerMissionDTO;
import com.supdevinci.rebelalliancemissionplanner.dto.MissionDTO;
import com.supdevinci.rebelalliancemissionplanner.dto.PersonnageDTO;
import com.supdevinci.rebelalliancemissionplanner.dto.PlaneteDTO;
import com.supdevinci.rebelalliancemissionplanner.dto.VaisseauDTO;
import com.supdevinci.rebelalliancemissionplanner.exception.LimiteMissionsEnCoursException;
import com.supdevinci.rebelalliancemissionplanner.exception.MissionDejaTermineeException;
import com.supdevinci.rebelalliancemissionplanner.exception.MissionRefuseeException;
import com.supdevinci.rebelalliancemissionplanner.exception.RessourceIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaUtiliseException;
import com.supdevinci.rebelalliancemissionplanner.model.StatutEnum;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Démarre seulement la couche web : ce controller + le GlobalExceptionHandler
@WebMvcTest(MissionController.class)
class MissionControllerTest {

    private static final UUID ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    private static final String CREATION = """
            {"nom":"Raid","planeteId":1,"vaisseauId":12,"equipageIds":[1]}
            """;

    private static final String MODIFICATION = """
            {"id":"11111111-1111-1111-1111-111111111111","nom":"Raid",
             "planeteCible":{"id":1,"nom":"Tatooine"},
             "vaisseau":{"id":12,"nom":"X-wing","capacitePassagers":0},
             "equipage":[{"id":1,"nom":"Luke Skywalker"}],
             "statutEnum":"PLANIFIEE"}
            """;

    // Envoie de fausses requêtes HTTP, sans lancer de serveur
    @Autowired
    private MockMvc mockMvc;

    // Faux service : remplace le vrai dans le contexte Spring
    @MockitoBean
    private MissionService missionService;

    private MissionDTO mission(StatutEnum statut) {
        return new MissionDTO(ID, "Raid", new PlaneteDTO(1, "Tatooine"), new VaisseauDTO(12, "X-wing", 0),
                List.of(new PersonnageDTO(1, "Luke Skywalker")), statut);
    }

    @Test
    void listeDesMissions() throws Exception {
        when(missionService.findAll()).thenReturn(List.of(mission(StatutEnum.PLANIFIEE)));

        mockMvc.perform(get("/api/missions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nom").value("Raid"));
    }

    @Test
    void missionParId() throws Exception {
        when(missionService.findById(ID)).thenReturn(mission(StatutEnum.PLANIFIEE));

        mockMvc.perform(get("/api/missions/{id}", ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID.toString()))
                .andExpect(jsonPath("$.vaisseau.nom").value("X-wing"));
    }

    @Test
    void missionIntrouvable404() throws Exception {
        when(missionService.findById(ID)).thenThrow(new RessourceIntrouvableException("Mission introuvable"));

        mockMvc.perform(get("/api/missions/{id}", ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Mission introuvable"));
    }

    @Test
    void idMalForme400() throws Exception {
        mockMvc.perform(get("/api/missions/abc"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(missionService);
    }

    @Test
    void creation201() throws Exception {
        when(missionService.creerMission(any())).thenReturn(mission(StatutEnum.PLANIFIEE));

        mockMvc.perform(post("/api/missions").contentType(MediaType.APPLICATION_JSON).content(CREATION))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/missions/" + ID))
                .andExpect(jsonPath("$.statutEnum").value("PLANIFIEE"));

        // Le JSON a bien été transformé en DTO et transmis au service
        verify(missionService).creerMission(new CreerMissionDTO("Raid", 1, 12, List.of(1)));
    }

    @Test
    void creationRefusee422() throws Exception {
        when(missionService.creerMission(any())).thenThrow(new MissionRefuseeException("Pas de pilote"));

        mockMvc.perform(post("/api/missions").contentType(MediaType.APPLICATION_JSON).content(CREATION))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.detail").value("Pas de pilote"));
    }

    @Test
    void vaisseauDejaUtilise409() throws Exception {
        when(missionService.creerMission(any())).thenThrow(new VaisseauDejaUtiliseException("Déjà utilisé"));

        mockMvc.perform(post("/api/missions").contentType(MediaType.APPLICATION_JSON).content(CREATION))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    // @Valid refuse le corps avant d'appeler le service
    @Test
    void corpsInvalide400() throws Exception {
        mockMvc.perform(post("/api/missions").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nom":"","equipageIds":[]}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(missionService);
    }

    @Test
    void jsonInvalide400() throws Exception {
        mockMvc.perform(post("/api/missions").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(missionService);
    }

    @Test
    void erreurImprevue500SansDetailTechnique() throws Exception {
        when(missionService.findAll()).thenThrow(new IllegalStateException("secret interne"));

        mockMvc.perform(get("/api/missions"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.detail").value("Une erreur interne est survenue."));
    }

    @Test
    void miseAJourDuStatut() throws Exception {
        when(missionService.updateStatut(any())).thenReturn(mission(StatutEnum.EN_COURS));

        mockMvc.perform(put("/api/missions").contentType(MediaType.APPLICATION_JSON).content(MODIFICATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statutEnum").value("EN_COURS"));

        verify(missionService).updateStatut(argThat(m -> m.getId().equals(ID)));
    }

    @Test
    void missionDejaTerminee409() throws Exception {
        when(missionService.updateStatut(any())).thenThrow(new MissionDejaTermineeException("Terminée"));

        mockMvc.perform(put("/api/missions").contentType(MediaType.APPLICATION_JSON).content(MODIFICATION))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void limiteMissionsEnCours409() throws Exception {
        when(missionService.updateStatut(any())).thenThrow(new LimiteMissionsEnCoursException("Limite atteinte"));

        mockMvc.perform(put("/api/missions").contentType(MediaType.APPLICATION_JSON).content(MODIFICATION))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}
