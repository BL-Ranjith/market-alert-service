package com.simulator.service.impl;

import com.simulator.dto.IoTSimulatorEvent;
import com.simulator.entity.*;
import com.simulator.kafka.IoTEventProducer;
import com.simulator.repository.SimulationRunRepository;
import com.simulator.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class SimulationRunServiceImpl implements SimulationRunService {

    private static final Logger log = LoggerFactory.getLogger(SimulationRunServiceImpl.class);

    private final SimulationRunRepository runRepository;
    private final IotDeviceService deviceService;
    private final SimulationProfileService profileService;
    private final ScenarioEngine scenarioEngine;
    private final IoTEventProducer ioTEventProducer;
    private final Map<String, DataGenerator> generatorsByType;

    private final Map<Long, Long> lastEmittedAtMs = new ConcurrentHashMap<>();
    private final Map<Long, AtomicLong> tickCountByRunId = new ConcurrentHashMap<>();

    public SimulationRunServiceImpl(SimulationRunRepository runRepository,
                                    IotDeviceService deviceService,
                                    SimulationProfileService profileService,
                                    ScenarioEngine scenarioEngine,
                                    IoTEventProducer ioTEventProducer,
                                    List<DataGenerator> generators) {
        this.runRepository = runRepository;
        this.deviceService = deviceService;
        this.profileService = profileService;
        this.scenarioEngine = scenarioEngine;
        this.ioTEventProducer = ioTEventProducer;
        this.generatorsByType = generators.stream()
                .collect(Collectors.toMap(DataGenerator::getGeneratorType, Function.identity()));
    }

    @Override
    public SimulationRun startRun(Long deviceId, Long profileId, ScenarioType scenario) {
        IotDevice device = deviceService.getDeviceById(deviceId);
        if (device.getStatus() != DeviceStatus.ACTIVE) {
            throw new IllegalStateException("Device must be ACTIVE to start simulation: " + device.getDeviceCode());
        }
        profileService.getProfileById(profileId);

        SimulationRun run = new SimulationRun();
        run.setDeviceId(deviceId);
        run.setProfileId(profileId);
        run.setScenario(scenario != null ? scenario : ScenarioType.NORMAL);
        run.setStatus(SimulationRunStatus.RUNNING);
        run.setStartedAt(LocalDateTime.now());
        return runRepository.save(run);
    }

    @Override
    @Transactional(readOnly = true)
    public SimulationRun getRunById(Long runId) {
        return runRepository.findById(runId)
                .orElseThrow(() -> new IllegalArgumentException("Simulation run not found with id: " + runId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SimulationRun> getAllRuns() {
        return runRepository.findAll();
    }

    @Override
    public SimulationRun pauseRun(Long runId) {
        SimulationRun run = getRunById(runId);
        if (run.getStatus() == SimulationRunStatus.STOPPED) {
            throw new IllegalStateException("Cannot pause a STOPPED simulation run");
        }
        run.setStatus(SimulationRunStatus.PAUSED);
        return runRepository.save(run);
    }

    @Override
    public SimulationRun resumeRun(Long runId) {
        SimulationRun run = getRunById(runId);
        if (run.getStatus() == SimulationRunStatus.STOPPED) {
            throw new IllegalStateException("Cannot resume a STOPPED simulation run");
        }
        run.setStatus(SimulationRunStatus.RUNNING);
        return runRepository.save(run);
    }

    @Override
    public SimulationRun stopRun(Long runId) {
        SimulationRun run = getRunById(runId);
        run.setStatus(SimulationRunStatus.STOPPED);
        run.setStoppedAt(LocalDateTime.now());
        lastEmittedAtMs.remove(runId);
        tickCountByRunId.remove(runId);
        return runRepository.save(run);
    }

    @Scheduled(fixedRate = 500)
    @Transactional(readOnly = true)
    public void tickActiveRuns() {
        List<SimulationRun> runningRuns = runRepository.findByStatus(SimulationRunStatus.RUNNING);
        if (runningRuns.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        for (SimulationRun run : runningRuns) {
            try {
                IotDevice device = deviceService.getDeviceById(run.getDeviceId());
                if (device.getStatus() != DeviceStatus.ACTIVE) {
                    continue;
                }
                SimulationProfile profile = profileService.getProfileById(run.getProfileId());
                long intervalMs = profile.getIntervalMs() != null ? profile.getIntervalMs() : 2000L;
                long last = lastEmittedAtMs.getOrDefault(run.getId(), 0L);
                if (now - last < intervalMs) {
                    continue;
                }
                lastEmittedAtMs.put(run.getId(), now);

                long tick = tickCountByRunId
                        .computeIfAbsent(run.getId(), k -> new AtomicLong(0))
                        .incrementAndGet();

                if (!scenarioEngine.shouldEmit(run.getScenario(), tick)) {
                    log.debug("Skipping emission for run {} due to DATA_INTERRUPTION scenario", run.getId());
                    continue;
                }

                DataGenerator generator = generatorsByType.getOrDefault(
                        profile.getGeneratorType(),
                        generatorsByType.get("GENERIC_JSON")
                );

                Map<String, Object> payload = generator.generatePayload(device, profile, run, tick);

                IoTSimulatorEvent event = new IoTSimulatorEvent();
                event.setEventId("evt-" + UUID.randomUUID().toString().substring(0, 8));
                event.setDeviceId(device.getDeviceCode());
                event.setDeviceType(device.getDeviceType());
                event.setEventType(profile.getEventType());
                event.setSource("IOT_SIMULATOR");
                event.setOccurredAt(Instant.now());
                event.setPayload(payload);
                event.setSimulation(new IoTSimulatorEvent.SimulationMetadata(
                        "run-" + run.getId(),
                        run.getScenario().name()
                ));

                ioTEventProducer.publish(event);
            } catch (Exception ex) {
                log.warn("Error executing simulation run {}: {}", run.getId(), ex.getMessage());
            }
        }
    }
}
