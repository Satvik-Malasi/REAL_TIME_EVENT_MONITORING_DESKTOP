package com.project;

import com.project.producer.Producer;
import com.project.processor.Consumer;


import javax.swing.*;


public class Main {

    public static void main(String[] args) {

        Producer producer = new Producer();
        Thread producerThread = new Thread(producer, "producer-thread");
        producerThread.setDaemon(true);
        producerThread.start();


        Consumer consumer = new Consumer();
        Thread consumerThread = new Thread(consumer, "consumer-thread");
        consumerThread.setDaemon(true);
        consumerThread.start();

        System.out.println("");
        System.out.println("  RTEMS v2.0 — Real-Time Event Monitoring System");
        System.out.println("  Producer and Consumer threads started.");
        System.out.println("");

        
        
    }
}
