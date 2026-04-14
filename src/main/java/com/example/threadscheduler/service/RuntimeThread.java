package com.example.threadscheduler.service;

import com.example.threadscheduler.model.ThreadInput;

final class RuntimeThread {

    private final String id;
    private final int arrivalTime;
    private final Integer priority;
    private int remainingTime;

    private RuntimeThread(String id, int arrivalTime, Integer priority, int remainingTime) {
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.priority = priority;
        this.remainingTime = remainingTime;
    }

    static RuntimeThread from(ThreadInput thread) {
        return new RuntimeThread(thread.id(), thread.arrivalTime(), thread.priority(), thread.burstTime());
    }

    String id() {
        return id;
    }

    int arrivalTime() {
        return arrivalTime;
    }

    Integer priority() {
        return priority;
    }

    int remainingTime() {
        return remainingTime;
    }

    void setRemainingTime(int remainingTime) {
        this.remainingTime = remainingTime;
    }
}
