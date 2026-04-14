package com.example.threadscheduler.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ScheduleResponse(
        AlgorithmType algorithm,
        Integer timeQuantum,
        List<GanttSegment> ganttChart,
        List<ThreadResult> threadResults,
        double averageTurnaroundTime,
        double averageWaitingTime,
        double averageResponseTime,
        double throughput,
        double cpuUtilization,
        int contextSwitchCount,
        int totalTime,
        List<SimulationStep> timeline
) {
}
