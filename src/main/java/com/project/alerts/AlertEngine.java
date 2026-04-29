package com.project.alerts;

import com.project.model.Alert;
import com.project.model.Alert.Severity;
import com.project.model.Event;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;


public class AlertEngine {

    private final Map<String, Double> lastPrice = new HashMap<>();
    private final List<Alert> alerts = new CopyOnWriteArrayList<>();

    private static final double INFO_THRESHOLD     = 0.15;
    private static final double WARNING_THRESHOLD  = 0.50;
    private static final double CRITICAL_THRESHOLD = 1.20;

    private static final int MAX_ALERTS = 200;

    public synchronized void check(Event event) {
        String sym     = event.getSymbol();
        double current = event.getPrice();

        if (lastPrice.containsKey(sym)) {
            double last    = lastPrice.get(sym);
            double pctChange = getPercentageChange(current,last);
            double absPct  = Math.abs(pctChange);

            Severity sev = null;
            if (absPct >= CRITICAL_THRESHOLD)      sev = Severity.CRITICAL;
            else if (absPct >= WARNING_THRESHOLD)  sev = Severity.WARNING;
            else if (absPct >= INFO_THRESHOLD)     sev = Severity.INFO;
            try {
            	
	            if (sev != null) {
	                String dir = pctChange > 0 ? "▲" : "▼";
	                String msg = String.format("%s %s  %s %.2f%%  Price: ₹%.2f",
	                        sev == Severity.CRITICAL ? "\uD83D\uDD34" : sev == Severity.WARNING ? "\\uD83D\\uDFE1" : "\\uD83D\\uDD35",
	//                        		unicode for the red , yellow and blue color 
	                        		
	                        sym, dir, absPct, current);
	                Alert alert = new Alert(sym, msg, sev, pctChange);
	                alerts.add(0, alert); // newest first
	                if (alerts.size() > MAX_ALERTS) alerts.remove(alerts.size() - 1);
	            }
            }catch(Exception e)
            {
            	e.printStackTrace();
            }
        }
        lastPrice.put(sym, current);
    }
    
    public double getPercentageChange(double currentPrice, double lastPrice)
    {
    	return (currentPrice-lastPrice)/lastPrice *100;
    }

    public List<Alert> getAlerts()   { return Collections.unmodifiableList(alerts); }
    public int         getAlertCount() { return alerts.size(); }

    public synchronized void clear() { alerts.clear(); }
}
