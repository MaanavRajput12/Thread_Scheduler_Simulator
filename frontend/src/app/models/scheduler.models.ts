export type AlgorithmType =
  | 'FCFS'
  | 'SJF'
  | 'SRTF'
  | 'ROUND_ROBIN'
  | 'PRIORITY'
  | 'PREEMPTIVE_PRIORITY'
  | 'MULTILEVEL_FEEDBACK_QUEUE';

export interface ThreadInput {
  id: string;
  arrivalTime: number;
  burstTime: number;
  priority: number | null;
}

export interface ScheduleRequest {
  algorithm: AlgorithmType;
  timeQuantum: number | null;
  threads: ThreadInput[];
}

export interface GanttSegment {
  threadId: string;
  startTime: number;
  endTime: number;
  lane: string;
  state: string;
}

export interface ThreadResult {
  id: string;
  arrivalTime: number;
  burstTime: number;
  priority: number | null;
  startTime: number;
  completionTime: number;
  turnaroundTime: number;
  waitingTime: number;
  responseTime: number;
}

export interface SimulationStep {
  time: number;
  activeThreadId: string;
  readyQueue: string[];
  completedThreads: string[];
  note: string;
}

export interface ScheduleResponse {
  algorithm: AlgorithmType;
  timeQuantum: number | null;
  ganttChart: GanttSegment[];
  threadResults: ThreadResult[];
  averageTurnaroundTime: number;
  averageWaitingTime: number;
  averageResponseTime: number;
  throughput: number;
  cpuUtilization: number;
  contextSwitchCount: number;
  totalTime: number;
  timeline: SimulationStep[];
}

export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  message: string;
  errors: { field: string; message: string }[];
}
