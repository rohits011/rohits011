import { Component, DestroyRef, computed, effect, inject, input, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { Subscription, firstValueFrom } from 'rxjs';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatRadioModule } from '@angular/material/radio';
import { MatCardModule } from '@angular/material/card';
import { MatExpansionModule } from '@angular/material/expansion';
import { MatTooltipModule } from '@angular/material/tooltip';
import { Api } from '../../core/api.service';
import { JobsService } from '../../core/jobs.service';
import { ImportSummary, ImportView, Job, ProfileContent, ProfileSummary, normalizeProfile } from '../../core/models';
import { Notify } from '../../core/notify.service';
import { errorMessage, problemSlug } from '../../core/problem';
import { SessionStore } from '../../core/session.store';
import { ProfileEditor } from '../profile/profile-editor';

const ACCEPT = '.pdf,.docx,application/pdf,application/vnd.openxmlformats-officedocument.wordprocessingml.document';
const MAX_BYTES = 5 * 1024 * 1024;

/** Upload a résumé, review what was extracted, correct it, then create or merge into the master profile. */
@Component({
  selector: 'app-import-page',
  imports: [FormsModule, RouterLink, DatePipe, DecimalPipe, MatButtonModule, MatIconModule, MatProgressBarModule,
    MatSlideToggleModule, MatRadioModule, MatCardModule, MatExpansionModule, MatTooltipModule, ProfileEditor],
  templateUrl: './import-page.html',
  styleUrl: './import-page.scss',
})
export class ImportPage {
  /** Route parameter: the import being reviewed. */
  readonly id = input<string>();
  /** Query parameter: a background extraction job started by the upload. */
  readonly job$ = input<string | undefined>(undefined, { alias: 'job' });

  private readonly api = inject(Api);
  private readonly jobs = inject(JobsService);
  private readonly notify = inject(Notify);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  readonly session = inject(SessionStore);

  readonly accept = ACCEPT;
  readonly useAi = signal(false);
  readonly dragging = signal(false);
  readonly uploading = signal(false);
  readonly uploadError = signal<string | null>(null);
  readonly history = signal<ImportSummary[]>([]);

  readonly view = signal<ImportView | null>(null);
  readonly draft = signal<ProfileContent | null>(null);
  readonly loading = signal(false);
  readonly job = signal<Job | null>(null);
  readonly profiles = signal<ProfileSummary[]>([]);
  readonly master = computed(() => this.profiles().find(p => p.master) ?? null);
  readonly mode = signal<'merge' | 'create'>('merge');
  readonly applying = signal(false);
  private jobSub?: Subscription;

  constructor() {
    effect(() => {
      const id = this.id();
      this.jobSub?.unsubscribe();
      this.job.set(null);
      if (id) void this.loadImport(id);
      else { this.view.set(null); this.draft.set(null); this.loadHistory(); }
    });
    this.destroyRef.onDestroy(() => this.jobSub?.unsubscribe());
  }

  // ---- upload
  onDrop(ev: DragEvent): void {
    ev.preventDefault();
    this.dragging.set(false);
    const f = ev.dataTransfer?.files?.[0];
    if (f) void this.upload(f);
  }

  onPick(ev: Event): void {
    const el = ev.target as HTMLInputElement;
    const f = el.files?.[0];
    el.value = '';
    if (f) void this.upload(f);
  }

  async upload(file: File): Promise<void> {
    this.uploadError.set(null);
    const name = file.name.toLowerCase();
    if (!name.endsWith('.pdf') && !name.endsWith('.docx')) {
      this.uploadError.set('Only PDF and DOCX files are supported. Save .doc files as .docx first.');
      return;
    }
    if (file.size > MAX_BYTES) {
      this.uploadError.set('The file is larger than 5 MB.');
      return;
    }
    this.uploading.set(true);
    try {
      const v = await firstValueFrom(this.api.importResume(file, this.useAi() && this.session.aiUsable()));
      await this.router.navigate(['/import', v.id], { queryParams: v.jobId ? { job: v.jobId } : {} });
    } catch (e) {
      this.uploadError.set(errorMessage(e));
    } finally {
      this.uploading.set(false);
    }
  }

  loadHistory(): void {
    this.api.imports().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: h => this.history.set(h),
      error: e => this.notify.error(e),
    });
  }

  async deleteImport(id: string, ev?: Event): Promise<void> {
    ev?.stopPropagation();
    if (!confirm('Delete this import and its stored file?')) return;
    try {
      await firstValueFrom(this.api.deleteImport(id));
      if (this.id() === id) await this.router.navigate(['/import']);
      else this.history.update(h => h.filter(x => x.id !== id));
    } catch (e) {
      this.notify.error(e);
    }
  }

  // ---- review
  private async loadImport(id: string): Promise<void> {
    this.loading.set(true);
    try {
      const [v, profiles] = await Promise.all([firstValueFrom(this.api.importView(id)), firstValueFrom(this.api.profiles())]);
      this.profiles.set(profiles);
      this.mode.set(profiles.some(p => p.master) ? 'merge' : 'create');
      this.setView(v);
      const jobId = v.jobId ?? this.job$();
      if (jobId) this.watch(jobId);
    } catch (e) {
      this.notify.error(e);
      if (e instanceof HttpErrorResponse && e.status === 404) await this.router.navigate(['/import']);
    } finally {
      this.loading.set(false);
    }
  }

  private setView(v: ImportView): void {
    this.view.set(v);
    this.draft.set(v.draft ? normalizeProfile(structuredClone(v.draft)) : null);
  }

  async runAi(): Promise<void> {
    const v = this.view();
    if (!v) return;
    try {
      const { jobId } = await firstValueFrom(this.api.requestAiExtraction(v.id));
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
        if (j.status === 'succeeded') {
          const v = this.view();
          if (v) this.setView(await firstValueFrom(this.api.importView(v.id)));
          this.notify.info('AI extraction finished. Review the result before applying it.');
          this.job.set(null);
        }
      },
      error: e => { this.job.set(null); this.notify.error(e); },
    });
  }

  jobRunning(): boolean {
    const j = this.job();
    return !!j && (j.status === 'queued' || j.status === 'running');
  }

  async apply(): Promise<void> {
    const v = this.view(), d = this.draft();
    if (!v || !d) return;
    const m = this.master();
    const mode = m ? this.mode() : 'create';
    this.applying.set(true);
    try {
      const r = await firstValueFrom(this.api.applyImport(v.id, mode === 'merge' && m
        ? { mode, profileId: m.id, expectedVersion: m.version, content: d }
        : { mode: 'create', content: d }));
      this.notify.info(mode === 'merge'
        ? `Merged: ${r.itemsAdded} item(s) added, ${r.duplicatesSkipped} duplicate(s) skipped.`
        : 'Profile created from the import.');
      await this.router.navigate(['/profile']);
    } catch (e) {
      if (e instanceof HttpErrorResponse && problemSlug(e) === 'version-conflict') {
        this.notify.info('Your profile changed meanwhile. Reloaded it; apply again.');
        this.profiles.set(await firstValueFrom(this.api.profiles()));
      } else {
        this.notify.error(e);
      }
    } finally {
      this.applying.set(false);
    }
  }
}
