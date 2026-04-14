import { CommonModule } from '@angular/common';
import { Component, Input } from '@angular/core';
import { GanttSegment, ScheduleResponse } from '../models/scheduler.models';

@Component({
  selector: 'app-gantt-chart',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './gantt-chart.component.html',
  styleUrl: './gantt-chart.component.css'
})
export class GanttChartComponent {
  @Input({ required: true }) result!: ScheduleResponse;
  @Input() currentTime = 0;

  protected segmentWidth(segment: GanttSegment): number {
    return Math.max(((segment.endTime - segment.startTime) / Math.max(this.result.totalTime, 1)) * 100, 6);
  }

  protected segmentColor(threadId: string): string {
    if (threadId === 'IDLE') {
      return 'linear-gradient(135deg, #d6dde2, #c0ccd5)';
    }
    const palette = [
      'linear-gradient(135deg, #ffcb77, #f08a5d)',
      'linear-gradient(135deg, #8fd3f4, #5ca9d6)',
      'linear-gradient(135deg, #b8e1c6, #76c893)',
      'linear-gradient(135deg, #ffd6a5, #f4a261)',
      'linear-gradient(135deg, #cdb4db, #9f86c0)',
      'linear-gradient(135deg, #90f1ef, #5bc0be)'
    ];
    let hash = 0;
    for (const character of threadId) {
      hash += character.charCodeAt(0);
    }
    return palette[hash % palette.length];
  }

  protected isActive(segment: GanttSegment): boolean {
    return this.currentTime >= segment.startTime && this.currentTime < segment.endTime;
  }

  protected boundaries(): number[] {
    const ticks = new Set<number>([0, this.result.totalTime]);
    this.result.ganttChart.forEach((segment) => {
      ticks.add(segment.startTime);
      ticks.add(segment.endTime);
    });
    return [...ticks].sort((a, b) => a - b);
  }
}
