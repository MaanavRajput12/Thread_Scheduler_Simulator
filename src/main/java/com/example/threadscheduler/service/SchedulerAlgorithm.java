package com.example.threadscheduler.service;

import com.example.threadscheduler.model.AlgorithmType;
import com.example.threadscheduler.model.ThreadInput;

import java.util.List;

interface SchedulerAlgorithm {

    AlgorithmType type();

    void simulate(SchedulingContext context, List<ThreadInput> threads);
}
