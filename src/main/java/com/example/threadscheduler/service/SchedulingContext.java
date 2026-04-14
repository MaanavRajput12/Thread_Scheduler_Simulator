package com.example.threadscheduler.service;

import com.example.threadscheduler.model.AlgorithmType;
import com.example.threadscheduler.model.GanttSegment;
import com.example.threadscheduler.model.SimulationStep;
import com.example.threadscheduler.model.ThreadInput;
import com.example.threadscheduler.model.ThreadResult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class SchedulingContext {

    private final AlgorithmType algorithmType;
    private final Integer timeQuantum;
    private final List<ThreadInput> orderedThreads;
    private final List<GanttSegment> ganttChart = new ArrayList<>();
    private final List<SimulationStep> timeline = new ArrayList<>();
    private final Map<String, Integer> completionTimes = new HashMap<>();
    private final Map<String, Integer> firstStartTimes = new HashMap<>();
    private final List<String> completedThreads = new ArrayList<>();

    SchedulingContext(AlgorithmType algorithmType, Integer timeQuantum, List<ThreadInput> threads) {
        this.algorithmType = algorithmType;
        this.timeQuantum = timeQuantum;
        this.orderedThreads = threads.stream()
                .sorted(Comparator.comparingInt(ThreadInput::arrivalTime).thenComparing(ThreadInput::id))
                .toList();
    }

    AlgorithmType algorithmType() {
        return algorithmType;
    }

    Integer timeQuantum() {
        return timeQuantum;
    }

    List<ThreadInput> orderedThreads() {
        return orderedThreads;
    }

    void appendSegment(String threadId, int start, int end, String lane, String state) {
        if (start == end) {
            return;
        }
        if (!ganttChart.isEmpty()) {
            GanttSegment last = ganttChart.get(ganttChart.size() - 1);
            if (last.threadId().equals(threadId) && last.endTime() == start && last.lane().equals(lane) && last.state().equals(state)) {
                ganttChart.set(ganttChart.size() - 1, new GanttSegment(threadId, last.startTime(), end, lane, state));
                return;
            }
        }
        ganttChart.add(new GanttSegment(threadId, start, end, lane, state));
    }

    void appendStepRange(int start, int end, String activeThreadId, List<String> readyQueue, String note) {
        for (int time = start; time < end; time++) {
            timeline.add(new SimulationStep(
                    time,
                    activeThreadId,
                    List.copyOf(readyQueue),
                    List.copyOf(completedThreads),
                    note
            ));
        }
    }

    void markStarted(String threadId, int startTime) {
        firstStartTimes.putIfAbsent(threadId, startTime);
    }

    void markCompleted(String threadId, int completionTime) {
        completionTimes.put(threadId, completionTime);
        if (!completedThreads.contains(threadId)) {
            completedThreads.add(threadId);
        }
    }

    int totalTime() {
        return ganttChart.isEmpty() ? 0 : ganttChart.get(ganttChart.size() - 1).endTime();
    }

    SchedulingSummary summarize(List<ThreadInput> sourceThreads) {
        List<ThreadResult> threadResults = sourceThreads.stream()
                .map(thread -> {
                    int startTime = firstStartTimes.getOrDefault(thread.id(), thread.arrivalTime());
                    int completionTime = completionTimes.get(thread.id());
                    int turnaroundTime = completionTime - thread.arrivalTime();
                    int waitingTime = turnaroundTime - thread.burstTime();
                    int responseTime = startTime - thread.arrivalTime();
                    return new ThreadResult(
                            thread.id(),
                            thread.arrivalTime(),
                            thread.burstTime(),
                            thread.priority(),
                            startTime,
                            completionTime,
                            turnaroundTime,
                            waitingTime,
                            responseTime
                    );
                })
                .sorted(Comparator.comparing(ThreadResult::id))
                .toList();

        double averageTurnaround = threadResults.stream().mapToInt(ThreadResult::turnaroundTime).average().orElse(0);
        double averageWaiting = threadResults.stream().mapToInt(ThreadResult::waitingTime).average().orElse(0);
        double averageResponse = threadResults.stream().mapToInt(ThreadResult::responseTime).average().orElse(0);
        int busyTime = ganttChart.stream()
                .filter(segment -> !"IDLE".equals(segment.threadId()))
                .mapToInt(segment -> segment.endTime() - segment.startTime())
                .sum();
        int totalTime = totalTime();
        double throughput = totalTime == 0 ? 0 : (double) sourceThreads.size() / totalTime;
        double cpuUtilization = totalTime == 0 ? 0 : (busyTime * 100.0) / totalTime;

        int contextSwitches = 0;
        String previousThread = null;
        for (GanttSegment segment : ganttChart) {
            if ("IDLE".equals(segment.threadId())) {
                continue;
            }
            if (previousThread != null && !previousThread.equals(segment.threadId())) {
                contextSwitches++;
            }
            previousThread = segment.threadId();
        }

        timeline.add(new SimulationStep(
                totalTime,
                "COMPLETE",
                List.of(),
                threadResults.stream().map(ThreadResult::id).toList(),
                "Simulation complete"
        ));

        return new SchedulingSummary(
                List.copyOf(ganttChart),
                threadResults,
                averageTurnaround,
                averageWaiting,
                averageResponse,
                throughput,
                cpuUtilization,
                contextSwitches,
                totalTime,
                List.copyOf(timeline)
        );
    }

    record SchedulingSummary(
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
}
