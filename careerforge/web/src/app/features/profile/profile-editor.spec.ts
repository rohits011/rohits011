import { TestBed } from '@angular/core/testing';
import { MatChipInputEvent } from '@angular/material/chips';
import { ProfileContent, normalizeProfile } from '../../core/models';
import { ProfileEditor } from './profile-editor';

function imported(): ProfileContent {
  return normalizeProfile({
    contact: { fullName: 'Priya Sharma' },
    employments: [{
      company: 'Acme', title: 'Engineer', current: true, verification: 'imported_unconfirmed',
      achievements: [{ text: 'Built X', verification: 'imported_unconfirmed' }, { text: 'Led Y', verification: 'user_confirmed' }],
    }],
    skills: [{ name: 'Java', verification: 'imported_unconfirmed' }],
  });
}

describe('ProfileEditor', () => {
  function create(content: ProfileContent) {
    const fixture = TestBed.createComponent(ProfileEditor);
    fixture.componentRef.setInput('content', content);
    let changes = 0;
    fixture.componentInstance.changed.subscribe(() => changes++);
    return { fixture, editor: fixture.componentInstance, changes: () => changes };
  }

  it('counts and confirms imported facts', async () => {
    const c = imported();
    const { fixture, editor, changes } = create(c);
    await fixture.whenStable();
    expect(editor.unconfirmedCount()).toBe(3);
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('3 imported item(s) are not confirmed');
    editor.confirmAll();
    expect(editor.unconfirmedCount()).toBe(0);
    expect(c.employments[0].achievements.every(a => a.verification === 'user_confirmed')).toBe(true);
    expect(changes()).toBe(1);
  });

  it('adds comma-separated skills without duplicates', () => {
    const c = imported();
    const { editor } = create(c);
    const clear = () => {};
    editor.addSkill({ value: 'java, Kotlin ,  , PostgreSQL', chipInput: { clear } } as unknown as MatChipInputEvent);
    expect(c.skills.map(s => s.name)).toEqual(['Java', 'Kotlin', 'PostgreSQL']);
  });

  it('reorders and removes list items', () => {
    const c = imported();
    const { editor } = create(c);
    const bullets = c.employments[0].achievements;
    editor.move(bullets, 1, -1);
    expect(bullets.map(b => b.text)).toEqual(['Led Y', 'Built X']);
    editor.move(bullets, 0, -1); // out of range: no-op
    expect(bullets[0].text).toBe('Led Y');
    editor.remove(bullets, 0);
    expect(bullets.map(b => b.text)).toEqual(['Built X']);
  });
});
