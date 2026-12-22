package com.simulator.repository;

import com.simulator.entity.SimulationRun;
import com.simulator.entity.SimulationRunStatus;

import java.util.List;
import java.util.Optional;

public interface SimulationRunRepository {
    SimulationRun save(SimulationRun run);
    Optional<SimulationRun> findById(Long id);
    List<SimulationRun> findAll();
    List<SimulationRun> findByStatus(SimulationRunStatus status);
}
