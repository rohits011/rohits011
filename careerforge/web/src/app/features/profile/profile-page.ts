import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatCardModule } from '@angular/material/card';
import { Api } from '../../core/api.service';
import { ExperienceSummary, Profile, ProfileContent, emptyProfile, normalizeProfile } from '../../core/models';
import { Notify } from '../../core/notify.service';
import { problemSlug } from '../../core/problem';
import { ProfileEditor } from './profile-editor';

@Component({
  selector: 'app-profile-page',
  imports: [RouterLink, MatButtonModule, MatIconModule, MatProgressBarModule, MatCardModule, ProfileEditor],
  template: `
  <div class="page">
    <div class="page-header">
      <h1>Master profile</h1>
      <div class="row">
        @if (profile(); as p) { <span class="muted">{{ p.completeness.percent }}% complete · revision {{ p.revision }}</span> }
        @if (experience(); as x) { <span class="muted">· {{ years(x) }} experience{{ x.approximate ? ' (approx.)' : '' }}</span> }
        <button mat-flat-button (click)="save()" [disabled]="saving() || !dirty() || !content()">
          <mat-icon>save</mat-icon>{{ saving() ? 'Saving…' : dirty() ? 'Save changes' : 'Saved' }}
        </button>
      </div>
    </div>
    @if (loading()) { <mat-progress-bar mode="indeterminate" /> }
    @if (conflict()) {
      <div class="error-box row">
        <span class="grow">This profile was changed elsewhere (another tab or device). Reload to get the latest version; your unsaved edits here will be lost.</span>
        <button mat-stroked-button (click)="load()">Reload</button>
      </div>
    }
    @if (!loading() && !content()) {
      <mat-card appearance="outlined"><mat-card-content>
        <p>You don't have a profile yet.</p>
        <div class="row">
          <a mat-flat-button routerLink="/import"><mat-icon>upload_file</mat-icon>Import an existing résumé</a>
          <button mat-stroked-button (click)="startEmpty()">Start from scratch</button>
        </div>
      </mat-card-content></mat-card>
    }
    @if (content(); as c) {
      <app-profile-editor [content]="c" (changed)="dirty.set(true)" />
    }
  </div>`,
})
export class ProfilePage {
  private readonly api = inject(Api);
  private readonly notify = inject(Notify);
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly dirty = signal(false);
  readonly conflict = signal(false);
  readonly profile = signal<Profile | null>(null);
  readonly content = signal<ProfileContent | null>(null);
  readonly experience = signal<ExperienceSummary | null>(null);

  constructor() {
    void this.load();
  }

  async load(): Promise<void> {
    this.loading.set(true);
    this.conflict.set(false);
    try {
      const list = await firstValueFrom(this.api.profiles());
      const master = list.find(p => p.master) ?? list[0];
      if (master) this.setProfile(await firstValueFrom(this.api.profile(master.id)));
      else { this.profile.set(null); this.content.set(null); }
    } catch (e) {
      this.notify.error(e);
    } finally {
      this.loading.set(false);
    }
  }

  startEmpty(): void {
    this.content.set(emptyProfile());
    this.dirty.set(true);
  }

  async save(): Promise<void> {
    const c = this.content();
    if (!c) return;
    this.saving.set(true);
    try {
      const p = this.profile();
      const saved = p
        ? await firstValueFrom(this.api.saveProfile(p.id, p.version, p.name, c))
        : await firstValueFrom(this.api.createProfile('Master profile', c, true));
      this.setProfile(saved);
      this.notify.info('Profile saved.');
    } catch (e) {
      if (e instanceof HttpErrorResponse && problemSlug(e) === 'version-conflict') this.conflict.set(true);
      else this.notify.error(e);
    } finally {
      this.saving.set(false);
    }
  }

  private setProfile(p: Profile): void {
    this.profile.set(p);
    this.content.set(normalizeProfile(structuredClone(p.content)));
    this.dirty.set(false);
    this.api.experience(p.id).subscribe({ next: x => this.experience.set(x), error: () => this.experience.set(null) });
  }

  years(x: ExperienceSummary): string {
    const y = Math.floor(x.totalMonths / 12), m = x.totalMonths % 12;
    return `${y} yr${y === 1 ? '' : 's'}${m ? ` ${m} mo` : ''}`;
  }
}
