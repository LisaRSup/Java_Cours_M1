package com.supdevinci.rebelalliancemissionplanner.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.supdevinci.rebelalliancemissionplanner.dto.CreerMissionDTO;
import com.supdevinci.rebelalliancemissionplanner.dto.MissionDTO;
import com.supdevinci.rebelalliancemissionplanner.repository.*;

class MissionServiceTest {

    private MissionRepository missionRepo;
    private MissionService service;

    @BeforeEach
    void initialiser() {
        // Un repository et un service neufs pour chaque test
        missionRepo = new MissionRepositoryInMemory();
        service = new MissionService(new PlaneteRepositoryInMemory(), new VaisseauRepositoryInMemory(),
                new PersonnageRepositoryInMemory(), missionRepo);
    }

    // X-wing (id 12, capacité 0 => équipage de 1), planète Tatooine (id 1), Luke (id 1)
    private CreerMissionDTO missionValide(String nom) {
        return new CreerMissionDTO(nom, 1, 12, List.of(1));
    }

    // Une mission valide est créée et enregistrée avec ses bonnes données
    @Test
    void creerMission_valide_ajouteLaMission() {

        UUID id = service.creerMission(missionValide("Raid sur Tatooine")).id();

        MissionDTO mission = service.findById(id);
        assertEquals("Raid sur Tatooine", mission.nom());
        assertEquals("Tatooine", mission.planetecible().nom());
        assertEquals("X-wing", mission.vaisseau().nom());
        assertEquals(1, mission.equipage().size());
        assertEquals("Luke Skywalker", mission.equipage().get(0).nom());
    }

    // Chercher une mission par un id existant retourne cette mission
    @Test
    void missionFindById_existante_retourneLaMission() {
        UUID id = service.creerMission(missionValide("Reconnaissance")).id();

        assertEquals(id, service.findById(id).id());
    }

    // Deux missions créées à la suite reçoivent des ids différents
    @Test
    void creerMission_idsUniques() {
        UUID premier = service.creerMission(missionValide("Première")).id();

        // Autre vaisseau (Millennium Falcon, équipage de 4)
        UUID second = service.creerMission(new CreerMissionDTO("Seconde", 2, 10, List.of(1, 5, 9, 13))).id();

        assertNotEquals(premier, second);
    }

    // Chercher une mission par un id inconnu lève une IllegalArgumentException
    @Test
    void missionFindById_inexistante_leveUneException() {
        assertThrows(IllegalArgumentException.class, () -> service.findById(UUID.randomUUID()));
    }

    // Une mission avec un nom vide est refusée et n'est pas enregistrée
    @Test
    void creerMission_nomVide_estRefusee() {

        assertThrows(IllegalArgumentException.class, () -> service.creerMission(new CreerMissionDTO("", 1, 12, List.of(1))));
        assertTrue(missionRepo.findAll().isEmpty());
    }

    // Une mission sur une planète inconnue est refusée et n'est pas enregistrée
    @Test
    void creerMission_planeteInconnue_estRefusee() {

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.creerMission(new CreerMissionDTO("Mission", 99, 12, List.of(1))));
        assertTrue(e.getMessage().contains("planète"));
        assertTrue(missionRepo.findAll().isEmpty());
    }

    // Une mission avec un vaisseau inconnu est refusée
    @Test
    void creerMission_vaisseauInconnu_estRefusee() {

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.creerMission(new CreerMissionDTO("Mission", 1, 999, List.of(1))));
        assertTrue(e.getMessage().contains("vaisseau"));
    }

    // Une mission en double avec un vaisseau déjà utilisé est refusée
    @Test
    void creerMission_vaisseauDejaUtilise_estRefusee() {
        service.creerMission(missionValide("Première mission"));

        // Même vaisseau (X-wing) pour une seconde mission

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.creerMission(new CreerMissionDTO("Seconde mission", 2, 12, List.of(5))));
        assertTrue(e.getMessage().contains("déjà utilisé"));
        assertEquals(1, missionRepo.findAll().size());
    }
}
