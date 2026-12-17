package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlaneteService {
    private final PlaneteRepository planeterepo;

    public PlaneteService(PlaneteRepository planeterepo) {
        this.planeterepo = planeterepo;
    }

    public List<Planete> findAll() {
        return planeterepo.findAll();
    }

    public Planete findById(int id) {
        return planeterepo.findById(id).orElseThrow();
    }

}
