package com.simulator.service;

import com.simulator.entity.ScenarioType;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Applies scenario-driven price/value mutations (Section 4.3 & 5 of technical documentation).
 */
@Component
public class ScenarioEngine {

    public double applyScenario(double currentValue, ScenarioType scenario, long tickCount) {
        if (scenario == null) {
            scenario = ScenarioType.NORMAL;
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double nextValue;
        switch (scenario) {
            case GRADUAL_INCREASE:
                nextValue = currentValue * (1.0 + random.nextDouble(0.002, 0.01));
                break;
            case GRADUAL_DECREASE:
                nextValue = currentValue * (1.0 - random.nextDouble(0.002, 0.01));
                break;
            case SUDDEN_SPIKE:
                nextValue = (tickCount % 5 == 0)
                        ? currentValue * (1.0 + random.nextDouble(0.04, 0.09))
                        : currentValue * (1.0 + random.nextDouble(-0.005, 0.008));
                break;
            case SUDDEN_DROP:
                nextValue = (tickCount % 5 == 0)
                        ? currentValue * (1.0 - random.nextDouble(0.04, 0.09))
                        : currentValue * (1.0 + random.nextDouble(-0.008, 0.005));
                break;
            case CUSTOM:
                nextValue = currentValue * (1.0 + random.nextDouble(-0.025, 0.025));
                break;
            case NORMAL:
            default:
                nextValue = currentValue * (1.0 + random.nextDouble(-0.006, 0.006));
                break;
        }
        return Math.max(1.0, Math.round(nextValue * 100.0) / 100.0);
    }

    public boolean shouldEmit(ScenarioType scenario, long tickCount) {
        if (scenario == ScenarioType.DATA_INTERRUPTION) {
            // Simulate intermittent data loss: skip 2 out of every 5 ticks
            return tickCount % 5 != 2 && tickCount % 5 != 3;
        }
        return true;
    }
}
