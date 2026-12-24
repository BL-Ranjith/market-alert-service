package com.simulator.service;

import com.simulator.entity.SimulationProfile;

import java.util.List;

public interface SimulationProfileService {
    SimulationProfile createProfile(SimulationProfile profile);
    List<SimulationProfile> getAllProfiles();
    SimulationProfile getProfileById(Long profileId);
}
