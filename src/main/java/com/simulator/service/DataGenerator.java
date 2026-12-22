package com.simulator.service;

import com.simulator.entity.IotDevice;
import com.simulator.entity.SimulationProfile;
import com.simulator.entity.SimulationRun;

import java.util.Map;

public interface DataGenerator {
    String getGeneratorType();
    Map<String, Object> generatePayload(IotDevice device, SimulationProfile profile, SimulationRun run, long tickCount);
}
