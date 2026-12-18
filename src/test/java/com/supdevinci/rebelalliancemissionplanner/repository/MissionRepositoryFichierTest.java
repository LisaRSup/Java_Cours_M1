package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.exception.StockageException;
import com.supdevinci.rebelalliancemissionplanner.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MissionRepositoryFichierTest {

    @TempDir
    Path dossier;

    private final JsonMapper mapper = JsonMapper.builder().build();

    // Une nouvelle instance sur le même fichier simule un redémarrage
    private MissionRepositoryFichier repository() {
        return new MissionRepositoryFichier(dossier.resolve("missions.json"), mapper);
    }

    private Mission mission() {
        return new Mission(UUID.randomUUID(), "Raid", new Planete(1, "Hoth"),
                new Vaisseau(2, "Faucon", 1, Set.of(3)),
                List.of(new Personnage(3, "Han"), new Personnage(4, "Leia")), StatutEnum.PLANIFIEE);
    }

    @Test
    void sansFichierAucuneMission() {
        assertTrue(repository().findAll().isEmpty());
    }

    @Test
    void uneMissionAjouteeEstRelueApresRedemarrage() {
        Mission mission = mission();
        repository().addMission(mission);

        Mission relue = repository().findById(mission.getId()).orElseThrow();
        assertEquals("Raid", relue.getNom());
        assertEquals(mission.getVaisseau(), relue.getVaisseau());
        assertEquals(mission.getEquipage(), relue.getEquipage());
    }

    @Test
    void unFichierCorrompuLeveUneStockageException() throws IOException {
        Path fichier = dossier.resolve("missions.json");
        Files.writeString(fichier, "{ pas du json");

        var e = assertThrows(StockageException.class, () -> repository().findAll());
        assertTrue(e.getMessage().contains("missions.json"));
    }
}
