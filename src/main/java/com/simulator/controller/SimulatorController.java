package com.simulator.controller;

import com.simulator.dto.MarketEventRequest;
import com.simulator.dto.SimulatorStatusDto;
import com.simulator.dto.StockPriceDto;
import com.simulator.service.MarketSimulatorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/simulator")
@Tag(name = "Market Simulator", description = "Owner/Admin endpoints to control simulated stock prices and Kafka publishing")
public class SimulatorController {

    private final MarketSimulatorService simulatorService;

    public SimulatorController(MarketSimulatorService simulatorService) {
        this.simulatorService = simulatorService;
    }

    @GetMapping("/status")
    @Operation(summary = "Get simulator status", description = "Returns auto-simulation state, tracked stocks count, and Kafka topic info")
    public ResponseEntity<SimulatorStatusDto> getStatus() {
        return ResponseEntity.ok(simulatorService.getStatus());
    }

    @GetMapping("/prices")
    @Operation(summary = "Get all simulated stock prices", description = "Returns current simulated prices for all NSE stocks")
    public ResponseEntity<List<StockPriceDto>> getAllPrices() {
        return ResponseEntity.ok(simulatorService.getAllPrices());
    }

    @PutMapping("/prices/{symbol}")
    @Operation(summary = "Set stock price manually", description = "Owner override: sets a stock's price and publishes the update to Kafka")
    public ResponseEntity<StockPriceDto> setStockPrice(
            @PathVariable String symbol,
            @RequestParam BigDecimal price) {
        return ResponseEntity.ok(simulatorService.setStockPrice(symbol, price));
    }

    @PostMapping("/events")
    @Operation(summary = "Trigger market-wide event", description = "Applies a Bull Rally, Bear Dip, Market Crash, Recovery, or Custom % move across all stocks and publishes to Kafka")
    public ResponseEntity<Map<String, Object>> triggerMarketEvent(@Valid @RequestBody MarketEventRequest request) {
        List<StockPriceDto> updated = simulatorService.triggerMarketEvent(request);
        return ResponseEntity.ok(Map.of(
                "event", request.getEventType(),
                "reason", request.getReason(),
                "updatedCount", updated.size()
        ));
    }

    @PostMapping("/tick")
    @Operation(summary = "Trigger one manual simulation tick", description = "Immediately fluctuates all stock prices once and publishes to Kafka")
    public ResponseEntity<Map<String, Object>> manualTick() {
        List<StockPriceDto> updated = simulatorService.tickAllStocks();
        return ResponseEntity.ok(Map.of("publishedCount", updated.size()));
    }

    @PatchMapping("/auto")
    @Operation(summary = "Pause or resume auto-simulation", description = "Enable or disable the scheduled 5-second price fluctuation")
    public ResponseEntity<Map<String, Object>> toggleAuto(@RequestParam boolean enabled) {
        boolean state = simulatorService.setAutoSimulation(enabled);
        return ResponseEntity.ok(Map.of("autoSimulationEnabled", state));
    }
}
