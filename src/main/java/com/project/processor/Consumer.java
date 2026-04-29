package com.project.processor;

import com.project.model.Event;
import com.project.storage.DataStore;

/**
 * Consumes events from the queue (like a Kafka Consumer).
 * sends events into the analytics engine and alert engine.
 */
public class Consumer implements Runnable {

    private volatile boolean running = true;
    private int processedCount = 0;

    @Override
    public void run() {
        while (running) {
            try {
                Event event = DataStore.eventQueue.take();
                DataStore.analytic.process(event);
                DataStore.alertEngine.check(event);
                processedCount++;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void stop()             { running = false; }
    public int getProcessedCount() { return processedCount; }
}
