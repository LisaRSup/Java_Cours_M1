package com.supdevinci.rebelalliancemissionplanner;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RebelAllianceMissionPlannerApplication {

     static void main(String[] args) {
        SpringApplication.run(RebelAllianceMissionPlannerApplication.class, args);
        Mission mission = MissionService.CreerMission();
        System.out.println(MissionService.missionFindById(mission.id()));
    }
}