import { normalizeProfile } from './models';

describe('normalizeProfile', () => {
  it('fills arrays the API omitted so templates can bind safely', () => {
    const p = normalizeProfile({ contact: { fullName: 'A' }, employments: [{ company: 'C', title: 'T' } as any], projects: [{ name: 'P' } as any] });
    expect(p.links).toEqual([]);
    expect(p.skills).toEqual([]);
    expect(p.employments[0].achievements).toEqual([]);
    expect(p.employments[0].current).toBe(false);
    expect(p.projects[0].highlights).toEqual([]);
    expect(p.contact.fullName).toBe('A');
  });

  it('accepts null', () => {
    const p = normalizeProfile(null);
    expect(p.contact).toEqual({});
    expect(p.employments).toEqual([]);
  });
});
