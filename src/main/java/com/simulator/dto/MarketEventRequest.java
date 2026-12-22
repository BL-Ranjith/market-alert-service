package com.simulator.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class MarketEventRequest {

    public enum EventType {
        BULL_RALLY,
        BEAR_DIP,
        MARKET_CRASH,
        RECOVERY,
        CUSTOM_PERCENT
    }

    @NotNull(message = "Event type is required")
    private EventType eventType;

    private BigDecimal customPercentChange;

    @NotBlank(message = "Reason or description is optional but helpful")
    private String reason = "Simulated market event";

    public EventType getEventType() { return eventType; }
    public void setEventType(EventType eventType) { this.eventType = eventType; }

    public BigDecimal getCustomPercentChange() { return customPercentChange; }
    public void setCustomPercentChange(BigDecimal customPercentChange) { this.customPercentChange = customPercentChange; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
