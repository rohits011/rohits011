import { Injectable, inject } from '@angular/core';
import { Observable, takeWhile, switchMap, timer, shareReplay } from 'rxjs';
import { Api } from './api.service';
import { Job } from './models';

/** Polls a background job until it finishes. Emits every observed state, the last one being terminal. */
@Injectable({ providedIn: 'root' })
export class JobsService {
  private readonly api = inject(Api);

  watch(jobId: string, intervalMs = 1500): Observable<Job> {
    return timer(0, intervalMs).pipe(
      switchMap(() => this.api.job(jobId)),
      takeWhile(j => !isFinished(j), true),
      shareReplay({ bufferSize: 1, refCount: true }),
    );
  }
}

export function isFinished(j: Job): boolean {
  return j.status === 'succeeded' || j.status === 'failed' || j.status === 'cancelled';
}
