import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, OnDestroy, Output } from '@angular/core';
import { SimulationStep } from '../models/scheduler.models';

@Component({
  selector: 'app-timeline-player',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './timeline-player.component.html',
  styleUrl: './timeline-player.component.css'
})
export class TimelinePlayerComponent implements OnDestroy {
  @Input({ required: true }) timeline: SimulationStep[] = [];
  @Input() totalTime = 0;
  @Output() readonly timeChange = new EventEmitter<number>();

  protected currentTime = 0;
  protected playing = false;
  private playbackHandle: number | null = null;

  ngOnDestroy(): void {
    this.stop();
  }

  protected updateTime(value: string): void {
    this.currentTime = Number(value);
    this.timeChange.emit(this.currentTime);
  }

  protected togglePlayback(): void {
    this.playing ? this.stop() : this.start();
  }

  protected get currentStep(): SimulationStep | undefined {
    return this.timeline.find((step) => step.time === this.currentTime) ?? this.timeline.at(-1);
  }

  private start(): void {
    if (this.playbackHandle !== null) {
      return;
    }
    this.playing = true;
    this.playbackHandle = window.setInterval(() => {
      if (this.currentTime >= this.totalTime) {
        this.stop();
        return;
      }
      this.currentTime += 1;
      this.timeChange.emit(this.currentTime);
    }, 900);
  }

  private stop(): void {
    this.playing = false;
    if (this.playbackHandle !== null) {
      window.clearInterval(this.playbackHandle);
      this.playbackHandle = null;
    }
  }
}
