package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.exception.RessourceIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.StatutEnum;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Actif seulement si "stockage.type: fichier" dans application.yml.
@Repository
@ConditionalOnProperty(name = "stockage.type", havingValue = "fichier")
public class MissionRepositoryFichier implements MissionRepository {

    // Enveloppe du fichier JSON : { "missions": [ ... ] }
    record Missions(List<Mission> missions) {}

    // Exception levée quand le fichier ne peut pas être lu ou écrit
    public static class StockageException extends RuntimeException {
        public StockageException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    // Attribut du chemin du fichier (valeur de stockage.chemin : data/missions.json)
    private final Path chemin;
    private final JsonMapper mapper;

    public MissionRepositoryFichier(@Value("${stockage.chemin}") Path fichier, JsonMapper mapper) {
        this.chemin = fichier;
        this.mapper = mapper;
    }

    @Override
    public List<Mission> findAll() {
        return lire();
    }

    @Override
    public Optional<Mission> findById(UUID id) {
        return lire().stream().filter(m -> m.getId().equals(id)).findFirst();
    }

    @Override
    public Mission addMission(Mission mission) {
        List<Mission> missions = lire();
        missions.add(mission);
        ecrire(missions);
        return mission;
    }

    @Override
    public Mission updateMission(Mission mission) {
        List<Mission> missions = lire();
        for (int i = 0; i < missions.size(); i++) {
            if (missions.get(i).getId().equals(mission.getId())) {
                missions.set(i, mission);
                ecrire(missions);
                return mission;
            }
        }
        throw new RessourceIntrouvableException("Mission introuvable : " + mission.getId());
    }

    @Override
    public boolean vaisseauDejaUtilise(Vaisseau vaisseau) {
        return lire().stream().anyMatch(m ->
                m.getVaisseau().id() == vaisseau.id() && m.getStatutEnum() != StatutEnum.TERMINEE
        );
    }

    // Le dossier est créé s'il n'y a rien dans le chemin
    private void creerDossier() {
        // Cherche le chemin : si le fichier existe, son dossier existe aussi
        if (Files.exists(chemin)) {
            return;
        }
        try {
            Files.createDirectories(chemin.toAbsolutePath().getParent());
        } catch (IOException e) {
            throw new StockageException("Impossible de créer le dossier " + chemin, e);
        }
    }

    // Le fichier est créé (avec une liste vide) s'il n'existe pas encore
    private void creerFichier() {
        creerDossier();
        if (!Files.exists(chemin)) {
            ecrire(new ArrayList<>());
        }
    }

    // Lit le fichier et renvoie une liste modifiable des missions
    private List<Mission> lire() {
        creerFichier();
        try {
            Missions lue = mapper.readValue(chemin, Missions.class);
            if (lue == null || lue.missions() == null) {
                return new ArrayList<>();
            }
            return new ArrayList<>(lue.missions());
        } catch (JacksonException e) {
            throw new StockageException("Lecture Impossible : " + chemin, e);
        }
    }

    // Écrit (écrase) le fichier avec la liste complète des missions
    private void ecrire(List<Mission> missions) {
        creerFichier();
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(chemin, new Missions(missions));
        } catch (JacksonException e) {
            throw new StockageException("Écriture Impossible : " + chemin, e);
        }
    }

}
