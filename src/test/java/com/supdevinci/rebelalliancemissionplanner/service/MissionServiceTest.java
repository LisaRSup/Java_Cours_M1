package com.supdevinci.rebelalliancemissionplanner.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.repository.*;

class MissionServiceTest {

    private MissionRepository missionRepo;
    private MissionService service;
    private final InputStream originalIn = System.in;

    @BeforeEach
    void initialiser() {
        // Un repository et un service neufs pour chaque test
        missionRepo = new MissionRepositoryInMemory();
        service = new MissionService(new PlaneteRepositoryInMemory(), new VaisseauRepositoryInMemory(),
                new PersonnageRepositoryInMemory(), missionRepo);
    }

    @AfterEach
    void restaurerEntree() {
        System.setIn(originalIn);
    }

    private void saisie(String... lignes) {
        System.setIn(new ByteArrayInputStream((String.join("\n", lignes) + "\n").getBytes()));
    }

    // X-wing (id 12, capacité 0 => équipage de 1), planète Tatooine (id 1), Luke (id 1)
    private void saisieMissionValide(String nom) {
        saisie(nom, "1", "12", "1");
    }

    // Une mission valide est créée et enregistrée avec ses bonnes données
    @Test
    void creerMission_valide_ajouteLaMission() {
        saisieMissionValide("Raid sur Tatooine");

        UUID id = service.creerMission().id();

        Mission mission = service.findById(id);
        assertEquals("Raid sur Tatooine", mission.nom());
        assertEquals("Tatooine", mission.planetecible().nom());
        assertEquals("X-wing", mission.vaisseau().nom());
        assertEquals(1, mission.equipage().size());
        assertEquals("Luke Skywalker", mission.equipage().get(0).nom());
    }

    // Chercher une mission par un id existant retourne cette mission
    @Test
    void missionFindById_existante_retourneLaMission() {
        saisieMissionValide("Reconnaissance");
        UUID id = service.creerMission().id();

        assertEquals(id, service.findById(id).id());
    }

    // Deux missions créées à la suite reçoivent des ids différents
    @Test
    void creerMission_idsUniques() {
        saisieMissionValide("Première");
        UUID premier = service.creerMission().id();

        // Autre vaisseau (Millennium Falcon, équipage de 7)
        saisie("Seconde", "2", "10", "1", "5", "9", "13", "14", "18", "25");
        UUID second = service.creerMission().id();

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
        saisie("", "1", "12", "1");

        assertThrows(IllegalArgumentException.class, () -> service.creerMission());
        assertTrue(missionRepo.findAll().isEmpty());
    }

    // Une mission sur une planète inconnue est refusée et n'est pas enregistrée
    @Test
    void creerMission_planeteInconnue_estRefusee() {
        saisie("Mission", "99", "12", "1");

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.creerMission());
        assertTrue(e.getMessage().contains("planète"));
        assertTrue(missionRepo.findAll().isEmpty());
    }

    // Une mission avec un vaisseau inconnu est refusée
    @Test
    void creerMission_vaisseauInconnu_estRefusee() {
        saisie("Mission", "1", "999", "1");

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.creerMission());
        assertTrue(e.getMessage().contains("vaisseau"));
    }

    // Une mission en double avec un vaisseau déjà utilisé est refusée
    @Test
    void creerMission_vaisseauDejaUtilise_estRefusee() {
        saisieMissionValide("Première mission");
        service.creerMission();

        // Même vaisseau (X-wing) pour une seconde mission
        saisie("Seconde mission", "2", "12", "5");

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.creerMission());
        assertTrue(e.getMessage().contains("déjà utilisé"));
        assertEquals(1, missionRepo.findAll().size());
    }
}
