package com.example.threadscheduler.model;

public record ThreadResult(
        String id,
        int arrivalTime,
        int burstTime,
        Integer priority,
        int startTime,
        int completionTime,
        int turnaroundTime,
        int waitingTime,
        int responseTime
) {
}
