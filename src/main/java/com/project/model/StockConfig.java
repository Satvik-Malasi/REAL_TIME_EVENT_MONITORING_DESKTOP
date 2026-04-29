package com.project.model;

public class StockConfig {
    public final String symbol;
    public final String name;
    public final double basePrice;
    public final String sector;

    public StockConfig(String symbol, String name, double basePrice, String sector) {
        this.symbol = symbol;
        this.name = name;
        this.basePrice = basePrice;
        this.sector = sector;
    }
}
