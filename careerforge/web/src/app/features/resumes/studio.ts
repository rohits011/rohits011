import { Component, DestroyRef, computed, effect, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { HttpErrorResponse } from '@angular/common/http';
import { Subject, Subscription, debounceTime, firstValueFrom, switchMap, catchError, of } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSliderModule } from '@angular/material/slider';
import { MatExpansionModule } from '@angular/material/expansion';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatMenuModule } from '@angular/material/menu';
import { Api, saveBlob } from '../../core/api.service';
import { JobsService } from '../../core/jobs.service';
import { Job, ResumeBullet, ResumeDocument, ResumeItem, ResumeStyle, ResumeView, TemplateInfo, VersionView } from '../../core/models';
import { Notify } from '../../core/notify.service';
import { SessionStore } from '../../core/session.store';

const ORIGIN_LABEL: Record<string, string> = { generated: 'Generated', edited: 'Edited', imported: 'Imported', optimized: 'Optimized' };

/**
 * Résumé studio: edit a version's wording, order and style with a live preview, save it as a new version, polish it with
 * AI, and export PDF/DOCX. Saved versions are immutable; every save creates a new one.
 */
@Component({
  selector: 'app-studio',
  imports: [FormsModule, RouterLink, DatePipe, MatButtonModule, MatIconModule, MatFormFieldModule, MatInputModule,
    MatSelectModule, MatSliderModule, MatExpansionModule, MatProgressBarModule, MatTooltipModule, MatMenuModule],
  templateUrl: './studio.html',
  styleUrl: './studio.scss',
})
export class StudioPage {
  readonly id = input.required<string>();
  /** Query parameter: version to open (defaults to the current one). */
  readonly v = input<string>();
  /** Query parameter: a polish job started by generation. */
  readonly job$ = input<string | undefined>(undefined, { alias: 'job' });

  private readonly api = inject(Api);
  private readonly jobs = inject(JobsService);
  private readonly notify = inject(Notify);
  private readonly router = inject(Router);
  private readonly sanitizer = inject(DomSanitizer);
  private readonly destroyRef = inject(DestroyRef);
  readonly session = inject(SessionStore);

  readonly resume = signal<ResumeView | null>(null);
  readonly version = signal<VersionView | null>(null);
  readonly doc = signal<ResumeDocument | null>(null);
  readonly templateId = signal('classic');
  readonly style = signal<ResumeStyle>({});
  readonly templates = signal<TemplateInfo[]>([]);
  readonly dirty = signal(false);
  readonly saving = signal(false);
  readonly exporting = signal<string | null>(null);
  readonly preview = signal<SafeHtml | null>(null);
  readonly previewing = signal(false);
  readonly job = signal<Job | null>(null);
  readonly warnings = signal<string[]>((history.state?.warnings as string[] | undefined) ?? []);
  readonly versions = computed(() => [...(this.resume()?.versions ?? [])].sort((a, b) => b.versionNo - a.versionNo));
  readonly originLabel = ORIGIN_LABEL;

  private readonly changes = new Subject<void>();
  private jobSub?: Subscription;
  private loadedKey = '';

  constructor() {
    this.api.templates().subscribe({ next: t => this.templates.set(t.templates), error: () => {} });
    this.changes.pipe(
      debounceTime(400),
      switchMap(() => {
        const d = this.doc();
        if (!d) return of(null);
        this.previewing.set(true);
        return this.api.previewUnsaved(d, this.templateId(), this.style()).pipe(catchError(e => { this.notify.error(e); return of(null); }));
      }),
      takeUntilDestroyed(),
    ).subscribe(html => {
      this.previewing.set(false);
      // The HTML comes from our own renderer (all values escaped) and is shown in a sandboxed iframe without scripts.
      if (html != null) this.preview.set(this.sanitizer.bypassSecurityTrustHtml(html));
    });
    effect(() => {
      const key = `${this.id()}|${this.v() ?? ''}`;
      if (key !== this.loadedKey) { this.loadedKey = key; void this.load(this.id(), this.v()); }
    });
    effect(() => {
      const j = this.job$();
      if (j) this.watch(j);
    });
    const beforeUnload = (e: BeforeUnloadEvent) => { if (this.dirty()) e.preventDefault(); };
    window.addEventListener('beforeunload', beforeUnload);
    this.destroyRef.onDestroy(() => { window.removeEventListener('beforeunload', beforeUnload); this.jobSub?.unsubscribe(); });
  }

  private async load(id: string, versionId?: string): Promise<void> {
    try {
      const r = await firstValueFrom(this.api.resume(id));
      this.resume.set(r);
      const vid = versionId ?? r.currentVersionId;
      if (!vid) return;
      const v = await firstValueFrom(this.api.version(id, vid));
      this.version.set(v);
      this.doc.set(structuredClone(v.content));
      this.templateId.set(v.templateId);
      this.style.set({ ...v.style });
      this.dirty.set(false);
      this.changes.next();
    } catch (e) {
      this.notify.error(e);
      if (e instanceof HttpErrorResponse && e.status === 404) await this.router.navigate(['/resumes']);
    }
  }

