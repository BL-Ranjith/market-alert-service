package com.simulator.dto;

import java.math.BigDecimal;
import java.time.Instant;

public class StockPriceDto {
    private String symbol;
    private String company;
    private String exchange;
    private BigDecimal price;
    private BigDecimal previousClose;
    private BigDecimal priceChange;
    private BigDecimal change;
    private Instant lastUpdated;

    public StockPriceDto() {
    }

    public StockPriceDto(String symbol, String company, String exchange, BigDecimal price,
                         BigDecimal previousClose, BigDecimal priceChange, BigDecimal change, Instant lastUpdated) {
        this.symbol = symbol;
        this.company = company;
        this.exchange = exchange != null ? exchange : "NSE";
        this.price = price;
        this.previousClose = previousClose;
        this.priceChange = priceChange;
        this.change = change;
        this.lastUpdated = lastUpdated;
    }

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getExchange() { return exchange; }
    public void setExchange(String exchange) { this.exchange = exchange; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public BigDecimal getPreviousClose() { return previousClose; }
    public void setPreviousClose(BigDecimal previousClose) { this.previousClose = previousClose; }

    public BigDecimal getPriceChange() { return priceChange; }
    public void setPriceChange(BigDecimal priceChange) { this.priceChange = priceChange; }

    public BigDecimal getChange() { return change; }
    public void setChange(BigDecimal change) { this.change = change; }

    public Instant getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Instant lastUpdated) { this.lastUpdated = lastUpdated; }
}
