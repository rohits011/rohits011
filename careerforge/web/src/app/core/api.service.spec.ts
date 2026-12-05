import { filenameFrom } from './api.service';

describe('filenameFrom', () => {
  it('reads plain and RFC 5987 encoded filenames', () => {
    expect(filenameFrom('attachment; filename="Priya_Sharma_Resume.pdf"')).toBe('Priya_Sharma_Resume.pdf');
    expect(filenameFrom('attachment; filename=resume.docx')).toBe('resume.docx');
    expect(filenameFrom("attachment; filename=\"x.pdf\"; filename*=UTF-8''Jos%C3%A9_Resume.pdf")).toBe('José_Resume.pdf');
  });

  it('returns null when there is no usable header', () => {
    expect(filenameFrom(null)).toBeNull();
    expect(filenameFrom('inline')).toBeNull();
  });
});