  // ---- editing
  changed(): void {
    this.dirty.set(true);
    this.changes.next();
  }

  setTemplate(t: string): void { this.templateId.set(t); this.changed(); }
  setStyle<K extends keyof ResumeStyle>(k: K, value: ResumeStyle[K]): void { this.style.update(s => ({ ...s, [k]: value })); this.changed(); }

  move<T>(list: T[], i: number, delta: number): void {
    const j = i + delta;
    if (j < 0 || j >= list.length) return;
    [list[i], list[j]] = [list[j], list[i]];
    this.changed();
  }

  removeAt<T>(list: T[], i: number): void { list.splice(i, 1); this.changed(); }

  addBullet(item: ResumeItem): void {
    item.bullets.push({ text: '', factIds: [], userAuthored: true });
    this.changed();
  }

  isOwnWording(b: ResumeBullet): boolean { return b.userAuthored || b.factIds.length === 0; }

  // ---- versions
  async selectVersion(vid: string): Promise<void> {
    if (vid === this.version()?.id) return;
    if (this.dirty() && !confirm('Discard unsaved changes?')) return;
    this.dirty.set(false);
    await this.router.navigate([], { queryParams: { v: vid }, replaceUrl: true });
  }

  discard(): void {
    const v = this.version();
    if (!v) return;
    this.doc.set(structuredClone(v.content));
    this.templateId.set(v.templateId);
    this.style.set({ ...v.style });
    this.dirty.set(false);
    this.changes.next();
  }

  async save(): Promise<void> {
    const r = this.resume(), v = this.version(), d = this.doc();
    if (!r || !v || !d) return;
    const empty = d.sections.some(s => s.items.some(it => it.bullets.some(b => !b.text.trim())));
    if (empty) { this.notify.info('Remove or fill in empty bullet points first.'); return; }
    this.saving.set(true);
    try {
      const saved = await firstValueFrom(this.api.saveVersion(r.id, v.id, d, this.templateId(), this.style()));
      this.dirty.set(false);
      this.notify.info(`Saved as version ${saved.versionNo}.`);
      await this.router.navigate([], { queryParams: { v: saved.id }, replaceUrl: true });
    } catch (e) {
      this.notify.error(e);
    } finally {
      this.saving.set(false);
    }
  }

  async polish(): Promise<void> {
    const r = this.resume(), v = this.version();
    if (!r || !v) return;
    if (this.dirty()) { this.notify.info('Save your changes first; AI polish works on a saved version.'); return; }
    try {
      const { jobId } = await firstValueFrom(this.api.polish(r.id, v.id));
      this.watch(jobId);
    } catch (e) {
      this.notify.error(e);
    }
  }

  private watch(jobId: string): void {
    this.jobSub?.unsubscribe();
    this.jobSub = this.jobs.watch(jobId).subscribe({
      next: async j => {
        this.job.set(j);
        if (j.status !== 'succeeded') return;
        const res = j.result ?? {};
        this.notify.info(polishMessage(res));
        this.job.set(null);
        if (res.versionId) {
          this.dirty.set(false);
          this.loadedKey = '';
          await this.router.navigate([], { queryParams: { v: res.versionId, job: null }, replaceUrl: true });
        }
      },
      error: e => { this.job.set(null); this.notify.error(e); },
    });
  }

  jobRunning(): boolean {
    const j = this.job();
    return !!j && (j.status === 'queued' || j.status === 'running');
  }

  async export(format: 'pdf' | 'docx'): Promise<void> {
    const r = this.resume(), v = this.version();
    if (!r || !v) return;
    this.exporting.set(format);
    try {
      const { blob, filename } = await firstValueFrom(this.api.export(r.id, v.id, format));
      saveBlob(blob, filename);
    } catch (e) {
      this.notify.error(e);
    } finally {
      this.exporting.set(null);
    }
  }
}

/** Summarises a polish job result; it reports only what actually changed. */
export function polishMessage(res: { bulletsRewritten?: number; bulletsKeptOriginal?: number; summaryWritten?: boolean; rejected?: string[] }): string {
  const parts = [res.bulletsRewritten ? `${res.bulletsRewritten} bullet(s) reworded` : 'no bullet wording changed'];
  if (res.bulletsKeptOriginal) parts.push(`${res.bulletsKeptOriginal} kept as written`);
  if (res.summaryWritten) parts.push('summary written');
  let msg = `AI polish finished: ${parts.join(', ')}.`;
  const n = res.rejected?.length ?? 0;
  if (n) msg += ` ${n} suggestion(s) were rejected because they added details not in your profile.`;
  return msg;
}
