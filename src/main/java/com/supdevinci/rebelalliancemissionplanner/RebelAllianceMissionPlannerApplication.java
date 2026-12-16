package com.supdevinci.rebelalliancemissionplanner;

import com.supdevinci.rebelalliancemissionplanner.service.MissionService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RebelAllianceMissionPlannerApplication {

     static void main(String[] args) {
        SpringApplication.run(RebelAllianceMissionPlannerApplication.class, args);
        MissionService.CreerMission(1);
        System.out.println(MissionService.missionFindById(1));
    }
}