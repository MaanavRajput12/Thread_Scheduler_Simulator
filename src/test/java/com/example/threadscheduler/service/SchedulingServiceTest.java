package com.example.threadscheduler.service;

import com.example.threadscheduler.model.AlgorithmType;
import com.example.threadscheduler.model.ScheduleRequest;
import com.example.threadscheduler.model.ScheduleResponse;
import com.example.threadscheduler.model.ThreadInput;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SchedulingServiceTest {

    private SchedulingService schedulingService;

    @BeforeEach
    void setUp() {
        schedulingService = new SchedulingService(
                List.of(
                        new FcfsScheduler(),
                        new SjfScheduler(),
                        new SrtfScheduler(),
                        new RoundRobinScheduler(),
                        new PriorityScheduler(),
                        new PreemptivePriorityScheduler(),
                        new MultilevelFeedbackQueueScheduler()
                ),
                new SchedulingValidator()
        );
    }

    @Test
    void shouldSimulateRoundRobinWithMetrics() {
        ScheduleResponse response = schedulingService.simulate(new ScheduleRequest(
                AlgorithmType.ROUND_ROBIN,
                2,
                List.of(
                        new ThreadInput("T1", 0, 5, null),
                        new ThreadInput("T2", 1, 3, null)
                )
        ));

        assertThat(response.ganttChart()).hasSize(5);
        assertThat(response.contextSwitchCount()).isEqualTo(4);
        assertThat(response.threadResults())
                .extracting(result -> result.id() + ":" + result.completionTime() + ":" + result.responseTime())
                .containsExactly("T1:8:0", "T2:7:1");
    }

    @Test
    void shouldSimulatePreemptivePriority() {
        ScheduleResponse response = schedulingService.simulate(new ScheduleRequest(
                AlgorithmType.PREEMPTIVE_PRIORITY,
                null,
                List.of(
                        new ThreadInput("T1", 0, 4, 3),
                        new ThreadInput("T2", 1, 2, 1),
                        new ThreadInput("T3", 2, 1, 2)
                )
        ));

        assertThat(response.threadResults())
                .extracting(result -> result.id() + ":" + result.completionTime())
                .containsExactly("T1:7", "T2:3", "T3:4");
        assertThat(response.timeline()).isNotEmpty();
    }

    @Test
    void shouldRejectDuplicateThreadIds() {
        ScheduleRequest request = new ScheduleRequest(
                AlgorithmType.FCFS,
                null,
                List.of(
                        new ThreadInput("T1", 0, 4, null),
                        new ThreadInput("T1", 1, 2, null)
                )
        );

        assertThatThrownBy(() -> schedulingService.simulate(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Thread IDs must be unique");
    }
}
