package com.example.threadscheduler.service;

import com.example.threadscheduler.model.AlgorithmType;
import com.example.threadscheduler.model.ThreadInput;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
final class FcfsScheduler implements SchedulerAlgorithm {

    @Override
    public AlgorithmType type() {
        return AlgorithmType.FCFS;
    }

    @Override
    public void simulate(SchedulingContext context, List<ThreadInput> threads) {
        int currentTime = 0;
        List<ThreadInput> ordered = context.orderedThreads();

        for (int i = 0; i < ordered.size(); i++) {
            ThreadInput current = ordered.get(i);
            if (currentTime < current.arrivalTime()) {
                context.appendSegment("IDLE", currentTime, current.arrivalTime(), "cpu", "idle");
                context.appendStepRange(currentTime, current.arrivalTime(), "IDLE", List.of(), "CPU idle");
                currentTime = current.arrivalTime();
            }

            int executionStart = currentTime;
            List<String> readyQueue = ordered.subList(i + 1, ordered.size()).stream()
                    .filter(thread -> thread.arrivalTime() <= executionStart)
                    .map(ThreadInput::id)
                    .toList();

            context.markStarted(current.id(), executionStart);
            context.appendSegment(current.id(), executionStart, executionStart + current.burstTime(), "cpu", "running");
            context.appendStepRange(executionStart, executionStart + current.burstTime(), current.id(), readyQueue, "FCFS execution");
            currentTime = executionStart + current.burstTime();
            context.markCompleted(current.id(), currentTime);
        }
    }
}
