package com.simulator.controller;

import com.simulator.entity.ScenarioType;
import com.simulator.entity.SimulationRun;
import com.simulator.service.SimulationRunService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/simulation-runs")
public class SimulationRunController {

    private final SimulationRunService runService;

    public SimulationRunController(SimulationRunService runService) {
        this.runService = runService;
    }

    @PostMapping
    public ResponseEntity<SimulationRun> startRun(@RequestBody Map<String, Object> body) {
        Long deviceId = Long.valueOf(body.get("deviceId").toString());
        Long profileId = Long.valueOf(body.get("profileId").toString());
        ScenarioType scenario = body.get("scenario") != null
                ? ScenarioType.valueOf(body.get("scenario").toString().toUpperCase())
                : ScenarioType.NORMAL;
        return ResponseEntity.ok(runService.startRun(deviceId, profileId, scenario));
    }

    @GetMapping
    public ResponseEntity<List<SimulationRun>> getAllRuns() {
        return ResponseEntity.ok(runService.getAllRuns());
    }

    @GetMapping("/{runId}")
    public ResponseEntity<SimulationRun> getRun(@PathVariable Long runId) {
        return ResponseEntity.ok(runService.getRunById(runId));
    }

    @PostMapping("/{runId}/pause")
    public ResponseEntity<SimulationRun> pauseRun(@PathVariable Long runId) {
        return ResponseEntity.ok(runService.pauseRun(runId));
    }

    @PostMapping("/{runId}/resume")
    public ResponseEntity<SimulationRun> resumeRun(@PathVariable Long runId) {
        return ResponseEntity.ok(runService.resumeRun(runId));
    }

    @PostMapping("/{runId}/stop")
    public ResponseEntity<SimulationRun> stopRun(@PathVariable Long runId) {
        return ResponseEntity.ok(runService.stopRun(runId));
    }
}
