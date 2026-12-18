package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.dto.VaisseauDTO;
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
    public List<VaisseauDTO> getVaisseau() {
        return vaisseauService.findAll().stream().map(VaisseauDTO::fromModel).toList();
    }

    @GetMapping("/{id}")
    public VaisseauDTO getVaisseauById(@PathVariable int id) {
        return VaisseauDTO.fromModel(vaisseauService.findById(id));
    }
}
