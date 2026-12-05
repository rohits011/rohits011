import { Component, input, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatExpansionModule } from '@angular/material/expansion';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatSelectModule } from '@angular/material/select';
import { MatChipsModule, MatChipInputEvent } from '@angular/material/chips';
import { MatTooltipModule } from '@angular/material/tooltip';
import { Achievement, Employment, ProfileContent, Verification } from '../../core/models';

export const DATE_PATTERN = '^(19|20)\\d{2}(-(0[1-9]|1[0-2]))?$';

/**
 * Edits a profile document in place. The parent owns the object; every edit emits {@link changed} so the parent can
 * track dirtiness and save. Imported facts show an "unconfirmed" badge until the user confirms them.
 */
@Component({
  selector: 'app-profile-editor',
  imports: [FormsModule, MatExpansionModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatIconModule,
    MatCheckboxModule, MatSelectModule, MatChipsModule, MatTooltipModule],
  templateUrl: './profile-editor.html',
  styleUrl: './profile-editor.scss',
})
export class ProfileEditor {
  readonly content = input.required<ProfileContent>();
  readonly changed = output<void>();
  readonly datePattern = DATE_PATTERN;

  touch(): void {
    this.changed.emit();
  }

  isUnconfirmed(x: { verification?: Verification }): boolean {
    return x.verification === 'imported_unconfirmed';
  }

  confirm(x: { verification?: Verification }): void {
    x.verification = 'user_confirmed';
    this.touch();
  }

  confirmEmployment(e: Employment): void {
    e.verification = 'user_confirmed';
    e.achievements.forEach(a => (a.verification = 'user_confirmed'));
    this.touch();
  }

  unconfirmedCount(): number {
    const c = this.content();
    let n = 0;
    for (const e of c.employments) {
      if (this.isUnconfirmed(e)) n++;
      n += e.achievements.filter(a => this.isUnconfirmed(a)).length;
    }
    for (const list of [c.educations, c.certifications, c.projects, c.skills] as { verification?: Verification }[][]) {
      n += list.filter(x => this.isUnconfirmed(x)).length;
    }
    return n;
  }

  confirmAll(): void {
    const c = this.content();
    const all: { verification?: Verification }[] = [...c.employments, ...c.employments.flatMap(e => e.achievements),
      ...c.educations, ...c.certifications, ...c.projects, ...c.projects.flatMap(p => p.highlights), ...c.skills];
    all.forEach(x => { if (x.verification === 'imported_unconfirmed') x.verification = 'user_confirmed'; });
    this.touch();
  }

  // ---- list helpers
  add<T>(list: T[], item: T): void {
    list.push(item);
    this.touch();
  }

  remove<T>(list: T[], index: number): void {
    list.splice(index, 1);
    this.touch();
  }

  move<T>(list: T[], index: number, delta: number): void {
    const j = index + delta;
    if (j < 0 || j >= list.length) return;
    [list[index], list[j]] = [list[j], list[index]];
    this.touch();
  }

  newEmployment(): Employment {
    return { company: '', title: '', current: false, achievements: [], verification: 'user_confirmed' };
  }

  newAchievement(): Achievement {
    return { text: '', kind: 'responsibility', verification: 'user_confirmed' };
  }

  addSkill(ev: MatChipInputEvent): void {
    const names = (ev.value ?? '').split(',').map(s => s.trim()).filter(Boolean);
    const existing = new Set(this.content().skills.map(s => s.name.toLowerCase()));
    for (const name of names) {
      if (!existing.has(name.toLowerCase())) this.content().skills.push({ name, verification: 'user_confirmed' });
    }
    ev.chipInput.clear();
    this.touch();
  }

  trackIndex(i: number): number {
    return i;
  }
}
