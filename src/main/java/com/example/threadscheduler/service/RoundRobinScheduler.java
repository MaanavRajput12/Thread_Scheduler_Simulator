package com.example.threadscheduler.service;

import com.example.threadscheduler.model.AlgorithmType;
import com.example.threadscheduler.model.ThreadInput;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

@Component
final class RoundRobinScheduler implements SchedulerAlgorithm {

    @Override
    public AlgorithmType type() {
        return AlgorithmType.ROUND_ROBIN;
    }

    @Override
    public void simulate(SchedulingContext context, List<ThreadInput> threads) {
        List<ThreadInput> ordered = context.orderedThreads();
        Queue<RuntimeThread> readyQueue = new ArrayDeque<>();
        int quantum = context.timeQuantum();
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
            int slice = Math.min(quantum, current.remainingTime());
            List<String> waiting = readyQueue.stream().map(RuntimeThread::id).toList();
            context.appendSegment(current.id(), currentTime, currentTime + slice, "cpu", "running");
            context.appendStepRange(currentTime, currentTime + slice, current.id(), waiting, "Round Robin slice");
            currentTime += slice;
            current.setRemainingTime(current.remainingTime() - slice);

            while (index < ordered.size() && ordered.get(index).arrivalTime() <= currentTime) {
                readyQueue.offer(RuntimeThread.from(ordered.get(index++)));
            }

            if (current.remainingTime() == 0) {
                context.markCompleted(current.id(), currentTime);
            } else {
                readyQueue.offer(current);
            }
        }
    }
}
