# Thread Scheduler Simulator

Full-stack scheduling simulator built with Spring Boot and Angular.

![Thread Scheduler preview](docs/scheduler-preview.svg)

## What improved

- Strategy-based backend architecture instead of a single monolithic service
- Additional algorithms: `PRIORITY`, `PREEMPTIVE_PRIORITY`, and `MULTILEVEL_FEEDBACK_QUEUE`
- Stronger validation and structured API error responses
- Swagger UI for backend exploration at `http://localhost:8080/swagger-ui.html`
- Step-by-step simulation timeline for playback in the frontend
- Extra educational metrics: response time, throughput, CPU utilization, and context switches
- Angular UI split into reusable components
- Import/export sample workloads as JSON
- Docker and GitHub Actions CI support

## Supported algorithms

- `FCFS`
- `SJF`
- `SRTF`
- `ROUND_ROBIN`
- `PRIORITY`
- `PREEMPTIVE_PRIORITY`
- `MULTILEVEL_FEEDBACK_QUEUE`

## Tech stack

- Backend: Java 21, Spring Boot
- Frontend: Angular 19
- API docs: springdoc OpenAPI / Swagger UI
- Containers: Docker, Docker Compose

## Project structure

```text
.
|-- src/                      # Spring Boot source
|-- frontend/                 # Angular source
|-- docs/                     # Preview assets
|-- Dockerfile.backend
|-- docker-compose.yml
`-- .github/workflows/ci.yml
```

## API example

`POST /api/schedule`

```json
{
  "algorithm": "PREEMPTIVE_PRIORITY",
  "timeQuantum": null,
  "threads": [
    { "id": "T1", "arrivalTime": 0, "burstTime": 6, "priority": 3 },
    { "id": "T2", "arrivalTime": 1, "burstTime": 3, "priority": 1 },
    { "id": "T3", "arrivalTime": 2, "burstTime": 4, "priority": 2 }
  ]
}
```

Example response fields include:

- `ganttChart`
- `threadResults`
- `averageTurnaroundTime`
- `averageWaitingTime`
- `averageResponseTime`
- `throughput`
- `cpuUtilization`
- `contextSwitchCount`
- `timeline`

## Run locally

### Backend

```powershell
mvn "-Dmaven.repo.local=.m2" spring-boot:run
```

Backend endpoints:

- API: `http://localhost:8080/api/schedule`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### Frontend

```powershell
cd frontend
npm install
npm start
```

Frontend:

- App: `http://localhost:4200`

## Run with Docker

```powershell
docker compose up --build
```

Container endpoints:

- Frontend: `http://localhost:4200`
- Backend: `http://localhost:8080`

## CI

GitHub Actions workflow:

- runs `mvn test`
- runs `npm install`
- runs `npm run build`

## Verification completed

- `mvn "-Dmaven.repo.local=.m2" test`
- `npm run build`

## Notes

- `ROUND_ROBIN` requires `timeQuantum`
- `PRIORITY` and `PREEMPTIVE_PRIORITY` require per-thread priority values
- `IDLE` segments are included when the CPU has no runnable work
