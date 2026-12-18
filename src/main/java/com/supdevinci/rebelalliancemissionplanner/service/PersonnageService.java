package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;
import com.supdevinci.rebelalliancemissionplanner.exception.RessourceIntrouvableException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PersonnageService {
    private final PersonnageRepository personnageRepository;

    public PersonnageService(PersonnageRepository personnageRepository) {
        this.personnageRepository = personnageRepository;
    }

    public List<Personnage> findAll() {
        return personnageRepository.findAll().stream().toList();
    }

    public Personnage findById(int id) {
        return personnageRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Personnage introuvable : " + id));
    }

}
