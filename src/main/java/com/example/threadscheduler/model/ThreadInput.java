package com.example.threadscheduler.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ThreadInput(
        @NotBlank
        @Pattern(regexp = "[A-Za-z0-9_-]+", message = "Thread ID can only contain letters, numbers, underscores, and hyphens.")
        String id,
        @Min(0) int arrivalTime,
        @Min(1) int burstTime,
        @Min(0) @Max(100) Integer priority
) {
}
