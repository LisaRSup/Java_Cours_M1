package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VaisseauService {
    private final VaisseauRepository vaisseauRepo;

    public VaisseauService(VaisseauRepository vaisseauRepo) {
        this.vaisseauRepo = vaisseauRepo;
    }

    public List<Vaisseau> findAll() {
        return vaisseauRepo.findAll();
    }

    public Vaisseau findById(int id) {
        return vaisseauRepo.findById(id).orElseThrow();
    }

}
