package com.supdevinci.rebelalliancemissionplanner;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RebelAllianceMissionPlannerApplication {

    public static void main(String[] args) {
        SpringApplication.run(RebelAllianceMissionPlannerApplication.class, args);
        MissionService.CreerMission(1);
    }
}