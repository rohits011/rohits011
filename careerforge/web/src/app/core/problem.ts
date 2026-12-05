import { HttpErrorResponse } from '@angular/common/http';

/** RFC 9457 problem details as returned by the API. */
export interface Problem { type?: string; title?: string; status?: number; detail?: string; errors?: Record<string, string>; }

/** The short slug of a problem type, e.g. "ai-consent-required". */
export function problemSlug(err: unknown): string | null {
  const p = asProblem(err);
  return p?.type ? p.type.replace(/^.*\/problems\//, '') : null;
}

export function asProblem(err: unknown): Problem | null {
  if (err instanceof HttpErrorResponse) {
    if (err.error && typeof err.error === 'object') return { status: err.status, ...(err.error as Problem) };
    return { status: err.status };
  }
  return null;
}

/** A human-readable message for any error, preferring the server's explanation. */
export function errorMessage(err: unknown): string {
  const p = asProblem(err);
  if (p) {
    if (p.status === 0) return 'The server could not be reached. Check your connection and try again.';
    if (p.errors && Object.keys(p.errors).length) {
      return `${p.title ?? 'Invalid input'}: ` + Object.entries(p.errors).map(([f, m]) => `${f} ${m}`).join('; ');
    }
    if (p.detail) return p.detail;
    if (p.title) return p.title;
    return `Request failed (HTTP ${p.status}).`;
  }
  if (err instanceof Error) return err.message;
  return 'Something went wrong.';
}
