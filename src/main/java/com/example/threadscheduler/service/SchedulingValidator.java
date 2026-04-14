package com.example.threadscheduler.service;

import com.example.threadscheduler.model.AlgorithmType;
import com.example.threadscheduler.model.ScheduleRequest;
import com.example.threadscheduler.model.ThreadInput;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
final class SchedulingValidator {

    void validate(ScheduleRequest request) {
        if (request.algorithm().requiresTimeQuantum() && request.timeQuantum() == null) {
            throw new IllegalArgumentException("Time quantum is required for Round Robin scheduling.");
        }

        Set<String> ids = new HashSet<>();
        for (ThreadInput thread : request.threads()) {
            if (!ids.add(thread.id())) {
                throw new IllegalArgumentException("Thread IDs must be unique. Duplicate value: " + thread.id());
            }
            if (request.algorithm().requiresPriority() && thread.priority() == null) {
                throw new IllegalArgumentException("Priority is required for all threads when using a priority-based algorithm.");
            }
        }

        if (request.algorithm() == AlgorithmType.MULTILEVEL_FEEDBACK_QUEUE && request.threads().size() < 2) {
            throw new IllegalArgumentException("Multilevel Feedback Queue is most useful with at least two threads.");
        }
    }
}
