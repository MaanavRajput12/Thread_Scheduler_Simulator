package com.example.threadscheduler.service;

import com.example.threadscheduler.model.AlgorithmType;
import com.example.threadscheduler.model.ThreadInput;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

@Component
final class MultilevelFeedbackQueueScheduler implements SchedulerAlgorithm {

    private static final int LEVEL_ONE_QUANTUM = 2;
    private static final int LEVEL_TWO_QUANTUM = 4;

    @Override
    public AlgorithmType type() {
        return AlgorithmType.MULTILEVEL_FEEDBACK_QUEUE;
    }

    @Override
    public void simulate(SchedulingContext context, List<ThreadInput> threads) {
        List<ThreadInput> ordered = context.orderedThreads();
        Queue<RuntimeThread> highQueue = new ArrayDeque<>();
        Queue<RuntimeThread> midQueue = new ArrayDeque<>();
        Queue<RuntimeThread> lowQueue = new ArrayDeque<>();
        int currentTime = 0;
        int index = 0;

        while (index < ordered.size() || !highQueue.isEmpty() || !midQueue.isEmpty() || !lowQueue.isEmpty()) {
            while (index < ordered.size() && ordered.get(index).arrivalTime() <= currentTime) {
                highQueue.offer(RuntimeThread.from(ordered.get(index++)));
            }

            RuntimeThread current;
            int slice;
            String note;
            if (!highQueue.isEmpty()) {
                current = highQueue.poll();
                slice = Math.min(LEVEL_ONE_QUANTUM, current.remainingTime());
                note = "MLFQ level 1";
            } else if (!midQueue.isEmpty()) {
                current = midQueue.poll();
                slice = Math.min(LEVEL_TWO_QUANTUM, current.remainingTime());
                note = "MLFQ level 2";
            } else if (!lowQueue.isEmpty()) {
                current = lowQueue.poll();
                slice = current.remainingTime();
                note = "MLFQ level 3";
            } else {
                int nextArrival = ordered.get(index).arrivalTime();
                context.appendSegment("IDLE", currentTime, nextArrival, "cpu", "idle");
                context.appendStepRange(currentTime, nextArrival, "IDLE", List.of(), "CPU idle");
                currentTime = nextArrival;
                continue;
            }

            context.markStarted(current.id(), currentTime);
            List<String> waiting = List.of(
                    highQueue.stream().map(RuntimeThread::id).toList(),
                    midQueue.stream().map(RuntimeThread::id).toList(),
                    lowQueue.stream().map(RuntimeThread::id).toList()
            ).stream().flatMap(List::stream).toList();
            context.appendSegment(current.id(), currentTime, currentTime + slice, "cpu", "running");
            context.appendStepRange(currentTime, currentTime + slice, current.id(), waiting, note);
            currentTime += slice;
            current.setRemainingTime(current.remainingTime() - slice);

            while (index < ordered.size() && ordered.get(index).arrivalTime() <= currentTime) {
                highQueue.offer(RuntimeThread.from(ordered.get(index++)));
            }

            if (current.remainingTime() == 0) {
                context.markCompleted(current.id(), currentTime);
            } else if ("MLFQ level 1".equals(note)) {
                midQueue.offer(current);
            } else {
                lowQueue.offer(current);
            }
        }
    }
}
