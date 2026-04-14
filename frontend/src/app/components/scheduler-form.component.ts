import { CommonModule } from '@angular/common';
import { Component, ElementRef, EventEmitter, Output, ViewChild, inject } from '@angular/core';
import { AbstractControl, FormArray, FormBuilder, ReactiveFormsModule, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { AlgorithmType, ScheduleRequest, ThreadInput } from '../models/scheduler.models';

interface AlgorithmOption {
  value: AlgorithmType;
  label: string;
  description: string;
}

function duplicateThreadIdValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const value = control.value as Array<{ id?: string }> | null;
    if (!Array.isArray(value)) {
      return null;
    }
    const normalized = value
      .map((thread) => thread.id?.trim())
      .filter((id): id is string => Boolean(id));
    return new Set(normalized).size === normalized.length ? null : { duplicateIds: true };
  };
}

@Component({
  selector: 'app-scheduler-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './scheduler-form.component.html',
  styleUrl: './scheduler-form.component.css'
})
export class SchedulerFormComponent {
  private readonly fb = inject(FormBuilder);

  @ViewChild('importInput') private importInput?: ElementRef<HTMLInputElement>;

  @Output() readonly simulate = new EventEmitter<ScheduleRequest>();

  protected readonly algorithms: AlgorithmOption[] = [
    { value: 'FCFS', label: 'First Come First Serve', description: 'Simple baseline scheduling in arrival order.' },
    { value: 'SJF', label: 'Shortest Job First', description: 'Picks the shortest available burst next.' },
    { value: 'SRTF', label: 'Shortest Remaining Time First', description: 'Preemptive version of SJF.' },
    { value: 'ROUND_ROBIN', label: 'Round Robin', description: 'Time-sliced execution using a configurable quantum.' },
    { value: 'PRIORITY', label: 'Priority', description: 'Non-preemptive priority scheduling.' },
    { value: 'PREEMPTIVE_PRIORITY', label: 'Preemptive Priority', description: 'Higher-priority threads can interrupt running work.' },
    { value: 'MULTILEVEL_FEEDBACK_QUEUE', label: 'Multilevel Feedback Queue', description: 'Adaptive queue demotion for longer-running work.' }
  ];

  protected readonly form = this.fb.group({
    algorithm: this.fb.nonNullable.control<AlgorithmType>('FCFS'),
    timeQuantum: this.fb.nonNullable.control(2, [Validators.min(1)]),
    autoGenerateIds: this.fb.nonNullable.control(true),
    threads: this.fb.array([this.createThreadGroup(1), this.createThreadGroup(2), this.createThreadGroup(3)], {
      validators: [duplicateThreadIdValidator()]
    })
  });

  protected get threads(): FormArray {
    return this.form.controls.threads as FormArray;
  }

  protected addThread(): void {
    this.threads.push(this.createThreadGroup(this.threads.length + 1));
    this.syncGeneratedIds();
  }

  protected removeThread(index: number): void {
    if (this.threads.length === 1) {
      return;
    }
    this.threads.removeAt(index);
    this.syncGeneratedIds();
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const algorithm = this.form.controls.algorithm.getRawValue();
    const request: ScheduleRequest = {
      algorithm,
      timeQuantum: algorithm === 'ROUND_ROBIN' ? this.form.controls.timeQuantum.getRawValue() : null,
      threads: this.threads.getRawValue().map((thread: ThreadInput, index: number) => ({
        id: (thread.id || `T${index + 1}`).trim(),
        arrivalTime: Number(thread.arrivalTime),
        burstTime: Number(thread.burstTime),
        priority: this.requiresPriority ? Number(thread.priority) : null
      }))
    };

    this.simulate.emit(request);
  }

  protected get requiresPriority(): boolean {
    return this.form.controls.algorithm.value === 'PRIORITY' || this.form.controls.algorithm.value === 'PREEMPTIVE_PRIORITY';
  }

