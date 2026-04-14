package com.example.threadscheduler.model;

import java.util.List;

public record SimulationStep(
        int time,
        String activeThreadId,
        List<String> readyQueue,
        List<String> completedThreads,
        String note
) {
}
