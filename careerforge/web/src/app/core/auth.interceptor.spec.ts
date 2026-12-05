import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { firstValueFrom } from 'rxjs';
import { vi } from 'vitest';
import { authInterceptor, isApiUrl } from './auth.interceptor';
import { AuthService } from './auth.service';
import { APP_CONFIG } from './config';

describe('isApiUrl', () => {
  it('matches only the configured API', () => {
    expect(isApiUrl('/api/v1/me', '')).toBe(true);
    expect(isApiUrl('https://evil.example/api/v1/me', '')).toBe(false);
    expect(isApiUrl('https://api.example.com/api/v1/me', 'https://api.example.com')).toBe(true);
    expect(isApiUrl('https://api.example.com.evil.io/api/v1/me', 'https://api.example.com')).toBe(false);
    expect(isApiUrl('/api/v1/me', 'https://api.example.com')).toBe(false);
  });
});

describe('authInterceptor', () => {
  let http: HttpClient;
  let ctrl: HttpTestingController;
  const idToken = vi.fn();

  beforeEach(() => {
    idToken.mockReset();
    idToken.mockImplementation(async (force: boolean) => (force ? 'fresh' : 'cached'));
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        { provide: APP_CONFIG, useValue: { apiBaseUrl: '', firebase: {} } },
        { provide: AuthService, useValue: { idToken } },
      ],
    });
    http = TestBed.inject(HttpClient);
    ctrl = TestBed.inject(HttpTestingController);
  });

  afterEach(() => ctrl.verify());

  const flushMicrotasks = () => new Promise(r => setTimeout(r));

  it('adds the bearer token to API calls', async () => {
    const res = firstValueFrom(http.get('/api/v1/me'));
    await flushMicrotasks();
    const req = ctrl.expectOne('/api/v1/me');
    expect(req.request.headers.get('Authorization')).toBe('Bearer cached');
    req.flush({ ok: true });
    expect(await res).toEqual({ ok: true });
  });

  it('never sends the token to other hosts', async () => {
    const res = firstValueFrom(http.get('https://example.org/data'));
    const req = ctrl.expectOne('https://example.org/data');
    expect(req.request.headers.has('Authorization')).toBe(false);
    req.flush({});
    await res;
    expect(idToken).not.toHaveBeenCalled();
  });

  it('retries a 401 once with a refreshed token', async () => {
    const res = firstValueFrom(http.get('/api/v1/me'));
    await flushMicrotasks();
    ctrl.expectOne('/api/v1/me').flush({ title: 'Unauthorized' }, { status: 401, statusText: 'Unauthorized' });
    await flushMicrotasks();
    const retry = ctrl.expectOne('/api/v1/me');
    expect(retry.request.headers.get('Authorization')).toBe('Bearer fresh');
    retry.flush({ ok: 1 });
    expect(await res).toEqual({ ok: 1 });
  });

  it('does not retry when re-authentication is required', async () => {
    const res = firstValueFrom(http.delete('/api/v1/me'));
    await flushMicrotasks();
    ctrl.expectOne('/api/v1/me').flush({ type: 'https://careerforge.dev/problems/reauth-required' }, { status: 401, statusText: 'Unauthorized' });
    await expect(res).rejects.toMatchObject({ status: 401 });
    expect(idToken).toHaveBeenCalledTimes(1);
  });
});
