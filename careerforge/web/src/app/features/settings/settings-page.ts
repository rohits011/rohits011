import { Component, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatTooltipModule } from '@angular/material/tooltip';
import { Api, saveBlob } from '../../core/api.service';
import { AuthService, authErrorMessage } from '../../core/auth.service';
import { AiProvider, AiProviderRequest, ProviderTestResult, UserSettings } from '../../core/models';
import { Notify } from '../../core/notify.service';
import { errorMessage, problemSlug } from '../../core/problem';
import { SessionStore, applyTheme } from '../../core/session.store';

interface ProviderForm extends AiProviderRequest { id?: string; hasKey?: boolean; keyLast4?: string | null; }

const PRESETS: Record<string, Partial<AiProviderRequest>> = {
  openai: { displayName: 'OpenAI', baseUrl: 'https://api.openai.com/v1', supportsJsonSchema: true },
  openrouter: { displayName: 'OpenRouter', baseUrl: 'https://openrouter.ai/api/v1', supportsJsonSchema: false },
  groq: { displayName: 'Groq', baseUrl: 'https://api.groq.com/openai/v1', supportsJsonSchema: false },
  custom: { displayName: '', baseUrl: 'https://', supportsJsonSchema: false },
};

/** Account settings: appearance, AI consent and providers (BYOK), usage, data export and account deletion. */
@Component({
  selector: 'app-settings-page',
  imports: [FormsModule, DatePipe, DecimalPipe, MatButtonModule, MatIconModule, MatCardModule, MatFormFieldModule,
    MatInputModule, MatSelectModule, MatSlideToggleModule, MatButtonToggleModule, MatTooltipModule],
  templateUrl: './settings-page.html',
  styleUrl: './settings-page.scss',
})
export class SettingsPage {
  private readonly api = inject(Api);
  private readonly auth = inject(AuthService);
  private readonly notify = inject(Notify);
  private readonly router = inject(Router);
  readonly session = inject(SessionStore);

  readonly providers = signal<AiProvider[]>([]);
  readonly usage = signal<Record<string, any>[]>([]);
  readonly form = signal<ProviderForm | null>(null);
  readonly savingProvider = signal(false);
  readonly testing = signal<string | null>(null);
  readonly testResults = signal<Record<string, ProviderTestResult>>({});
  readonly reauthFor = signal<'export' | 'delete' | null>(null);
  readonly password = signal('');
  readonly busy = signal(false);
  readonly deleteConfirm = signal('');
  readonly presets = Object.keys(PRESETS);

  constructor() {
    void this.load();
  }

  async load(): Promise<void> {
    try {
      const [p, u] = await Promise.all([firstValueFrom(this.api.aiProviders()), firstValueFrom(this.api.aiUsage(30))]);
      this.providers.set(p);
      this.usage.set(u);
    } catch (e) {
      this.notify.error(e);
    }
  }

  // ---- settings
  async patch(p: Partial<UserSettings> & { aiConsent?: boolean }): Promise<void> {
    try {
      const s = await firstValueFrom(this.api.updateSettings(p));
      const me = this.session.me();
      if (me) this.session.me.set({ ...me, settings: s, aiConsentCurrent: p.aiConsent ?? me.aiConsentCurrent });
      if (p.theme) applyTheme(s.theme);
      if (p.aiConsent !== undefined) await this.session.refreshAi();
    } catch (e) {
      this.notify.error(e);
    }
  }

  // ---- providers
  newProvider(preset: string): void {
    this.form.set({ ...PRESETS[preset], displayName: PRESETS[preset].displayName ?? '', baseUrl: PRESETS[preset].baseUrl ?? 'https://',
      modelSmall: '', modelLarge: '', enabled: true, priority: this.providers().length, apiKey: '' });
  }

  edit(p: AiProvider): void {
    this.form.set({
      id: p.id, displayName: p.displayName, baseUrl: p.baseUrl, enabled: p.enabled, priority: p.priority, modelSmall: p.modelSmall,
      modelLarge: p.modelLarge, supportsJsonSchema: p.supportsJsonSchema, priceInPerMtok: p.priceInPerMtok, priceOutPerMtok: p.priceOutPerMtok,
      dailyTokenCap: p.dailyTokenCap, dataPolicyUrl: p.dataPolicyUrl, apiKey: '', hasKey: p.hasKey, keyLast4: p.keyLast4,
    });
  }

