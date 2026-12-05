import { HttpClient, HttpHeaders, HttpResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { APP_CONFIG } from './config';
import {
  AiProvider, AiProviderRequest, AiStatus, ApplyResult, ExperienceSummary, GenerateRequest, GenerateResult, ImportSummary,
  ImportView, Job, Me, Profile, ProfileContent, ProfileSummary, ProviderTestResult, ResumeDocument, ResumeStyle,
  ResumeView, TemplateInfo, UserSettings, VersionView,
} from './models';

/** Typed client for the CareerForge API. All calls are user-scoped by the bearer token. */
@Injectable({ providedIn: 'root' })
export class Api {
  private readonly http = inject(HttpClient);
  private readonly base = inject(APP_CONFIG).apiBaseUrl + '/api/v1';

  url(path: string): string {
    return this.base + path;
  }

  // ---- account
  me(): Observable<Me> { return this.http.get<Me>(this.url('/me')); }
  updateSettings(patch: Partial<UserSettings> & { aiConsent?: boolean }): Observable<UserSettings> {
    return this.http.patch<UserSettings>(this.url('/me/settings'), patch);
  }
  exportData(): Observable<Blob> { return this.http.get(this.url('/me/export'), { responseType: 'blob' }); }
  deleteAccount(): Observable<void> { return this.http.delete<void>(this.url('/me')); }

  // ---- profiles
  profiles(): Observable<ProfileSummary[]> { return this.http.get<ProfileSummary[]>(this.url('/profiles')); }
  profile(id: string): Observable<Profile> { return this.http.get<Profile>(this.url(`/profiles/${id}`)); }
  createProfile(name: string, content: ProfileContent, master = true): Observable<Profile> {
    return this.http.post<Profile>(this.url('/profiles'), { name, master, content });
  }
  saveProfile(id: string, version: number, name: string, content: ProfileContent): Observable<Profile> {
    return this.http.put<Profile>(this.url(`/profiles/${id}`), { name, content },
      { headers: new HttpHeaders({ 'If-Match': `"${version}"` }) });
  }
  experience(id: string): Observable<ExperienceSummary> { return this.http.get<ExperienceSummary>(this.url(`/profiles/${id}/experience`)); }

  // ---- imports
  importResume(file: File, ai: boolean): Observable<ImportView> {
    const form = new FormData();
    form.append('file', file, file.name);
    return this.http.post<ImportView>(this.url(`/imports/resume?ai=${ai}`), form);
  }
  imports(): Observable<ImportSummary[]> { return this.http.get<ImportSummary[]>(this.url('/imports')); }
  importView(id: string): Observable<ImportView> { return this.http.get<ImportView>(this.url(`/imports/${id}`)); }
  requestAiExtraction(id: string): Observable<{ jobId: string }> {
    return this.http.post<{ jobId: string }>(this.url(`/imports/${id}/ai-extraction`), {});
  }
  applyImport(id: string, body: { mode: 'create' | 'merge'; profileId?: string; expectedVersion?: number; content?: ProfileContent }): Observable<ApplyResult> {
    return this.http.post<ApplyResult>(this.url(`/imports/${id}/apply`), body);
  }
  deleteImport(id: string): Observable<void> { return this.http.delete<void>(this.url(`/imports/${id}`)); }

  // ---- jobs
  job(id: string): Observable<Job> { return this.http.get<Job>(this.url(`/jobs/${id}`)); }
  cancelJob(id: string): Observable<Job> { return this.http.delete<Job>(this.url(`/jobs/${id}`)); }

  // ---- AI
  aiStatus(): Observable<AiStatus> { return this.http.get<AiStatus>(this.url('/ai/status')); }
  aiUsage(days = 30): Observable<any[]> { return this.http.get<any[]>(this.url(`/ai/usage?days=${days}`)); }
  aiProviders(): Observable<AiProvider[]> { return this.http.get<AiProvider[]>(this.url('/ai/providers')); }
  createAiProvider(req: AiProviderRequest): Observable<AiProvider> { return this.http.post<AiProvider>(this.url('/ai/providers'), req); }
  updateAiProvider(id: string, req: AiProviderRequest): Observable<AiProvider> { return this.http.put<AiProvider>(this.url(`/ai/providers/${id}`), req); }
  deleteAiProvider(id: string): Observable<void> { return this.http.delete<void>(this.url(`/ai/providers/${id}`)); }
  removeAiProviderKey(id: string): Observable<void> { return this.http.delete<void>(this.url(`/ai/providers/${id}/key`)); }
  testAiProvider(id: string): Observable<ProviderTestResult> { return this.http.post<ProviderTestResult>(this.url(`/ai/providers/${id}/test`), {}); }

  // ---- résumés
  templates(): Observable<{ templates: TemplateInfo[] }> { return this.http.get<{ templates: TemplateInfo[] }>(this.url('/templates')); }
  generate(req: GenerateRequest): Observable<GenerateResult> { return this.http.post<GenerateResult>(this.url('/resumes/generate'), req); }
  resumes(): Observable<ResumeView[]> { return this.http.get<ResumeView[]>(this.url('/resumes')); }
  resume(id: string): Observable<ResumeView> { return this.http.get<ResumeView>(this.url(`/resumes/${id}`)); }
  renameResume(id: string, name: string): Observable<ResumeView> { return this.http.patch<ResumeView>(this.url(`/resumes/${id}`), { name }); }
  deleteResume(id: string): Observable<void> { return this.http.delete<void>(this.url(`/resumes/${id}`)); }
  version(id: string, vid: string): Observable<VersionView> { return this.http.get<VersionView>(this.url(`/resumes/${id}/versions/${vid}`)); }
  saveVersion(id: string, parentVersionId: string, content: ResumeDocument, templateId: string, style: ResumeStyle): Observable<VersionView> {
    return this.http.post<VersionView>(this.url(`/resumes/${id}/versions`), { parentVersionId, content, templateId, style });
  }
  polish(id: string, vid: string): Observable<{ jobId: string }> { return this.http.post<{ jobId: string }>(this.url(`/resumes/${id}/versions/${vid}/polish`), {}); }
  previewUnsaved(content: ResumeDocument, templateId: string, style: ResumeStyle): Observable<string> {
    return this.http.post(this.url('/resumes/preview'), { content, templateId, style }, { responseType: 'text' });
  }
  export(id: string, vid: string, format: 'pdf' | 'docx'): Observable<{ blob: Blob; filename: string }> {
    return this.http.get(this.url(`/resumes/${id}/versions/${vid}/export?format=${format}`), { responseType: 'blob', observe: 'response' })
      .pipe(map((r: HttpResponse<Blob>) => ({ blob: r.body!, filename: filenameFrom(r.headers.get('Content-Disposition')) ?? `resume.${format}` })));
  }
}

export function filenameFrom(disposition: string | null): string | null {
  if (!disposition) return null;
  const star = /filename\*=UTF-8''([^;]+)/i.exec(disposition);
  if (star) return decodeURIComponent(star[1]);
  const plain = /filename="?([^";]+)"?/i.exec(disposition);
  return plain ? plain[1] : null;
}

/** Triggers a browser download for a blob. */
export function saveBlob(blob: Blob, filename: string): void {
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}
