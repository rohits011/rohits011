import { Component, inject, input, signal, effect } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatMenuModule } from '@angular/material/menu';
import { Api } from '../../core/api.service';
import { GenerateRequest, ProfileSummary, ResumeView, TemplateInfo } from '../../core/models';
import { Notify } from '../../core/notify.service';
import { errorMessage } from '../../core/problem';
import { SessionStore } from '../../core/session.store';

/** Lists the user's résumés and creates new ones from the master profile. */
@Component({
  selector: 'app-resume-list',
  imports: [FormsModule, RouterLink, DatePipe, MatButtonModule, MatIconModule, MatCardModule, MatFormFieldModule,
    MatInputModule, MatSelectModule, MatCheckboxModule, MatProgressBarModule, MatMenuModule],
  templateUrl: './resume-list.html',
  styleUrl: './resume-list.scss',
})
export class ResumeListPage {
  /** Query parameter `?new=1` opens the generate form. */
  readonly new = input<string>();

  private readonly api = inject(Api);
  private readonly notify = inject(Notify);
  private readonly router = inject(Router);
  readonly session = inject(SessionStore);

  readonly loading = signal(true);
  readonly resumes = signal<ResumeView[]>([]);
  readonly profiles = signal<ProfileSummary[]>([]);
  readonly templates = signal<TemplateInfo[]>([]);
  readonly showForm = signal(false);
  readonly generating = signal(false);
  readonly formError = signal<string | null>(null);
  readonly req: GenerateRequest = { profileId: '', name: '', targetTitle: '', targetCompany: '', length: 'one_page', templateId: 'classic', ai: false };

  constructor() {
    effect(() => { if (this.new()) this.showForm.set(true); });
    void this.load();
  }

  async load(): Promise<void> {
    this.loading.set(true);
    try {
      const [resumes, profiles, t] = await Promise.all([
        firstValueFrom(this.api.resumes()), firstValueFrom(this.api.profiles()), firstValueFrom(this.api.templates())]);
      this.resumes.set(resumes);
      this.profiles.set(profiles);
      this.templates.set(t.templates);
      this.req.profileId = (profiles.find(p => p.master) ?? profiles[0])?.id ?? '';
    } catch (e) {
      this.notify.error(e);
    } finally {
      this.loading.set(false);
    }
  }

  async generate(): Promise<void> {
    this.formError.set(null);
    if (!this.req.profileId) { this.formError.set('Create your profile first.'); return; }
    this.generating.set(true);
    try {
      const body: GenerateRequest = {
        ...this.req,
        name: this.req.name?.trim() || null,
        targetTitle: this.req.targetTitle?.trim() || null,
        targetCompany: this.req.targetCompany?.trim() || null,
        ai: !!this.req.ai && this.session.aiUsable(),
      };
      const r = await firstValueFrom(this.api.generate(body));
      await this.router.navigate(['/resumes', r.resume.id], {
        queryParams: r.jobId ? { job: r.jobId } : {},
        state: { warnings: r.warnings, pageCount: r.pageCount },
      });
    } catch (e) {
      this.formError.set(errorMessage(e));
    } finally {
      this.generating.set(false);
    }
  }

  async rename(r: ResumeView): Promise<void> {
    const name = prompt('New name', r.name)?.trim();
    if (!name || name === r.name) return;
    try {
      const updated = await firstValueFrom(this.api.renameResume(r.id, name));
      this.resumes.update(list => list.map(x => (x.id === r.id ? { ...x, name: updated.name } : x)));
    } catch (e) {
      this.notify.error(e);
    }
  }

  async remove(r: ResumeView): Promise<void> {
    if (!confirm(`Delete “${r.name}” and all its versions?`)) return;
    try {
      await firstValueFrom(this.api.deleteResume(r.id));
      this.resumes.update(list => list.filter(x => x.id !== r.id));
    } catch (e) {
      this.notify.error(e);
    }
  }
}