  async saveProvider(): Promise<void> {
    const f = this.form();
    if (!f) return;
    const { id, hasKey, keyLast4, ...req } = f;
    req.apiKey = req.apiKey?.trim() || null; // null keeps the stored key
    this.savingProvider.set(true);
    try {
      if (id) await firstValueFrom(this.api.updateAiProvider(id, req));
      else await firstValueFrom(this.api.createAiProvider(req));
      this.form.set(null);
      this.providers.set(await firstValueFrom(this.api.aiProviders()));
      await this.session.refreshAi();
      this.notify.info('Provider saved. Use “Test” to check the connection.');
    } catch (e) {
      this.notify.error(e);
    } finally {
      this.savingProvider.set(false);
    }
  }

  async deleteProvider(p: AiProvider): Promise<void> {
    if (!confirm(`Delete provider “${p.displayName}” and its stored key?`)) return;
    try {
      await firstValueFrom(this.api.deleteAiProvider(p.id));
      this.providers.update(list => list.filter(x => x.id !== p.id));
      await this.session.refreshAi();
    } catch (e) {
      this.notify.error(e);
    }
  }

  async removeKey(p: AiProvider): Promise<void> {
    if (!confirm('Remove the stored API key? The provider stays configured but cannot be used until you add a key.')) return;
    try {
      await firstValueFrom(this.api.removeAiProviderKey(p.id));
      this.providers.set(await firstValueFrom(this.api.aiProviders()));
      await this.session.refreshAi();
    } catch (e) {
      this.notify.error(e);
    }
  }

  async test(p: AiProvider): Promise<void> {
    this.testing.set(p.id);
    try {
      const r = await firstValueFrom(this.api.testAiProvider(p.id));
      this.testResults.update(m => ({ ...m, [p.id]: r }));
    } catch (e) {
      this.testResults.update(m => ({ ...m, [p.id]: { ok: false, model: '', latencyMs: 0, error: errorMessage(e) } }));
    } finally {
      this.testing.set(null);
    }
  }

  totalTokens(): number {
    return this.usage().reduce((n, r) => n + Number(r['input_tokens'] ?? 0) + Number(r['output_tokens'] ?? 0), 0);
  }

  // ---- data
  async exportData(): Promise<void> {
    await this.sensitive('export', async () => {
      const blob = await firstValueFrom(this.api.exportData());
      saveBlob(blob, 'careerforge-export.json');
    });
  }

  async deleteAccount(): Promise<void> {
    if (this.deleteConfirm().trim().toUpperCase() !== 'DELETE') return;
    await this.sensitive('delete', async () => {
      await firstValueFrom(this.api.deleteAccount());
      this.session.clear();
      try {
        await this.auth.deleteSignInAccount();
      } catch {
        // Data is already gone; the empty sign-in account can be removed by signing in and deleting again.
        this.notify.info('Your data was deleted, but the sign-in account could not be removed. Sign in again and repeat to remove it.');
        await this.auth.signOut();
      }
      await this.router.navigate(['/login']);
    });
  }

  /** Runs an action that needs a recent sign-in; asks the user to re-authenticate when the server says so. */
  private async sensitive(kind: 'export' | 'delete', action: () => Promise<void>): Promise<void> {
    this.busy.set(true);
    try {
      await action();
      this.reauthFor.set(null);
    } catch (e) {
      if (e instanceof HttpErrorResponse && problemSlug(e) === 'reauth-required') this.reauthFor.set(kind);
      else this.notify.error(e);
    } finally {
      this.busy.set(false);
    }
  }

  needsPassword(): boolean {
    return !this.auth.user()?.providers.includes('google.com');
  }

  async reauthAndRetry(): Promise<void> {
    const kind = this.reauthFor();
    try {
      await this.auth.reauthenticate(this.needsPassword() ? this.password() : undefined);
      this.password.set('');
    } catch (e) {
      this.notify.error(new Error(authErrorMessage(e)));
      return;
    }
    if (kind === 'export') await this.exportData();
    else if (kind === 'delete') await this.deleteAccount();
  }
}
