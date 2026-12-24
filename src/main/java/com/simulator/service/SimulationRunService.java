package com.simulator.service;

import com.simulator.entity.ScenarioType;
import com.simulator.entity.SimulationRun;

import java.util.List;

public interface SimulationRunService {
    SimulationRun startRun(Long deviceId, Long profileId, ScenarioType scenario);
    SimulationRun getRunById(Long runId);
    List<SimulationRun> getAllRuns();
    SimulationRun pauseRun(Long runId);
    SimulationRun resumeRun(Long runId);
    SimulationRun stopRun(Long runId);
}
