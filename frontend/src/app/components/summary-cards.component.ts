import { CommonModule } from '@angular/common';
import { Component, Input } from '@angular/core';
import { ScheduleResponse } from '../models/scheduler.models';

@Component({
  selector: 'app-summary-cards',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './summary-cards.component.html',
  styleUrl: './summary-cards.component.css'
})
export class SummaryCardsComponent {
  @Input({ required: true }) result!: ScheduleResponse;
}
