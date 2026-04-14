import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ScheduleRequest, ScheduleResponse } from '../models/scheduler.models';

@Injectable({ providedIn: 'root' })
export class SchedulerApiService {
  private readonly http = inject(HttpClient);

  simulate(request: ScheduleRequest) {
    return this.http.post<ScheduleResponse>('/api/schedule', request);
  }
}
