package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.repository.*;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.List;
import java.util.UUID;


// Mission(UUID id, String nom, Planete planetecible, Vaisseau vaisseau, List<Personnage> equipage)
@Service
public class MissionService {
    //Appel des Repositories
    private final PlaneteRepository planeterepo;
    private final VaisseauRepository vaisseaurepo;
    private final PersonnageRepository personnagerepo;
    private final MissionRepository missionRepo;

    public MissionService(PlaneteRepository planeterepo, VaisseauRepository vaisseaurepo,
                          PersonnageRepository personnagerepo, MissionRepository missionRepo) {
        this.planeterepo = planeterepo;
        this.vaisseaurepo = vaisseaurepo;
        this.personnagerepo = personnagerepo;
        this.missionRepo = missionRepo;
    }

    // Service pour créer des missions
    public Mission creerMission() {
        Scanner scanner = new Scanner(System.in);

        // Nom de la mission
        System.out.println("Donne moi un nom de mission");
        String nom = scanner.nextLine();

        // La planète a choisir
        System.out.println("Entrer l'id de la planète de 1 à 4 : ");
        int id_planete = scanner.nextInt();
        Planete planetecible = planeterepo.findById(id_planete)
                .orElseThrow(() -> new IllegalArgumentException("Mission refusée, la planète est introuvable : " + id_planete));
        //System.out.println(planetecible);

        // Le vaisseau à choisir
        System.out.println("Entrer l'id du vaisseau  : ");
        int id_vaisseau = scanner.nextInt();
        Vaisseau vaisseau = vaisseaurepo.findById(id_vaisseau)
                .orElseThrow(() -> new IllegalArgumentException("Mission refusée, le vaisseau est introuvable : " + id_vaisseau));
        //System.out.println(vaisseau);

        //rechercher si le vaisseau est déja utilisé
        if(missionRepo.vaisseauDejaUtilise(vaisseau)) throw new IllegalArgumentException("Mission refusée, le vaisseau est déjà utilisé pour une autre mission.");

        int tailleEquipe = vaisseau.capacitePassagers() + 1;
        List<Personnage> equipage = new ArrayList<>();

        // L'équipage à définir
        for(int i = 1; i <= tailleEquipe; i++) {

            // Définir un personnage
            System.out.println("Entrer l'id du personnage  : ");
            int id_personnage = scanner.nextInt();
            Personnage personnage = personnagerepo.findById(id_personnage)
                    .orElseThrow(() -> new IllegalArgumentException("Personnage introuvable : " + id_personnage));
            //System.out.println(personnage);
            equipage.add(personnage);
        }

        Mission mission = new Mission(UUID.randomUUID(), nom, planetecible, vaisseau, equipage);
        System.out.println(mission);
        return missionRepo.addMission(mission);
    }

    public List<Mission> findAll() {
        return missionRepo.findAll();
    }

    // Trouver une mission par id
    public Mission findById(UUID id) {
        return missionRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Mission introuvable : " + id));
    }
}

