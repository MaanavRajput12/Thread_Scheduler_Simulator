package com.example.threadscheduler.model;

public enum AlgorithmType {
    FCFS,
    SJF,
    SRTF,
    ROUND_ROBIN,
    PRIORITY,
    PREEMPTIVE_PRIORITY,
    MULTILEVEL_FEEDBACK_QUEUE;

    public boolean requiresTimeQuantum() {
        return this == ROUND_ROBIN;
    }

    public boolean requiresPriority() {
        return this == PRIORITY || this == PREEMPTIVE_PRIORITY;
    }
}
