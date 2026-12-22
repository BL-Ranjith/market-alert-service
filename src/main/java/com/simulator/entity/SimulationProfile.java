package com.simulator.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "simulation_profile")
public class SimulationProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String name;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(name = "interval_ms", nullable = false)
    private Long intervalMs = 2000L;

    @Column(name = "generator_type", nullable = false, length = 80)
    private String generatorType = "STOCK_PRICE";

    @Column(name = "configuration_json", columnDefinition = "TEXT")
    private String configurationJson;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public Long getIntervalMs() { return intervalMs; }
    public void setIntervalMs(Long intervalMs) { this.intervalMs = intervalMs; }

    public String getGeneratorType() { return generatorType; }
    public void setGeneratorType(String generatorType) { this.generatorType = generatorType; }

    public String getConfigurationJson() { return configurationJson; }
    public void setConfigurationJson(String configurationJson) { this.configurationJson = configurationJson; }
}
