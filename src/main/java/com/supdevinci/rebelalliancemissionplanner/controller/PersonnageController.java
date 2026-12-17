package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.dto.MissionDTO;
import com.supdevinci.rebelalliancemissionplanner.dto.PersonnageDTO;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.service.PersonnageService;
import com.supdevinci.rebelalliancemissionplanner.service.VaisseauService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/personnages")
public class PersonnageController {

    private static final Logger LOG = LoggerFactory.getLogger(PersonnageController.class);
    private final PersonnageService personnageService;

    public PersonnageController(PersonnageService personnageService) {
        this.personnageService = personnageService;
    }

    @GetMapping
    public List<PersonnageDTO> getPersonnages() {
        List<PersonnageDTO> personnages = personnageService.findAll();
        LOG.info("{} : Personnages Trouvés", personnages.size());
        return personnageService.findAll();
    }

    @GetMapping("/{id}")
    public PersonnageDTO getPersonnageById(@PathVariable int id) {
        PersonnageDTO personnage = personnageService.findById(id);
        LOG.info("Le personnage {} a été trouvé", personnage.nom());
        return personnageService.findById(id);
    }
}
