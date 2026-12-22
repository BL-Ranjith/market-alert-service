package com.simulator.dto;

import java.time.Instant;
import java.util.Map;

/**
 * Standard IoT Simulator Kafka event envelope (Section 6.1 of technical documentation).
 */
public class IoTSimulatorEvent {

    private String eventId;
    private String deviceId;
    private String deviceType;
    private String eventType;
    private String source = "IOT_SIMULATOR";
    private Instant occurredAt;
    private Map<String, Object> payload;
    private SimulationMetadata simulation;

    public static class SimulationMetadata {
        private String runId;
        private String scenario;

        public SimulationMetadata() {}

        public SimulationMetadata(String runId, String scenario) {
            this.runId = runId;
            this.scenario = scenario;
        }

        public String getRunId() { return runId; }
        public void setRunId(String runId) { this.runId = runId; }

        public String getScenario() { return scenario; }
        public void setScenario(String scenario) { this.scenario = scenario; }
    }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }

    public String getDeviceType() { return deviceType; }
    public void setDeviceType(String deviceType) { this.deviceType = deviceType; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public Instant getOccurredAt() { return occurredAt; }
    public void setOccurredAt(Instant occurredAt) { this.occurredAt = occurredAt; }

    public Map<String, Object> getPayload() { return payload; }
    public void setPayload(Map<String, Object> payload) { this.payload = payload; }

    public SimulationMetadata getSimulation() { return simulation; }
    public void setSimulation(SimulationMetadata simulation) { this.simulation = simulation; }
}
