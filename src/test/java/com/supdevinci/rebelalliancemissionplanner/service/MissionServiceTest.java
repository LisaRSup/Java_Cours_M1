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
import com.supdevinci.rebelalliancemissionplanner.exception.RessourceIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.MissionRefuseeException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaUtiliseException;
import com.supdevinci.rebelalliancemissionplanner.dto.MissionDTO;
import com.supdevinci.rebelalliancemissionplanner.exception.LimiteMissionsEnCoursException;
import com.supdevinci.rebelalliancemissionplanner.exception.MissionDejaTermineeException;
import com.supdevinci.rebelalliancemissionplanner.model.*;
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
    void creerMissionValide() {

        UUID id = service.creerMission(missionValide("Raid sur Tatooine")).id();

        MissionDTO mission = service.findById(id);
        assertEquals("Raid sur Tatooine", mission.nom());
        assertEquals("Tatooine", mission.planeteCible().nom());
        assertEquals("X-wing", mission.vaisseau().nom());
        assertEquals(1, mission.equipage().size());
        assertEquals("Luke Skywalker", mission.equipage().get(0).nom());
    }

    // Chercher une mission par un id existant retourne cette mission
    @Test
    void findMissionExistante() {
        UUID id = service.creerMission(missionValide("Reconnaissance")).id();

        assertEquals(id, service.findById(id).id());
    }

    // Deux missions créées à la suite reçoivent des ids différents
    @Test
    void idsUniques() {
        UUID premier = service.creerMission(missionValide("Première")).id();

        // Autre vaisseau (Millennium Falcon, équipage de 7)
        UUID second = service.creerMission(new CreerMissionDTO("Seconde", 2, 10, List.of(1, 5, 9, 13, 14, 18, 19))).id();

        assertNotEquals(premier, second);
    }

    // Chercher une mission par un id inconnu lève une RessourceIntrouvableException
    @Test
    void findMissionInexistante() {
        assertThrows(RessourceIntrouvableException.class, () -> service.findById(UUID.randomUUID()));
    }

    // Une mission avec un nom vide est refusée et n'est pas enregistrée
    @Test
    void nomVide() {

        assertThrows(IllegalArgumentException.class, () -> service.creerMission(new CreerMissionDTO("", 1, 12, List.of(1))));
        assertTrue(missionRepo.findAll().isEmpty());
    }

    // Une mission sur une planète inconnue est refusée et n'est pas enregistrée
    @Test
    void planeteInconnue() {

        RessourceIntrouvableException e = assertThrows(RessourceIntrouvableException.class,
                () -> service.creerMission(new CreerMissionDTO("Mission", 99, 12, List.of(1))));
        assertTrue(e.getMessage().contains("planète"));
        assertTrue(missionRepo.findAll().isEmpty());
    }

    // Une mission avec un vaisseau inconnu est refusée
    @Test
    void vaisseauInconnu() {

        RessourceIntrouvableException e = assertThrows(RessourceIntrouvableException.class,
                () -> service.creerMission(new CreerMissionDTO("Mission", 1, 999, List.of(1))));
        assertTrue(e.getMessage().contains("vaisseau"));
    }

    // Une mission en double avec un vaisseau déjà utilisé est refusée
    @Test
    void vaisseauDejaUtilise() {
        service.creerMission(missionValide("Première mission"));

        // Même vaisseau (X-wing) pour une seconde mission

        VaisseauDejaUtiliseException e = assertThrows(VaisseauDejaUtiliseException.class,
                () -> service.creerMission(new CreerMissionDTO("Seconde mission", 2, 12, List.of(5))));
        assertTrue(e.getMessage().contains("déjà utilisé"));
        assertEquals(1, missionRepo.findAll().size());
    }

    // Une mission avec un nom null est refusée et n'est pas enregistrée
    @Test
    void nomNull() {
        assertThrows(IllegalArgumentException.class, () -> service.creerMission(missionValide(null)));
        assertTrue(missionRepo.findAll().isEmpty());
    }

    // Un équipage null est refusé
    @Test
    void equipageNull() {
        MissionRefuseeException e = assertThrows(MissionRefuseeException.class,
                () -> service.creerMission(new CreerMissionDTO("Mission", 1, 12, null)));
        assertTrue(e.getMessage().contains("équipage"));
        assertTrue(missionRepo.findAll().isEmpty());
    }

    // Le Millennium Falcon demande 7 personnes : 6 ne suffisent pas
    @Test
    void equipageTropPetit() {
        MissionRefuseeException e = assertThrows(MissionRefuseeException.class,
                () -> service.creerMission(new CreerMissionDTO("Mission", 1, 10, List.of(1, 5, 9, 13, 14, 18))));
        assertTrue(e.getMessage().contains("7 personnage(s)"));
        assertTrue(missionRepo.findAll().isEmpty());
    }

    // Le X-wing demande 1 personne : 2 c'est trop
    @Test
    void equipageTropGrand() {
        MissionRefuseeException e = assertThrows(MissionRefuseeException.class,
                () -> service.creerMission(new CreerMissionDTO("Mission", 1, 12, List.of(1, 5))));
        assertTrue(e.getMessage().contains("1 personnage(s)"));
        assertTrue(missionRepo.findAll().isEmpty());
    }

    // Une mission avec un personnage inconnu est refusée et n'est pas enregistrée
    @Test
    void personnageInconnu() {
        RessourceIntrouvableException e = assertThrows(RessourceIntrouvableException.class,
                () -> service.creerMission(new CreerMissionDTO("Mission", 1, 10, List.of(1, 5, 9, 13, 14, 18, 999))));
        assertTrue(e.getMessage().contains("Personnage introuvable : 999"));
        assertTrue(missionRepo.findAll().isEmpty());
    }

    // R4 : un équipage sans pilote du vaisseau est refusé (Leia ne pilote pas le X-wing)
    @Test
    void equipageSansPilote() {
        MissionRefuseeException e = assertThrows(MissionRefuseeException.class,
                () -> service.creerMission(new CreerMissionDTO("Mission", 1, 12, List.of(5))));
        assertTrue(e.getMessage().contains("pilote"));
        assertTrue(missionRepo.findAll().isEmpty());
    }

    // R4 : n'importe quel pilote du vaisseau convient, pas seulement Luke (Wedge pilote le X-wing)
    @Test
    void autrePiloteDuVaisseau() {
        MissionDTO mission = service.creerMission(new CreerMissionDTO("Mission", 1, 12, List.of(18)));

        assertEquals("Wedge Antilles", mission.equipage().get(0).nom());
        assertEquals(1, missionRepo.findAll().size());
    }

    // R4 : le pilote d'un autre vaisseau ne compte pas (Chewbacca pilote le Millennium Falcon, pas le X-wing)
    @Test
    void piloteDUnAutreVaisseau() {
        MissionRefuseeException e = assertThrows(MissionRefuseeException.class,
                () -> service.creerMission(new CreerMissionDTO("Mission", 1, 12, List.of(13))));
        assertTrue(e.getMessage().contains("pilote"));
        assertTrue(missionRepo.findAll().isEmpty());
    }

    private Mission ajouterMission(StatutEnum statut) {
        return missionRepo.addMission(new Mission(UUID.randomUUID(), "Mission", new Planete(1, "Tatooine"),
                new Vaisseau(12, "X-wing", 0, null), List.of(new Personnage(1, "Luke Skywalker")), statut));
    }

    // Avec 3 missions en cours, une 4e peut démarrer
    @Test
    void quatriemeMissionEnCours() {
        for (int i = 0; i < 3; i++) ajouterMission(StatutEnum.EN_COURS);

        assertEquals(StatutEnum.EN_COURS, service.updateStatut(ajouterMission(StatutEnum.PLANIFIEE)).statutEnum());
    }

    // Avec 4 missions en cours, une 5e est refusée et reste planifiée
    @Test
    void cinquiemeMissionEnCoursRefusee() {
        for (int i = 0; i < 4; i++) ajouterMission(StatutEnum.EN_COURS);
        Mission mission = ajouterMission(StatutEnum.PLANIFIEE);

        assertThrows(LimiteMissionsEnCoursException.class, () -> service.updateStatut(mission));
        assertEquals(StatutEnum.PLANIFIEE, service.findById(mission.getId()).statutEnum());
    }

    // Terminer une mission libère une place
    @Test
    void missionTermineeLibereUnePlace() {
        Mission enCours = ajouterMission(StatutEnum.EN_COURS);
        for (int i = 0; i < 3; i++) ajouterMission(StatutEnum.EN_COURS);

        service.updateStatut(enCours);

        assertEquals(StatutEnum.EN_COURS, service.updateStatut(ajouterMission(StatutEnum.PLANIFIEE)).statutEnum());
    }

    // R5 : une mission terminée ne peut plus changer de statut, même si le client l'envoie comme planifiée
    @Test
    void missionDejaTerminee() {
        Mission terminee = ajouterMission(StatutEnum.TERMINEE);
        Mission envoyee = new Mission(terminee.getId(), terminee.getNom(), terminee.getPlaneteCible(),
                terminee.getVaisseau(), terminee.getEquipage(), StatutEnum.PLANIFIEE);

        assertThrows(MissionDejaTermineeException.class, () -> service.updateStatut(envoyee));
        assertEquals(StatutEnum.TERMINEE, service.findById(terminee.getId()).statutEnum());
    }

    // Sans aucune mission créée, la liste est vide
    @Test
    void findAllVide() {
        assertTrue(service.findAll().isEmpty());
    }

    // findAll retourne toutes les missions créées, dans l'ordre d'ajout
    @Test
    void findAllMissions() {
        MissionDTO premiere = service.creerMission(missionValide("Première"));
        MissionDTO seconde = service.creerMission(new CreerMissionDTO("Seconde", 2, 10, List.of(1, 5, 9, 13, 14, 18, 19)));

        assertEquals(List.of(premiere, seconde), service.findAll());
    }
}
