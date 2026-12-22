package com.simulator.service;

import com.simulator.dto.MarketEventRequest;
import com.simulator.dto.StockPriceDto;
import com.simulator.kafka.MarketPriceProducer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;

class MarketSimulatorServiceTest {

    private MarketPriceProducer producer;
    private MarketSimulatorService service;

    @BeforeEach
    void setUp() {
        producer = Mockito.mock(MarketPriceProducer.class);
        service = new MarketSimulatorService(producer, true, "stock-price-updates", 1.5);
    }

    @Test
    void shouldSeedInitialStocks() {
        List<StockPriceDto> prices = service.getAllPrices();
        assertTrue(prices.size() >= 25);
        assertEquals("stock-price-updates", service.getStatus().getKafkaTopic());
    }

    @Test
    void shouldSetStockPriceAndPublishToKafka() {
        StockPriceDto updated = service.setStockPrice("RELIANCE", BigDecimal.valueOf(1500.00));
        assertEquals(new BigDecimal("1500.00"), updated.getPrice());
        verify(producer).publish(any(StockPriceDto.class));
    }

    @Test
    void shouldRejectInvalidStockOrPrice() {
        assertThrows(IllegalArgumentException.class, () -> service.setStockPrice("RELIANCE", BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> service.setStockPrice("UNKNOWN_XYZ", BigDecimal.TEN));
    }

    @Test
    void shouldTriggerMarketCrashEvent() {
        MarketEventRequest req = new MarketEventRequest();
        req.setEventType(MarketEventRequest.EventType.MARKET_CRASH);
        req.setReason("Test crash");

        List<StockPriceDto> updated = service.triggerMarketEvent(req);
        assertFalse(updated.isEmpty());
        verify(producer).publishAll(anyList());
    }

    @Test
    void shouldToggleAutoSimulation() {
        assertFalse(service.setAutoSimulation(false));
        assertFalse(service.getStatus().isAutoSimulationEnabled());
        assertTrue(service.setAutoSimulation(true));
        assertTrue(service.getStatus().isAutoSimulationEnabled());
    }
}
