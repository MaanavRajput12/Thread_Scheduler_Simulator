package com.example.threadscheduler.service;

import com.example.threadscheduler.model.AlgorithmType;
import com.example.threadscheduler.model.ThreadInput;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

@Component
final class PreemptivePriorityScheduler implements SchedulerAlgorithm {

    @Override
    public AlgorithmType type() {
        return AlgorithmType.PREEMPTIVE_PRIORITY;
    }

    @Override
    public void simulate(SchedulingContext context, List<ThreadInput> threads) {
        List<ThreadInput> ordered = context.orderedThreads();
        PriorityQueue<RuntimeThread> readyQueue = new PriorityQueue<>(
                Comparator.comparingInt((RuntimeThread thread) -> thread.priority() == null ? Integer.MAX_VALUE : thread.priority())
                        .thenComparingInt(RuntimeThread::remainingTime)
                        .thenComparingInt(RuntimeThread::arrivalTime)
                        .thenComparing(RuntimeThread::id)
        );

        int currentTime = 0;
        int index = 0;

        while (index < ordered.size() || !readyQueue.isEmpty()) {
            while (index < ordered.size() && ordered.get(index).arrivalTime() <= currentTime) {
                readyQueue.offer(RuntimeThread.from(ordered.get(index++)));
            }

            if (readyQueue.isEmpty()) {
                int nextArrival = ordered.get(index).arrivalTime();
                context.appendSegment("IDLE", currentTime, nextArrival, "cpu", "idle");
                context.appendStepRange(currentTime, nextArrival, "IDLE", List.of(), "CPU idle");
                currentTime = nextArrival;
                continue;
            }

            RuntimeThread current = readyQueue.poll();
            context.markStarted(current.id(), currentTime);
            List<String> waiting = readyQueue.stream()
                    .sorted(Comparator.comparingInt((RuntimeThread thread) -> thread.priority() == null ? Integer.MAX_VALUE : thread.priority())
                            .thenComparing(RuntimeThread::id))
                    .map(RuntimeThread::id)
                    .toList();
            context.appendSegment(current.id(), currentTime, currentTime + 1, "cpu", "running");
            context.appendStepRange(currentTime, currentTime + 1, current.id(), waiting, "Preemptive priority tick");
            currentTime++;
            current.setRemainingTime(current.remainingTime() - 1);

            if (current.remainingTime() == 0) {
                context.markCompleted(current.id(), currentTime);
            } else {
                readyQueue.offer(current);
            }
        }
    }
}