  protected get requiresTimeQuantum(): boolean {
    return this.form.controls.algorithm.value === 'ROUND_ROBIN';
  }

  protected get selectedAlgorithm(): AlgorithmOption {
    return this.algorithms.find((option) => option.value === this.form.controls.algorithm.value) ?? this.algorithms[0];
  }

  protected toggleAutoIds(): void {
    this.syncGeneratedIds();
  }

  protected loadSample(): void {
    this.form.patchValue({
      algorithm: 'PREEMPTIVE_PRIORITY',
      timeQuantum: 2,
      autoGenerateIds: true
    });
    this.resetThreadArray([
      { id: 'T1', arrivalTime: 0, burstTime: 6, priority: 3 },
      { id: 'T2', arrivalTime: 1, burstTime: 3, priority: 1 },
      { id: 'T3', arrivalTime: 2, burstTime: 4, priority: 2 },
      { id: 'T4', arrivalTime: 5, burstTime: 2, priority: 0 }
    ]);
  }

  protected resetForm(): void {
    this.form.reset({
      algorithm: 'FCFS',
      timeQuantum: 2,
      autoGenerateIds: true
    });
    this.resetThreadArray([
      { id: 'T1', arrivalTime: 0, burstTime: 5, priority: 0 },
      { id: 'T2', arrivalTime: 1, burstTime: 3, priority: 1 },
      { id: 'T3', arrivalTime: 2, burstTime: 1, priority: 2 }
    ]);
  }

  protected exportConfig(): void {
    const payload = {
      algorithm: this.form.controls.algorithm.getRawValue(),
      timeQuantum: this.form.controls.timeQuantum.getRawValue(),
      autoGenerateIds: this.form.controls.autoGenerateIds.getRawValue(),
      threads: this.threads.getRawValue()
    };
    const blob = new Blob([JSON.stringify(payload, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = 'thread-scheduler-config.json';
    link.click();
    URL.revokeObjectURL(url);
  }

  protected openImport(): void {
    this.importInput?.nativeElement.click();
  }

  protected async importConfig(event: Event): Promise<void> {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) {
      return;
    }

    const text = await file.text();
    const parsed = JSON.parse(text) as {
      algorithm?: AlgorithmType;
      timeQuantum?: number;
      autoGenerateIds?: boolean;
      threads?: ThreadInput[];
    };

    this.form.patchValue({
      algorithm: parsed.algorithm ?? 'FCFS',
      timeQuantum: parsed.timeQuantum ?? 2,
      autoGenerateIds: parsed.autoGenerateIds ?? true
    });

    this.resetThreadArray(parsed.threads?.length ? parsed.threads : [
      { id: 'T1', arrivalTime: 0, burstTime: 4, priority: 0 }
    ]);

    input.value = '';
  }

  protected trackByIndex(index: number): number {
    return index;
  }

  private resetThreadArray(threads: ThreadInput[]): void {
    while (this.threads.length > 0) {
      this.threads.removeAt(0);
    }
    threads.forEach((thread, index) => {
      this.threads.push(this.createThreadGroup(index + 1, thread));
    });
    this.syncGeneratedIds();
  }

  private syncGeneratedIds(): void {
    if (!this.form.controls.autoGenerateIds.value) {
      return;
    }
    this.threads.controls.forEach((control, index) => {
      control.get('id')?.setValue(`T${index + 1}`);
    });
  }

  private createThreadGroup(position: number, thread?: ThreadInput) {
    return this.fb.group({
      id: this.fb.nonNullable.control(thread?.id ?? `T${position}`, [Validators.required]),
      arrivalTime: this.fb.nonNullable.control(thread?.arrivalTime ?? 0, [Validators.required, Validators.min(0)]),
      burstTime: this.fb.nonNullable.control(thread?.burstTime ?? 1, [Validators.required, Validators.min(1)]),
      priority: this.fb.control<number | null>(thread?.priority ?? 0, [Validators.min(0), Validators.max(100)])
    });
  }
}
