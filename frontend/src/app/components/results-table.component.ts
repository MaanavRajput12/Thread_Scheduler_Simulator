import { CommonModule } from '@angular/common';
import { Component, Input } from '@angular/core';
import { ScheduleResponse } from '../models/scheduler.models';

@Component({
  selector: 'app-results-table',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './results-table.component.html',
  styleUrl: './results-table.component.css'
})
export class ResultsTableComponent {
  @Input({ required: true }) result!: ScheduleResponse;
}
