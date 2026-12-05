import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { Api } from '../../core/api.service';
import { ProfileSummary, ResumeView } from '../../core/models';
import { SessionStore } from '../../core/session.store';
import { Notify } from '../../core/notify.service';

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink, DatePipe, MatCardModule, MatButtonModule, MatIconModule, MatProgressBarModule],
  template: `
  <div class="page">
    <div class="page-header"><h1>Welcome back</h1></div>
    @if (loading()) { <mat-progress-bar mode="indeterminate" /> }
    @else {
      <div class="grid-2">
        <mat-card appearance="outlined">
          <mat-card-header><mat-card-title>Your profile</mat-card-title></mat-card-header>
          <mat-card-content>
            @if (master(); as p) {
              <p class="big">{{ p.completeness.percent }}% complete</p>
              <mat-progress-bar mode="determinate" [value]="p.completeness.percent" aria-label="Profile completeness" />
              @if (p.completeness.missing.length) {
                <p class="muted">Missing: {{ p.completeness.missing.join(', ') }}</p>
              }
              @if (p.completeness.unconfirmedFacts > 0) {
                <p><span class="badge-unconfirmed"><mat-icon inline>help</mat-icon>{{ p.completeness.unconfirmedFacts }} imported facts to confirm</span></p>
              }
            } @else {
              <p>You have no profile yet. Import an existing résumé or start from scratch.</p>
            }
          </mat-card-content>
          <mat-card-actions>
            @if (master()) { <a mat-button routerLink="/profile">Edit profile</a> }
            <a mat-button routerLink="/import">Import résumé</a>
            @if (!master()) { <a mat-button routerLink="/profile">Start from scratch</a> }
          </mat-card-actions>
        </mat-card>

        <mat-card appearance="outlined">
          <mat-card-header><mat-card-title>Résumés</mat-card-title></mat-card-header>
          <mat-card-content>
            @for (r of resumes().slice(0, 5); track r.id) {
              <a class="resume-row" [routerLink]="['/resumes', r.id]">
                <mat-icon>description</mat-icon><span class="grow">{{ r.name }}</span>
                <span class="muted">{{ r.updatedAt | date: 'mediumDate' }}</span>
              </a>
            } @empty {
              <p class="muted">No résumés yet.</p>
            }
          </mat-card-content>
          <mat-card-actions>
            <a mat-flat-button routerLink="/resumes" [queryParams]="{ new: 1 }" [disabled]="!master()">Create résumé</a>
            @if (resumes().length) { <a mat-button routerLink="/resumes">All résumés</a> }
          </mat-card-actions>
        </mat-card>

        <mat-card appearance="outlined">
          <mat-card-header><mat-card-title>AI assistance</mat-card-title></mat-card-header>
          <mat-card-content>
            @if (session.aiUsable()) {
              <p><mat-icon inline>check_circle</mat-icon> AI features are ready.</p>
            } @else {
              <p class="muted">AI is optional. Everything works without it.</p>
              <ul class="muted">
                @if (!session.me()?.emailVerified) { <li>Verify your e-mail address</li> }
                @if (!session.ai()?.consentGiven) { <li>Review the AI data-flow notice</li> }
                @if (!session.ai()?.providerConfigured) { <li>Add an AI provider (your own API key)</li> }
              </ul>
            }
          </mat-card-content>
          <mat-card-actions><a mat-button routerLink="/settings">AI settings</a></mat-card-actions>
        </mat-card>
      </div>
    }
  </div>`,
  styles: `
    .big { font: var(--mat-sys-headline-medium); margin: 0 0 8px; }
    .resume-row { display: flex; gap: 8px; align-items: center; padding: 6px 0; color: inherit; text-decoration: none; }
    .resume-row:hover { color: var(--mat-sys-primary); }
  `,
})
export class DashboardPage {
  private readonly api = inject(Api);
  private readonly notify = inject(Notify);
  readonly session = inject(SessionStore);
  readonly loading = signal(true);
  readonly master = signal<ProfileSummary | null>(null);
  readonly resumes = signal<ResumeView[]>([]);

  constructor() {
    forkJoin([this.api.profiles(), this.api.resumes()]).subscribe({
      next: ([profiles, resumes]) => {
        this.master.set(profiles.find(p => p.master) ?? profiles[0] ?? null);
        this.resumes.set(resumes);
        this.loading.set(false);
      },
      error: e => { this.notify.error(e); this.loading.set(false); },
    });
  }
}
