package com.example.threadscheduler.service;

import com.example.threadscheduler.model.AlgorithmType;
import com.example.threadscheduler.model.ThreadInput;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

@Component
final class PriorityScheduler implements SchedulerAlgorithm {

    @Override
    public AlgorithmType type() {
        return AlgorithmType.PRIORITY;
    }

    @Override
    public void simulate(SchedulingContext context, List<ThreadInput> threads) {
        List<ThreadInput> ordered = context.orderedThreads();
        PriorityQueue<ThreadInput> readyQueue = new PriorityQueue<>(
                Comparator.comparingInt((ThreadInput thread) -> thread.priority() == null ? Integer.MAX_VALUE : thread.priority())
                        .thenComparingInt(ThreadInput::arrivalTime)
                        .thenComparing(ThreadInput::id)
        );

        int currentTime = 0;
        int index = 0;

        while (index < ordered.size() || !readyQueue.isEmpty()) {
            while (index < ordered.size() && ordered.get(index).arrivalTime() <= currentTime) {
                readyQueue.offer(ordered.get(index++));
            }

            if (readyQueue.isEmpty()) {
                int nextArrival = ordered.get(index).arrivalTime();
                context.appendSegment("IDLE", currentTime, nextArrival, "cpu", "idle");
                context.appendStepRange(currentTime, nextArrival, "IDLE", List.of(), "CPU idle");
                currentTime = nextArrival;
                continue;
            }

            ThreadInput current = readyQueue.poll();
            List<String> waiting = readyQueue.stream()
                    .sorted(Comparator.comparingInt((ThreadInput thread) -> thread.priority() == null ? Integer.MAX_VALUE : thread.priority())
                            .thenComparing(ThreadInput::id))
                    .map(ThreadInput::id)
                    .toList();
            context.markStarted(current.id(), currentTime);
            context.appendSegment(current.id(), currentTime, currentTime + current.burstTime(), "cpu", "running");
            context.appendStepRange(currentTime, currentTime + current.burstTime(), current.id(), waiting, "Priority execution");
            currentTime += current.burstTime();
            context.markCompleted(current.id(), currentTime);
        }
    }
}
