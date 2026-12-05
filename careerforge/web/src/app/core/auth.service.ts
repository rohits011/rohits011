import { Injectable, computed, inject, signal } from '@angular/core';
import { FirebaseApp, initializeApp } from 'firebase/app';
import {
  Auth, EmailAuthProvider, GoogleAuthProvider, User, browserLocalPersistence, browserPopupRedirectResolver,
  connectAuthEmulator, createUserWithEmailAndPassword, deleteUser, getIdTokenResult, initializeAuth, onIdTokenChanged,
  reauthenticateWithCredential, reauthenticateWithPopup, sendEmailVerification, sendPasswordResetEmail,
  signInWithEmailAndPassword, signInWithPopup, signOut,
} from 'firebase/auth';
import { APP_CONFIG } from './config';

export interface SessionUser { uid: string; email: string | null; emailVerified: boolean; displayName: string | null; providers: string[]; }

/**
 * Thin wrapper over Firebase Auth (modular SDK). The API only ever sees the short-lived ID token; Firebase keeps
 * the refresh token in IndexedDB/local storage as designed. No passwords or tokens pass through our code otherwise.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly config = inject(APP_CONFIG);
  private readonly app: FirebaseApp = initializeApp(this.config.firebase);
  readonly auth: Auth = initializeAuth(this.app, {
    persistence: browserLocalPersistence,
    popupRedirectResolver: browserPopupRedirectResolver,
  });

  private readonly _user = signal<SessionUser | null | undefined>(undefined); // undefined = not yet known
  readonly user = this._user.asReadonly();
  readonly ready = computed(() => this._user() !== undefined);
  readonly signedIn = computed(() => !!this._user());
  private readyResolve!: () => void;
  private readonly readyPromise = new Promise<void>(r => (this.readyResolve = r));

  constructor() {
    if (this.config.authEmulatorUrl) {
      connectAuthEmulator(this.auth, this.config.authEmulatorUrl, { disableWarnings: true });
    }
    onIdTokenChanged(this.auth, u => {
      this._user.set(u ? toSession(u) : null);
      this.readyResolve();
    });
  }

  /** Resolves once Firebase has restored (or not) the previous session. */
  whenReady(): Promise<void> {
    return this.readyPromise;
  }

  async idToken(forceRefresh = false): Promise<string | null> {
    const u = this.auth.currentUser;
    return u ? u.getIdToken(forceRefresh) : null;
  }

  async signInWithGoogle(): Promise<void> {
    await signInWithPopup(this.auth, new GoogleAuthProvider());
  }

  async signInWithEmail(email: string, password: string): Promise<void> {
    await signInWithEmailAndPassword(this.auth, email, password);
  }

  async register(email: string, password: string): Promise<void> {
    const cred = await createUserWithEmailAndPassword(this.auth, email, password);
    await sendEmailVerification(cred.user);
  }

  async resendVerification(): Promise<void> {
    if (this.auth.currentUser) await sendEmailVerification(this.auth.currentUser);
  }

  /** Reloads the Firebase user and forces a fresh ID token (e.g. after the e-mail link was clicked). */
  async refresh(): Promise<void> {
    const u = this.auth.currentUser;
    if (!u) return;
    await u.reload();
    await u.getIdToken(true);
    this._user.set(toSession(u));
  }

  async resetPassword(email: string): Promise<void> {
    await sendPasswordResetEmail(this.auth, email);
  }

  /** Seconds since the user last actively signed in (auth_time), used for sensitive actions. */
  async secondsSinceSignIn(): Promise<number> {
    const u = this.auth.currentUser;
    if (!u) return Number.MAX_SAFE_INTEGER;
    const t = await getIdTokenResult(u);
    return Math.floor(Date.now() / 1000) - Number(t.claims['auth_time'] ?? 0);
  }

  /** Re-authenticates with the user's primary provider. Password users must supply their password. */
  async reauthenticate(password?: string): Promise<void> {
    const u = this.auth.currentUser;
    if (!u) throw new Error('Not signed in');
    if (u.providerData.some(p => p.providerId === 'google.com') && !password) {
      await reauthenticateWithPopup(u, new GoogleAuthProvider());
    } else {
      if (!password || !u.email) throw new Error('Password required');
      await reauthenticateWithCredential(u, EmailAuthProvider.credential(u.email, password));
    }
    await u.getIdToken(true);
  }

  async signOut(): Promise<void> {
    await signOut(this.auth);
  }

  /**
   * Deletes the Firebase sign-in account itself (after the API has deleted the user's data). Firebase requires a recent
   * sign-in, which the API's own re-authentication check already ensured.
   */
  async deleteSignInAccount(): Promise<void> {
    const u = this.auth.currentUser;
    if (u) await deleteUser(u);
  }
}

function toSession(u: User): SessionUser {
  return {
    uid: u.uid, email: u.email, emailVerified: u.emailVerified, displayName: u.displayName,
    providers: u.providerData.map(p => p.providerId),
  };
}

/** Maps Firebase error codes to messages a user can act on. */
export function authErrorMessage(err: unknown): string {
  const code = (err as { code?: string })?.code ?? '';
  switch (code) {
    case 'auth/invalid-credential':
    case 'auth/wrong-password':
    case 'auth/user-not-found':
      return 'E-mail or password is incorrect.';
    case 'auth/email-already-in-use': return 'An account with this e-mail already exists. Sign in instead.';
    case 'auth/weak-password': return 'Choose a stronger password (at least 8 characters).';
    case 'auth/invalid-email': return 'Enter a valid e-mail address.';
    case 'auth/too-many-requests': return 'Too many attempts. Wait a moment and try again.';
    case 'auth/popup-closed-by-user':
    case 'auth/cancelled-popup-request': return 'Sign-in was cancelled.';
    case 'auth/popup-blocked': return 'The sign-in pop-up was blocked by the browser. Allow pop-ups and try again.';
    case 'auth/network-request-failed': return 'Network error. Check your connection.';
    default: return (err as Error)?.message ?? 'Sign-in failed.';
  }
}
