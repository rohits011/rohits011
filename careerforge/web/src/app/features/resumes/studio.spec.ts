import { polishMessage } from './studio';

describe('polishMessage', () => {
  it('reports rewrites, kept lines and rejections', () => {
    expect(polishMessage({ bulletsRewritten: 1, bulletsKeptOriginal: 5, rejected: ['F1: invented number', 'summary: Rust'] }))
      .toBe('AI polish finished: 1 bullet(s) reworded, 5 kept as written. 2 suggestion(s) were rejected because they added details not in your profile.');
  });

  it('does not claim changes or rejections that did not happen', () => {
    const msg = polishMessage({ bulletsRewritten: 0, bulletsKeptOriginal: 3, rejected: [] });
    expect(msg).toBe('AI polish finished: no bullet wording changed, 3 kept as written.');
  });
});
