package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;
import com.supdevinci.rebelalliancemissionplanner.exception.RessourceIntrouvableException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlaneteService {
    private final PlaneteRepository planeteRepository;

    public PlaneteService(PlaneteRepository planeteRepository) {
        this.planeteRepository = planeteRepository;
    }

    public List<Planete> findAll() {
        return planeteRepository.findAll();
    }

    public Planete findById(int id) {
        return planeteRepository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Planète introuvable : " + id));
    }

}
