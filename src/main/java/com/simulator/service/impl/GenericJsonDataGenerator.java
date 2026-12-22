package com.simulator.service.impl;

import com.simulator.entity.IotDevice;
import com.simulator.entity.SimulationProfile;
import com.simulator.entity.SimulationRun;
import com.simulator.service.DataGenerator;
import com.simulator.service.ScenarioEngine;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class GenericJsonDataGenerator implements DataGenerator {

    private final ScenarioEngine scenarioEngine;
    private final Map<Long, Double> lastValueByRunId = new ConcurrentHashMap<>();

    public GenericJsonDataGenerator(ScenarioEngine scenarioEngine) {
        this.scenarioEngine = scenarioEngine;
    }

    @Override
    public String getGeneratorType() {
        return "GENERIC_JSON";
    }

    @Override
    public Map<String, Object> generatePayload(IotDevice device, SimulationProfile profile, SimulationRun run, long tickCount) {
        double current = lastValueByRunId.getOrDefault(run.getId(), 100.0);
        double next = scenarioEngine.applyScenario(current, run.getScenario(), tickCount);
        lastValueByRunId.put(run.getId(), next);

        Map<String, Object> payload = new HashMap<>();
        payload.put("deviceCode", device.getDeviceCode());
        payload.put("metric", profile.getEventType());
        payload.put("value", next);
        payload.put("tick", tickCount);
        return payload;
    }
}
