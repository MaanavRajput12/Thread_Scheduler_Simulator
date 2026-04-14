package com.example.threadscheduler.service;

import com.example.threadscheduler.model.AlgorithmType;
import com.example.threadscheduler.model.ScheduleRequest;
import com.example.threadscheduler.model.ScheduleResponse;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class SchedulingService {

    private final Map<AlgorithmType, SchedulerAlgorithm> algorithms;
    private final SchedulingValidator schedulingValidator;

    public SchedulingService(List<SchedulerAlgorithm> algorithms, SchedulingValidator schedulingValidator) {
        this.algorithms = new EnumMap<>(AlgorithmType.class);
        algorithms.forEach(algorithm -> this.algorithms.put(algorithm.type(), algorithm));
        this.schedulingValidator = schedulingValidator;
    }

    public ScheduleResponse simulate(ScheduleRequest request) {
        schedulingValidator.validate(request);
        SchedulingContext context = new SchedulingContext(request.algorithm(), request.timeQuantum(), request.threads());
        SchedulerAlgorithm algorithm = algorithms.get(request.algorithm());
        if (algorithm == null) {
            throw new IllegalArgumentException("Unsupported scheduling algorithm: " + request.algorithm());
        }

        algorithm.simulate(context, request.threads());
        SchedulingContext.SchedulingSummary summary = context.summarize(request.threads());
        return new ScheduleResponse(
                request.algorithm(),
                request.algorithm().requiresTimeQuantum() ? request.timeQuantum() : null,
                summary.ganttChart(),
                summary.threadResults(),
                summary.averageTurnaroundTime(),
                summary.averageWaitingTime(),
                summary.averageResponseTime(),
                summary.throughput(),
                summary.cpuUtilization(),
                summary.contextSwitchCount(),
                summary.totalTime(),
                summary.timeline()
        );
    }
}
