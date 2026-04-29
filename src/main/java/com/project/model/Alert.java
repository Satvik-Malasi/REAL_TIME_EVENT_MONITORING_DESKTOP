package com.project.model;

public class Alert {
    public enum Severity { 
    	INFO, WARNING, CRITICAL }

    private final String symbol;
    private final String message;
    private final Severity severity;
    private final long timestamp;
    private final double percentageChange;

    public Alert(String symbol, String message, Severity severity, double percentageChange) {
        this.symbol = symbol;
        this.message = message;
        this.severity = severity;
        this.timestamp = System.currentTimeMillis();
        this.percentageChange = percentageChange;
    }

    public String getSymbol()        
    { 
    	return symbol;
    }
    public String getMessage()          
    {
    	return message; 
    }
    public Severity getSeverity()       
    {
    	return severity; 
    }
    public long getTimestamp()
    { 
    	return timestamp; 
    }
    public double getPercentageChange()
    {
    	return percentageChange; 
    }

    @Override
    public String toString() {
        return String.format("[%s] %s", severity, message);
    }
}
