package com.example.threadscheduler.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SchedulingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnSimulationResponse() throws Exception {
        mockMvc.perform(post("/api/schedule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "algorithm": "FCFS",
                                  "threads": [
                                    { "id": "T1", "arrivalTime": 0, "burstTime": 3 },
                                    { "id": "T2", "arrivalTime": 2, "burstTime": 2 }
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.threadResults[0].id").value("T1"))
                .andExpect(jsonPath("$.averageTurnaroundTime").exists());
    }

    @Test
    void shouldReturnStructuredErrorResponse() throws Exception {
        mockMvc.perform(post("/api/schedule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "algorithm": "ROUND_ROBIN",
                                  "threads": [
                                    { "id": "T1", "arrivalTime": 0, "burstTime": 3 }
                                  ]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Time quantum is required for Round Robin scheduling."));
    }
}
