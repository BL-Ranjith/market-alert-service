package com.simulator.service.impl;

import com.simulator.entity.SimulationProfile;
import com.simulator.repository.SimulationProfileRepository;
import com.simulator.service.SimulationProfileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SimulationProfileServiceImpl implements SimulationProfileService {

    private final SimulationProfileRepository profileRepository;

    public SimulationProfileServiceImpl(SimulationProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Override
    public SimulationProfile createProfile(SimulationProfile profile) {
        if (profile.getName() == null || profile.getName().isBlank()) {
            throw new IllegalArgumentException("Profile name is required");
        }
        profileRepository.findByName(profile.getName()).ifPresent(existing -> {
            throw new IllegalArgumentException("Simulation profile already exists: " + profile.getName());
        });
        if (profile.getIntervalMs() == null || profile.getIntervalMs() < 200) {
            profile.setIntervalMs(2000L);
        }
        if (profile.getGeneratorType() == null || profile.getGeneratorType().isBlank()) {
            profile.setGeneratorType("STOCK_PRICE");
        }
        return profileRepository.save(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SimulationProfile> getAllProfiles() {
        return profileRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public SimulationProfile getProfileById(Long profileId) {
        return profileRepository.findById(profileId)
                .orElseThrow(() -> new IllegalArgumentException("Simulation profile not found with id: " + profileId));
    }
}
