import { TestBed } from '@angular/core/testing';
import { firstValueFrom, of, toArray } from 'rxjs';
import { Api } from './api.service';
import { JobsService, isFinished } from './jobs.service';
import { Job } from './models';

const job = (status: Job['status'], progress = 0): Job => ({ id: 'j1', type: 't', status, progress, attempts: 1, createdAt: '' });

describe('JobsService', () => {
  it('polls until the job reaches a terminal state and emits that state last', async () => {
    const states = [job('queued'), job('running', 50), job('succeeded', 100), job('succeeded', 100)];
    let calls = 0;
    TestBed.configureTestingModule({ providers: [{ provide: Api, useValue: { job: () => of(states[calls++]) } }] });
    const seen = await firstValueFrom(TestBed.inject(JobsService).watch('j1', 1).pipe(toArray()));
    expect(seen.map(j => j.status)).toEqual(['queued', 'running', 'succeeded']);
    expect(calls).toBe(3);
  });

  it('knows which states are terminal', () => {
    expect(isFinished(job('failed'))).toBe(true);
    expect(isFinished(job('cancelled'))).toBe(true);
    expect(isFinished(job('running'))).toBe(false);
  });
});
