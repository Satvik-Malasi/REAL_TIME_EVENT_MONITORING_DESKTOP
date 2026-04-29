package com.project.producer;

import com.project.model.*;
import com.project.storage.DataStore;

import java.util.Random;


public class Producer implements Runnable {

    private final double[] prices;
    private final double[] trends;    
    private final int[]    trendSteps;
    private final Random   random = new Random();
    private volatile boolean running = true;
    private int eventCount = 0;
    private int publishIntervalMs = 150; 

    public Producer() {
        int n = DataStore.STOCKS.length;
        prices     = new double[n];
        trends     = new double[n];
        trendSteps = new int[n];

        for (int i = 0; i < n; i++) {
            prices[i]     = DataStore.STOCKS[i].basePrice;
            trends[i]     = (random.nextBoolean() ? 1 : -1) * random.nextDouble() * 0.3;
            trendSteps[i] = 20 + random.nextInt(40);
        }
    }

    @Override
    public void run() {
        while (running) {
            try {
                int idx = random.nextInt(DataStore.STOCKS.length);
                StockConfig cfg = DataStore.STOCKS[idx];

                // Refresh trend periodically
                trendSteps[idx]--;
                if (trendSteps[idx] <= 0) {
                    trends[idx]     = (random.nextBoolean() ? 1 : -1) * random.nextDouble() * 0.5;
                    trendSteps[idx] = 20 + random.nextInt(40);
                }

                // Gaussian noise + trend
                double noise  = random.nextGaussian() * prices[idx] * 0.003;
                double change = noise + trends[idx];
                prices[idx]   = Math.max(1, prices[idx] + change);

                // Determine event type based on change
                String type = change > 0.5 ? "BUY" : change < -0.5 ? "SELL" : "NEUTRAL";

                int volume = (int)(50 + Math.abs(change) * 1000 + random.nextInt(500));
                Event event = new Event(cfg.symbol, prices[idx], volume, type);

                DataStore.eventQueue.put(event);
                eventCount++;
                Thread.sleep(publishIntervalMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void stop()                        { running = false; }
    public int  getEventCount()               { return eventCount; }
    public void setInterval(int ms)           { publishIntervalMs = Math.max(50, ms); }
    public int  getInterval()                 { return publishIntervalMs; }
}
