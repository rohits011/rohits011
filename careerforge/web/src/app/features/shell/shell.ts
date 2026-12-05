import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { AuthService } from '../../core/auth.service';
import { SessionStore } from '../../core/session.store';
import { Notify } from '../../core/notify.service';

@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, MatToolbarModule, MatButtonModule, MatIconModule, MatMenuModule,
    MatProgressBarModule],
  templateUrl: './shell.html',
  styleUrl: './shell.scss',
})
export class Shell {
  readonly auth = inject(AuthService);
  readonly session = inject(SessionStore);
  private readonly router = inject(Router);
  private readonly notify = inject(Notify);
  readonly loading = signal(true);
  readonly loadError = signal(false);

  readonly nav = [
    { path: '/', label: 'Dashboard', icon: 'dashboard', exact: true },
    { path: '/profile', label: 'Profile', icon: 'badge', exact: false },
    { path: '/import', label: 'Import', icon: 'upload_file', exact: false },
    { path: '/resumes', label: 'Résumés', icon: 'description', exact: false },
    { path: '/settings', label: 'Settings', icon: 'settings', exact: false },
  ];

  constructor() {
    void this.init();
  }

  async init(): Promise<void> {
    this.loading.set(true);
    this.loadError.set(false);
    try {
      await this.session.load();
    } catch (e) {
      this.loadError.set(true);
      this.notify.error(e);
    } finally {
      this.loading.set(false);
    }
  }

  async resendVerification(): Promise<void> {
    try {
      await this.auth.resendVerification();
      this.notify.info('Verification e-mail sent. Open the link, then choose "I have verified".');
    } catch (e) {
      this.notify.error(e);
    }
  }

  async verified(): Promise<void> {
    await this.auth.refresh();
    await this.session.load();
    if (!this.session.me()?.emailVerified) this.notify.info('Your e-mail is not verified yet.');
  }

  async signOut(): Promise<void> {
    await this.auth.signOut();
    this.session.clear();
    await this.router.navigateByUrl('/login');
  }
}
