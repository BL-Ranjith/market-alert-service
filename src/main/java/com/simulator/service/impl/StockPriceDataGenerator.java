package com.simulator.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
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
public class StockPriceDataGenerator implements DataGenerator {

    private final ScenarioEngine scenarioEngine;
    private final ObjectMapper objectMapper;
    private final Map<Long, Double> lastPriceByRunId = new ConcurrentHashMap<>();

    public StockPriceDataGenerator(ScenarioEngine scenarioEngine, ObjectMapper objectMapper) {
        this.scenarioEngine = scenarioEngine;
        this.objectMapper = objectMapper;
    }

    @Override
    public String getGeneratorType() {
        return "STOCK_PRICE";
    }

    @Override
    public Map<String, Object> generatePayload(IotDevice device, SimulationProfile profile, SimulationRun run, long tickCount) {
        String symbol = "RELIANCE";
        String currency = "INR";
        double initialPrice = 1500.0;

        if (profile.getConfigurationJson() != null && !profile.getConfigurationJson().isBlank()) {
            try {
                Map<String, Object> cfg = objectMapper.readValue(profile.getConfigurationJson(), new TypeReference<>() {});
                if (cfg.get("symbol") != null) {
                    symbol = cfg.get("symbol").toString();
                }
                if (cfg.get("currency") != null) {
                    currency = cfg.get("currency").toString();
                }
                if (cfg.get("initialPrice") instanceof Number num) {
                    initialPrice = num.doubleValue();
                }
            } catch (Exception ignored) {
                // Fallback to defaults if configurationJson is not valid JSON
            }
        }

        double current = lastPriceByRunId.getOrDefault(run.getId(), initialPrice);
        double next = scenarioEngine.applyScenario(current, run.getScenario(), tickCount);
        lastPriceByRunId.put(run.getId(), next);

        Map<String, Object> payload = new HashMap<>();
        payload.put("symbol", symbol);
        payload.put("price", next);
        payload.put("currency", currency);
        return payload;
    }
}
