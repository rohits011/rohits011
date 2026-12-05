import { InjectionToken } from '@angular/core';

/** Runtime configuration, loaded from /config.json before bootstrap so one build can run in any environment. */
export interface AppConfig {
  /** Base URL of the API, without trailing slash. Empty string = same origin (dev proxy or reverse proxy). */
  apiBaseUrl: string;
  firebase: { apiKey: string; authDomain: string; projectId: string; appId?: string };
  /** When set (local development only), Firebase Auth talks to the Auth Emulator at this URL. */
  authEmulatorUrl?: string | null;
}

export const APP_CONFIG = new InjectionToken<AppConfig>('APP_CONFIG');

export async function loadConfig(): Promise<AppConfig> {
  const res = await fetch('/config.json', { cache: 'no-store' });
  if (!res.ok) throw new Error(`Could not load /config.json (${res.status})`);
  const cfg = (await res.json()) as AppConfig;
  cfg.apiBaseUrl = (cfg.apiBaseUrl ?? '').replace(/\/+$/, '');
  return cfg;
}
