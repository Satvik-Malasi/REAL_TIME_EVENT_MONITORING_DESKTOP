package com.project.model;

public class Event {
    private String symbol;
    private double price;
    private int volume;
    private long timeStamp;
    private String type; // BUY, SELL, NEUTRAL

    public Event(String symbol, double price, int volume, String type) {
        this.symbol = symbol;
        this.price = price;
        this.volume = volume;
        this.timeStamp = System.currentTimeMillis();
        this.type = type;
    }

    public String getSymbol()    { return symbol; }
    public double getPrice()     { return price; }
    public int getVolume()       { return volume; }
    public long getTimeStamp()   { return timeStamp; }
    public String getType()      { return type; }

    @Override
    public String toString() {
        return String.format("[%s] Symbol=%-10s Price=%8.2f Volume=%5d", type, symbol, price, volume);
    }
}
