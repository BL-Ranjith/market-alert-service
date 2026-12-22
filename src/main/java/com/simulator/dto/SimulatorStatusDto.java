package com.simulator.dto;

import java.time.Instant;

public class SimulatorStatusDto {
    private boolean autoSimulationEnabled;
    private int totalStocksTracked;
    private long totalUpdatesPublished;
    private String kafkaTopic;
    private Instant lastTickAt;

    public SimulatorStatusDto(boolean autoSimulationEnabled, int totalStocksTracked,
                              long totalUpdatesPublished, String kafkaTopic, Instant lastTickAt) {
        this.autoSimulationEnabled = autoSimulationEnabled;
        this.totalStocksTracked = totalStocksTracked;
        this.totalUpdatesPublished = totalUpdatesPublished;
        this.kafkaTopic = kafkaTopic;
        this.lastTickAt = lastTickAt;
    }

    public boolean isAutoSimulationEnabled() { return autoSimulationEnabled; }
    public int getTotalStocksTracked() { return totalStocksTracked; }
    public long getTotalUpdatesPublished() { return totalUpdatesPublished; }
    public String getKafkaTopic() { return kafkaTopic; }
    public Instant getLastTickAt() { return lastTickAt; }
}
