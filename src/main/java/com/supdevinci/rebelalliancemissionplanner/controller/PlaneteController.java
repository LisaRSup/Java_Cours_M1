package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.dto.PlaneteDTO;
import com.supdevinci.rebelalliancemissionplanner.service.PlaneteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/planetes")
public class PlaneteController {

    private final PlaneteService planeteService;

    public PlaneteController(PlaneteService planeteService) {
        this.planeteService = planeteService;
    }

    @GetMapping
    public List<PlaneteDTO> getPlanete() {
        return planeteService.findAll().stream().map(PlaneteDTO::fromModel).toList();
    }

    @GetMapping("/{id}")
    public PlaneteDTO getPlaneteById(@PathVariable int id) {
        return PlaneteDTO.fromModel(planeteService.findById(id));
    }
}
