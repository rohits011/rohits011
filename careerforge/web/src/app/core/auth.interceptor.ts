import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, from, switchMap, throwError } from 'rxjs';
import { AuthService } from './auth.service';
import { APP_CONFIG } from './config';

/**
 * Adds the Firebase ID token to API calls only (never to third-party URLs). On a 401 that is not a
 * "re-authentication required" problem, retries once with a force-refreshed token.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const cfg = inject(APP_CONFIG);
  if (!isApiUrl(req.url, cfg.apiBaseUrl)) return next(req);

  const withToken = (force: boolean) =>
    from(auth.idToken(force)).pipe(
      switchMap(token => next(token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req)),
    );

  return withToken(false).pipe(
    catchError((err: unknown) => {
      const reauth = err instanceof HttpErrorResponse && String(err.error?.type ?? '').endsWith('/reauth-required');
      if (err instanceof HttpErrorResponse && err.status === 401 && !reauth) return withToken(true);
      return throwError(() => err);
    }),
  );
};

export function isApiUrl(url: string, apiBaseUrl: string): boolean {
  if (apiBaseUrl) return url.startsWith(apiBaseUrl + '/api/');
  return url.startsWith('/api/');
}
