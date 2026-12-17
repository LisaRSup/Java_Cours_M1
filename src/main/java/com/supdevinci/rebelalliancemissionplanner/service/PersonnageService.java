package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.dto.PersonnageDTO;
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

    public List<PersonnageDTO> findAll() {
        return personnageRepository.findAll().stream().map(PersonnageDTO::fromModel).toList();
    }

    public PersonnageDTO findById(int id) {
        return personnageRepository.findById(id)
                .map(PersonnageDTO::fromModel)
                .orElseThrow(() -> new RessourceIntrouvableException("Personnage introuvable : " + id));
    }

}
