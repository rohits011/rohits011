import { Injectable, inject } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { errorMessage } from './problem';

@Injectable({ providedIn: 'root' })
export class Notify {
  private readonly snack = inject(MatSnackBar);

  info(message: string): void {
    this.snack.open(message, 'OK', { duration: 4000 });
  }

  error(err: unknown): void {
    this.snack.open(errorMessage(err), 'Dismiss', { duration: 8000, panelClass: 'snack-error' });
  }
}
