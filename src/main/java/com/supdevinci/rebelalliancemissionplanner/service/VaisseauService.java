package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;
import com.supdevinci.rebelalliancemissionplanner.exception.RessourceIntrouvableException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VaisseauService {
    private final VaisseauRepository vaisseauRepository;

    public VaisseauService(VaisseauRepository vaisseauRepository) {
        this.vaisseauRepository = vaisseauRepository;
    }

    public List<Vaisseau> findAll() {
        return vaisseauRepository.findAll();
    }

    public Vaisseau findById(int id) {
        return vaisseauRepository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Vaisseau introuvable : " + id));
    }

}
