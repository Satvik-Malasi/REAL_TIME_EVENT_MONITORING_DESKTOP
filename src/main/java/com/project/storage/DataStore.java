package com.project.storage;

import com.project.model.*;
import com.project.analytics.Analytic;
import com.project.alerts.AlertEngine;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class DataStore {
   
    public static final BlockingQueue<Event> eventQueue = new LinkedBlockingQueue<>(2000);

   
    public static final Analytic analytic = new Analytic();
    public static final AlertEngine alertEngine = new AlertEngine();

   
    public static final StockConfig[] STOCKS = {
        new StockConfig("RELIANCE", "Reliance Industries", 2850.50, "Energy"),
        new StockConfig("HDFCBANK", "HDFC Bank",           1720.30, "Banking"),
        new StockConfig("TCS",      "Tata Consultancy",    3890.00, "IT"),
        new StockConfig("INFY",     "Infosys",             1580.75, "IT"),
        new StockConfig("WIPRO",    "Wipro Ltd",            480.20, "IT"),
        new StockConfig("TATAMOTORS","Tata Motors",         920.60, "Auto"),
    };

    private DataStore() {}
}
