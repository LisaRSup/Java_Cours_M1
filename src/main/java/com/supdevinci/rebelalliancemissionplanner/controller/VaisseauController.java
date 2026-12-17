package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.service.PlaneteService;
import com.supdevinci.rebelalliancemissionplanner.service.VaisseauService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/vaisseaux")
public class VaisseauController {

    private final VaisseauService vaisseauService;

    public VaisseauController(VaisseauService vaisseauService) {
        this.vaisseauService = vaisseauService;
    }

    @GetMapping
    public List<Vaisseau> getVaisseau() {
        return vaisseauService.findAll();
    }

    @GetMapping("/{id}")
    public Vaisseau getVaisseauById(@PathVariable int id) {
        return vaisseauService.findById(id);
    }
}
