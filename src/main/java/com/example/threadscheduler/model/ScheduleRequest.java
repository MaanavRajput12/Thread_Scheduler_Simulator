package com.example.threadscheduler.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ScheduleRequest(
        @NotNull AlgorithmType algorithm,
        @Min(1) Integer timeQuantum,
        @Valid @NotEmpty List<ThreadInput> threads
) {
}
