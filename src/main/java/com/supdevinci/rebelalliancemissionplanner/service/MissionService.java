package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepositoryInMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Scanner;
import java.util.List;


// Mission(int id, String nom, Planete planetecible, Vaisseau vaisseau, List<Personnage> equipage)
@Service
public class MissionService {
    // Service pour créer des missions
    public static Mission CreerMission(int id) {
        Scanner scanner = new Scanner(System.in);
        //Appel des Repositories
        PlaneteRepositoryInMemory planeterepo = new PlaneteRepositoryInMemory();
        VaisseauRepositoryInMemory vaisseaurepo = new VaisseauRepositoryInMemory();

        // Nom de la mission
        System.out.println("Donne moi un nom de mission");
        String nom = scanner.nextLine();

        // La planète a choisir
        System.out.println("Entrer l'id de la planète de 1 à 4 : ");
        int id_planete = scanner.nextInt();
        Planete planetecible = planeterepo.findById(id_planete)
                .orElseThrow(() -> new IllegalArgumentException("Planète introuvable : " + id_planete));
        System.out.println(planetecible);

        // Le vaisseau à choisir
        System.out.println("Entrer l'id du vaisseau  : ");
        int id_vaisseau = scanner.nextInt();
        Vaisseau vaisseau = vaisseaurepo.findById(id_vaisseau)
                .orElseThrow(() -> new IllegalArgumentException("Vaisseau introuvable : " + id_vaisseau));
        System.out.println(vaisseau);

        return new Mission(id, nom, planetecible, vaisseau, new ArrayList<>());
    }

    // Trouver toutes les missions



    // Trouver une mission par id

    }
