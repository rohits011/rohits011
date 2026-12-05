import { Injectable, computed, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { Api } from './api.service';
import { AiStatus, Me } from './models';

/** Account state shared across pages: the server's view of the user, settings and AI availability. */
@Injectable({ providedIn: 'root' })
export class SessionStore {
  private readonly api = inject(Api);
  readonly me = signal<Me | null>(null);
  readonly ai = signal<AiStatus | null>(null);
  readonly aiUsable = computed(() => !!this.ai()?.usable && !!this.me()?.emailVerified);

  async load(): Promise<void> {
    const [me, ai] = await Promise.all([firstValueFrom(this.api.me()), firstValueFrom(this.api.aiStatus())]);
    this.me.set(me);
    this.ai.set(ai);
    applyTheme(me.settings.theme);
  }

  async refreshAi(): Promise<void> {
    this.ai.set(await firstValueFrom(this.api.aiStatus()));
  }

  clear(): void {
    this.me.set(null);
    this.ai.set(null);
  }
}

export function applyTheme(theme: 'system' | 'light' | 'dark'): void {
  const root = document.documentElement;
  if (theme === 'system') root.removeAttribute('data-theme');
  else root.setAttribute('data-theme', theme);
}
