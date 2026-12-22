package com.simulator.repository;

import com.simulator.entity.SimulationProfile;

import java.util.List;
import java.util.Optional;

public interface SimulationProfileRepository {
    SimulationProfile save(SimulationProfile profile);
    Optional<SimulationProfile> findById(Long id);
    Optional<SimulationProfile> findByName(String name);
    List<SimulationProfile> findAll();
}
