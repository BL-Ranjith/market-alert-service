package com.simulator.controller;

import com.simulator.entity.SimulationProfile;
import com.simulator.service.SimulationProfileService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/simulation-profiles")
public class SimulationProfileController {

    private final SimulationProfileService profileService;

    public SimulationProfileController(SimulationProfileService profileService) {
        this.profileService = profileService;
    }

    @PostMapping
    public ResponseEntity<SimulationProfile> createProfile(@RequestBody SimulationProfile profile) {
        return ResponseEntity.ok(profileService.createProfile(profile));
    }

    @GetMapping
    public ResponseEntity<List<SimulationProfile>> getAllProfiles() {
        return ResponseEntity.ok(profileService.getAllProfiles());
    }
}
