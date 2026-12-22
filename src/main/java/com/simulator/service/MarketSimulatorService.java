package com.simulator.service;

import com.simulator.dto.MarketEventRequest;
import com.simulator.dto.SimulatorStatusDto;
import com.simulator.dto.StockPriceDto;
import com.simulator.kafka.MarketPriceProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class MarketSimulatorService {

    private static final Logger log = LoggerFactory.getLogger(MarketSimulatorService.class);

    private final MarketPriceProducer producer;
    private final Map<String, StockPriceDto> marketState = new ConcurrentHashMap<>();
    private final AtomicBoolean autoEnabled;
    private final AtomicLong totalPublished = new AtomicLong(0);
    private final String kafkaTopic;
    private final double maxFluctuationPercent;
    private volatile Instant lastTickAt;

    public MarketSimulatorService(
            MarketPriceProducer producer,
            @Value("${simulator.auto-enabled:true}") boolean autoEnabled,
            @Value("${simulator.kafka.topic:stock-price-updates}") String kafkaTopic,
            @Value("${simulator.max-fluctuation-percent:1.5}") double maxFluctuationPercent) {
        this.producer = producer;
        this.autoEnabled = new AtomicBoolean(autoEnabled);
        this.kafkaTopic = kafkaTopic;
        this.maxFluctuationPercent = maxFluctuationPercent;
        seedInitialStocks();
    }

    private void seedInitialStocks() {
        addSeed("RELIANCE", "Reliance Industries Ltd", 1345.00);
        addSeed("TCS", "Tata Consultancy Services Ltd", 2515.00);
        addSeed("INFY", "Infosys Ltd", 1160.00);
        addSeed("HDFCBANK", "HDFC Bank Ltd", 865.00);
        addSeed("ICICIBANK", "ICICI Bank Ltd", 1650.00);
        addSeed("SBIN", "State Bank of India", 1125.00);
        addSeed("BHARTIARTL", "Bharti Airtel Ltd", 2030.00);
        addSeed("ITC", "ITC Ltd", 305.00);
        addSeed("WIPRO", "Wipro Ltd", 202.00);
        addSeed("ADANIENT", "Adani Enterprises Ltd", 2550.00);
        addSeed("ADANIPORTS", "Adani Ports and Special Economic Zone Ltd", 1905.00);
        addSeed("AXISBANK", "Axis Bank Ltd", 1425.00);
        addSeed("ASIANPAINT", "Asian Paints Ltd", 2565.00);
        addSeed("APOLLOHOSP", "Apollo Hospitals Enterprise Ltd", 9310.00);
        addSeed("BAJAJ-AUTO", "Bajaj Auto Ltd", 10185.00);
        addSeed("BAJFINANCE", "Bajaj Finance Ltd", 1092.00);
        addSeed("BAJAJFINSV", "Bajaj Finserv Ltd", 1835.00);
        addSeed("BPCL", "Bharat Petroleum Corporation Ltd", 296.00);
        addSeed("LT", "Larsen & Toubro Ltd", 3620.00);
        addSeed("MARUTI", "Maruti Suzuki India Ltd", 12450.00);
        addSeed("SUNPHARMA", "Sun Pharmaceutical Industries Ltd", 1890.00);
        addSeed("TATAMOTORS", "Tata Motors Ltd", 980.00);
        addSeed("TATASTEEL", "Tata Steel Ltd", 158.00);
        addSeed("TITAN", "Titan Company Ltd", 3410.00);
        addSeed("ULTRACEMCO", "UltraTech Cement Ltd", 11420.00);
    }

    private void addSeed(String symbol, String company, double basePrice) {
        BigDecimal price = BigDecimal.valueOf(basePrice).setScale(2, RoundingMode.HALF_UP);
        marketState.put(symbol, new StockPriceDto(
                symbol, company, "NSE", price, price, BigDecimal.ZERO, BigDecimal.ZERO, Instant.now()
        ));
    }

    @Scheduled(fixedRateString = "${simulator.schedule.rate-ms:5000}")
    public void scheduledTick() {
        if (!autoEnabled.get()) {
            return;
        }
        tickAllStocks();
    }

    public List<StockPriceDto> tickAllStocks() {
        List<StockPriceDto> updates = new ArrayList<>();
        Instant now = Instant.now();

        for (Map.Entry<String, StockPriceDto> entry : marketState.entrySet()) {
            StockPriceDto current = entry.getValue();
            double pctDelta = ThreadLocalRandom.current().nextDouble(-maxFluctuationPercent, maxFluctuationPercent);
            StockPriceDto updated = applyPercentMove(current, BigDecimal.valueOf(pctDelta), now);
            entry.setValue(updated);
            updates.add(updated);
        }

        producer.publishAll(updates);
        totalPublished.addAndGet(updates.size());
        lastTickAt = now;
        return updates;
    }

    public StockPriceDto setStockPrice(String rawSymbol, BigDecimal newPrice) {
        if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        String symbol = rawSymbol.trim().toUpperCase();
        StockPriceDto existing = marketState.get(symbol);
        if (existing == null) {
            throw new IllegalArgumentException("Unknown stock symbol: " + symbol);
        }

        BigDecimal rounded = newPrice.setScale(2, RoundingMode.HALF_UP);
        BigDecimal prevClose = existing.getPreviousClose();
        BigDecimal priceChange = rounded.subtract(prevClose).setScale(2, RoundingMode.HALF_UP);
        BigDecimal pctChange = prevClose.compareTo(BigDecimal.ZERO) > 0
                ? priceChange.multiply(BigDecimal.valueOf(100)).divide(prevClose, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        StockPriceDto updated = new StockPriceDto(
                symbol, existing.getCompany(), existing.getExchange(),
                rounded, prevClose, priceChange, pctChange, Instant.now()
        );
        marketState.put(symbol, updated);
        producer.publish(updated);
        totalPublished.incrementAndGet();
        lastTickAt = updated.getLastUpdated();
        log.info("Owner override: {} set to {}", symbol, rounded);
        return updated;
    }

    public List<StockPriceDto> triggerMarketEvent(MarketEventRequest request) {
        BigDecimal movePct = switch (request.getEventType()) {
            case BULL_RALLY -> BigDecimal.valueOf(5.0);
            case BEAR_DIP -> BigDecimal.valueOf(-4.0);
            case MARKET_CRASH -> BigDecimal.valueOf(-12.0);
            case RECOVERY -> BigDecimal.valueOf(7.5);
            case CUSTOM_PERCENT -> {
                if (request.getCustomPercentChange() == null) {
                    throw new IllegalArgumentException("customPercentChange is required for CUSTOM_PERCENT");
                }
                yield request.getCustomPercentChange();
            }
        };

        Instant now = Instant.now();
        List<StockPriceDto> updates = new ArrayList<>();
        for (Map.Entry<String, StockPriceDto> entry : marketState.entrySet()) {
            StockPriceDto updated = applyPercentMove(entry.getValue(), movePct, now);
            entry.setValue(updated);
            updates.add(updated);
        }

        producer.publishAll(updates);
        totalPublished.addAndGet(updates.size());
        lastTickAt = now;
        log.info("Triggered market event {} ({}%) - {}", request.getEventType(), movePct, request.getReason());
        return updates;
    }

    public boolean setAutoSimulation(boolean enabled) {
        autoEnabled.set(enabled);
        log.info("Auto simulation {}", enabled ? "RESUMED" : "PAUSED");
        return autoEnabled.get();
    }

    public List<StockPriceDto> getAllPrices() {
        return marketState.values().stream()
                .sorted(Comparator.comparing(StockPriceDto::getSymbol))
                .toList();
    }

    public SimulatorStatusDto getStatus() {
        return new SimulatorStatusDto(
                autoEnabled.get(),
                marketState.size(),
                totalPublished.get(),
                kafkaTopic,
                lastTickAt
        );
    }

    private StockPriceDto applyPercentMove(StockPriceDto current, BigDecimal percentMove, Instant now) {
        BigDecimal factor = BigDecimal.ONE.add(
                percentMove.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP)
        );
        BigDecimal nextPrice = current.getPrice().multiply(factor).setScale(2, RoundingMode.HALF_UP);
        if (nextPrice.compareTo(BigDecimal.ONE) < 0) {
            nextPrice = BigDecimal.ONE.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal prevClose = current.getPreviousClose();
        BigDecimal priceChange = nextPrice.subtract(prevClose).setScale(2, RoundingMode.HALF_UP);
        BigDecimal pctChange = prevClose.compareTo(BigDecimal.ZERO) > 0
                ? priceChange.multiply(BigDecimal.valueOf(100)).divide(prevClose, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return new StockPriceDto(
                current.getSymbol(),
                current.getCompany(),
                current.getExchange(),
                nextPrice,
                prevClose,
                priceChange,
                pctChange,
                now
        );
    }
}
