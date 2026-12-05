import { HttpErrorResponse } from '@angular/common/http';
import { errorMessage, problemSlug } from './problem';

const problem = (status: number, body: object | null) => new HttpErrorResponse({ status, error: body });

describe('problem helpers', () => {
  it('extracts the slug from an RFC 9457 type URI', () => {
    expect(problemSlug(problem(409, { type: 'https://careerforge.dev/problems/version-conflict', title: 'Conflict' }))).toBe('version-conflict');
    expect(problemSlug(problem(500, null))).toBeNull();
    expect(problemSlug(new Error('x'))).toBeNull();
  });

  it('prefers field errors, then detail, then title', () => {
    expect(errorMessage(problem(400, { title: 'Invalid input', errors: { email: 'must be valid' } }))).toBe('Invalid input: email must be valid');
    expect(errorMessage(problem(422, { title: 'Bad file', detail: 'The PDF is encrypted.' }))).toBe('The PDF is encrypted.');
    expect(errorMessage(problem(404, { title: 'Not found' }))).toBe('Not found');
    expect(errorMessage(problem(502, null))).toBe('Request failed (HTTP 502).');
  });

  it('explains network failures and plain errors', () => {
    expect(errorMessage(problem(0, null))).toContain('could not be reached');
    expect(errorMessage(new Error('boom'))).toBe('boom');
    expect(errorMessage('weird')).toBe('Something went wrong.');
  });
});
