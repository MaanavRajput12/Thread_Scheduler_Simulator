package com.example.threadscheduler.model;

public record GanttSegment(
        String threadId,
        int startTime,
        int endTime,
        String lane,
        String state
) {
}
