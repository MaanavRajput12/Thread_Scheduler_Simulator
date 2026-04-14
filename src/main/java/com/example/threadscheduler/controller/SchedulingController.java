package com.example.threadscheduler.controller;

import com.example.threadscheduler.model.ScheduleRequest;
import com.example.threadscheduler.model.ScheduleResponse;
import com.example.threadscheduler.service.SchedulingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/schedule")
@CrossOrigin(origins = "http://localhost:4200")
@Tag(name = "Scheduling")
public class SchedulingController {

    private final SchedulingService schedulingService;

    public SchedulingController(SchedulingService schedulingService) {
        this.schedulingService = schedulingService;
    }

    @PostMapping
    @Operation(summary = "Simulate a scheduling algorithm for the supplied threads")
    public ScheduleResponse simulate(@Valid @RequestBody ScheduleRequest request) {
        return schedulingService.simulate(request);
    }
}
