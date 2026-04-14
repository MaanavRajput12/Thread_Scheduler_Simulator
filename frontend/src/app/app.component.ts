import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { SchedulerApiService } from './services/scheduler-api.service';
import { ApiErrorResponse, ScheduleRequest, ScheduleResponse } from './models/scheduler.models';
import { SchedulerFormComponent } from './components/scheduler-form.component';
import { SummaryCardsComponent } from './components/summary-cards.component';
import { GanttChartComponent } from './components/gantt-chart.component';
import { ResultsTableComponent } from './components/results-table.component';
import { TimelinePlayerComponent } from './components/timeline-player.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    CommonModule,
    SchedulerFormComponent,
    SummaryCardsComponent,
    GanttChartComponent,
    ResultsTableComponent,
    TimelinePlayerComponent
  ],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  private readonly schedulerApi = inject(SchedulerApiService);

  protected result: ScheduleResponse | null = null;
  protected errorMessage = '';
  protected loading = false;
  protected currentTime = 0;

  protected runSimulation(request: ScheduleRequest): void {
    this.errorMessage = '';
    this.result = null;
    this.loading = true;
    this.schedulerApi.simulate(request).subscribe({
      next: (response) => {
        this.result = response;
        this.currentTime = 0;
        this.loading = false;
      },
      error: (error: { error?: ApiErrorResponse }) => {
        this.errorMessage = error.error?.errors?.length
          ? error.error.errors.map((entry) => `${entry.field}: ${entry.message}`).join(' | ')
          : error.error?.message || 'Unable to simulate the schedule.';
        this.loading = false;
      }
    });
  }

  protected updateTime(time: number): void {
    this.currentTime = time;
  }
}
