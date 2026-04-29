package com.project.analytics;

import com.project.model.Event;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;


public class Analytic {

    private static final int PRICE_HISTORY_SIZE = 120; // keep last 120 ticks per stock
    private static final int MA_SHORT = 10;
    private static final int MA_LONG  = 30;


    private final Map<String, LinkedList<double[]>> priceHistory = new ConcurrentHashMap<>();


    // Stats
    private final Map<String, Double>  currentPrice  = new ConcurrentHashMap<>();
    private final Map<String, Double>  openPrice     = new ConcurrentHashMap<>();
    private final Map<String, Double>  highPrice     = new ConcurrentHashMap<>();
    private final Map<String, Double>  lowPrice      = new ConcurrentHashMap<>();
    private final Map<String, Long>    totalVolume   = new ConcurrentHashMap<>();
    private final Map<String, Integer> eventCount    = new ConcurrentHashMap<>();
    private final Map<String, Double>  priceChange   = new ConcurrentHashMap<>(); 

    private int totalEvents = 0;

    public synchronized void process(Event event) {
        String sym   = event.getSymbol();
        double price = event.getPrice();
        int    vol   = event.getVolume();

        totalEvents++;

        // Initialize
        if (!openPrice.containsKey(sym)) {
            openPrice.put(sym, price);
            highPrice.put(sym, price);
            lowPrice.put(sym,  price);
        }

        // Update OHLC
        currentPrice.put(sym, price);
        highPrice.merge(sym, price, Math::max);
        lowPrice.merge(sym,  price, Math::min);
        totalVolume.merge(sym, (long) vol, Long::sum);
        eventCount.merge(sym, 1, Integer::sum);
        
        try {
        	
        
       
	        double open = openPrice.get(sym);
	        priceChange.put(sym, ((price - open) / open) * 100.0);
        }catch(ArithmeticException e)
        {
        		e.printStackTrace();
        }

   
        priceHistory.computeIfAbsent(sym, k -> new LinkedList<>());
        LinkedList<double[]> hist = priceHistory.get(sym);
        hist.addLast(new double[]{ event.getTimeStamp(), price });
        if (hist.size() > PRICE_HISTORY_SIZE) hist.removeFirst();
    }

    // ── Getters ──────────────────────────────────────────────

    public synchronized double getCurrentPrice(String sym) {
        return currentPrice.getOrDefault(sym, 0.0);
    }

    public synchronized double getOpenPrice(String sym) {
        return openPrice.getOrDefault(sym, 0.0);
    }

    public synchronized double getHighPrice(String sym) {
        return highPrice.getOrDefault(sym, 0.0);
    }

    public synchronized double getLowPrice(String sym) {
        return lowPrice.getOrDefault(sym, Double.MAX_VALUE);
    }

    public synchronized long getTotalVolume(String sym) {
        return totalVolume.getOrDefault(sym, 0L);
    }

    public synchronized int getEventCount(String sym) {
        return eventCount.getOrDefault(sym, 0);
    }

    public synchronized double getPriceChange(String sym) {
        return priceChange.getOrDefault(sym, 0.0);
    }

    public synchronized int getTotalEvents() {
        return totalEvents;
    }

//     Returns copy of price history as list of [timestamp, price] pairs 
    public synchronized List<double[]> getPriceHistory(String sym) {
        LinkedList<double[]> hist = priceHistory.get(sym);
        if (hist == null) return Collections.emptyList();
        return new ArrayList<>(hist);
    }

//     Short moving average 
    public synchronized double getMovingAvg(String sym, int window) {
        List<double[]> hist = getPriceHistory(sym);
        if (hist.isEmpty()) return 0;
        int start = Math.max(0, hist.size() - window);
        double sum = 0;
        int cnt = 0;
        for (int i = start; i < hist.size(); i++) {
            sum =sum+ hist.get(i)[1];
            cnt++;
        }
        return cnt > 0 ? sum / cnt : 0;
    }

    public synchronized double getShortMA(String sym) { return getMovingAvg(sym, MA_SHORT); }
    public synchronized double getLongMA(String sym)  { return getMovingAvg(sym, MA_LONG); }

//     All tracked symbols 
    public synchronized Set<String> getSymbols() {
        return new HashSet<>(currentPrice.keySet());
    }
}
