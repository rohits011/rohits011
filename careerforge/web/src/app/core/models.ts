// Mirrors of the backend API records (see docs/04-api-spec.md). Keep in sync with the Java records.

export type Verification = 'user_confirmed' | 'imported_unconfirmed';
export type AchievementKind = 'responsibility' | 'achievement' | 'leadership' | 'architecture';
export type Proficiency = 'familiar' | 'working' | 'advanced' | 'expert';

export interface Contact { fullName?: string | null; email?: string | null; phone?: string | null; location?: string | null; }
export interface Link { kind?: 'github' | 'linkedin' | 'portfolio' | 'other' | null; url: string; }
export interface Achievement {
  id?: string | null; text: string; kind?: AchievementKind; skillIds?: string[];
  verification?: Verification; sourceSnippet?: string | null;
}
export interface Employment {
  id?: string | null; company: string; title: string; location?: string | null;
  employmentType?: 'full_time' | 'part_time' | 'contract' | 'internship' | 'freelance' | null;
  start?: string | null; end?: string | null; current: boolean; description?: string | null;
  achievements: Achievement[]; skillIds?: string[]; verification?: Verification; sourceSnippet?: string | null;
}
export interface ProfileSkill { name: string; skillId?: string | null; proficiency?: Proficiency | null; verification?: Verification; }
export interface Education {
  id?: string | null; institution: string; degree?: string | null; field?: string | null;
  start?: string | null; end?: string | null; grade?: string | null; verification?: Verification; sourceSnippet?: string | null;
}
export interface Certification {
  id?: string | null; name: string; issuer?: string | null; issuedOn?: string | null; expiresOn?: string | null;
  credentialUrl?: string | null; skillIds?: string[]; verification?: Verification; sourceSnippet?: string | null;
}
export interface Project {
  id?: string | null; name: string; role?: string | null; description?: string | null; url?: string | null;
  repoUrl?: string | null; start?: string | null; end?: string | null; highlights: Achievement[];
  skillIds?: string[]; verification?: Verification; sourceSnippet?: string | null;
}
export interface CareerTrack { id?: string | null; name: string; headline?: string | null; summary?: string | null; includedFactIds: string[]; sectionOrder: string[]; }
export interface ProfileContent {
  contact: Contact; headline?: string | null; summary?: string | null; links: Link[];
  preferredIndustries: string[]; preferredLocations: string[]; targetTitles: string[];
  employments: Employment[]; skills: ProfileSkill[]; educations: Education[];
  certifications: Certification[]; projects: Project[]; tracks: CareerTrack[];
}
export interface Completeness { percent: number; missing: string[]; unconfirmedFacts: number; }
export interface ProfileSummary { id: string; name: string; master: boolean; revision: number; version: number; updatedAt: string; completeness: Completeness; }
export interface Profile extends Omit<ProfileSummary, 'completeness'> { createdAt: string; content: ProfileContent; completeness: Completeness; }
export interface ExperienceSummary { totalMonths: number; internshipMonths: number; approximate: boolean; totalYears?: number; }

export interface UserSettings { theme: 'system' | 'light' | 'dark'; aiConsentAt?: string | null; aiConsentVersion?: string | null; rawUploadRetentionDays: number; dailyAiTokenQuota?: number | null; }
export interface Me { id: string; email: string | null; emailVerified: boolean; settings: UserSettings; aiConsentCurrent: boolean; aiConsentVersion: string; }

export interface ImportView {
  id: string; filename: string | null; mimeType: string; sizeBytes: number; pageCount: number | null;
  extractedText: string | null; warnings: string[]; draft: ProfileContent | null; draftSource: 'deterministic' | 'ai';
  rawStored: boolean; appliedAt: string | null; createdAt: string; jobId?: string | null;
}
export interface ImportSummary { id: string; filename: string | null; draftSource: string; appliedAt: string | null; createdAt: string; }
export interface ApplyResult { profileId: string; profileVersion: number; itemsAdded: number; duplicatesSkipped: number; }

export type JobStatus = 'queued' | 'running' | 'succeeded' | 'failed' | 'cancelled';
export interface Job { id: string; type: string; status: JobStatus; progress: number; result?: any; error?: { type?: string; title?: string; detail?: string } | null; attempts: number; createdAt: string; finishedAt?: string | null; }

export interface AiStatus { providerConfigured: boolean; consentGiven: boolean; consentVersion: string; usable: boolean; platformTokensUsedToday: number; platformDailyQuota: number; platformProviders: string[]; }
export interface AiProvider {
  id: string; displayName: string; kind: string; baseUrl: string; enabled: boolean; priority: number;
  modelSmall: string; modelLarge: string; supportsJsonSchema: boolean; priceInPerMtok?: number | null; priceOutPerMtok?: number | null;
  dailyTokenCap?: number | null; hasKey: boolean; keyLast4?: string | null; dataPolicyUrl?: string | null; createdAt: string; updatedAt: string;
}
export interface AiProviderRequest {
  displayName: string; baseUrl: string; enabled?: boolean; priority?: number; modelSmall: string; modelLarge: string;
  supportsJsonSchema?: boolean; priceInPerMtok?: number | null; priceOutPerMtok?: number | null; dailyTokenCap?: number | null;
  apiKey?: string | null; dataPolicyUrl?: string | null;
}
export interface ProviderTestResult { ok: boolean; model: string; latencyMs: number; inputTokens?: number; outputTokens?: number; error?: string | null; }

export interface ResumeStyle { font?: 'sans' | 'serif' | 'carlito'; fontSizePt?: number; accentColor?: string; spacing?: 'compact' | 'normal' | 'relaxed'; pageSize?: 'a4' | 'letter'; }
export interface ResumeBullet { text: string; factIds: string[]; userAuthored: boolean; }
export interface ResumeItem { id?: string | null; title?: string | null; organization?: string | null; location?: string | null; dates?: string | null; text?: string | null; bullets: ResumeBullet[]; factIds: string[]; }
export interface ResumeSection { kind: 'summary' | 'experience' | 'education' | 'skills' | 'projects' | 'certifications' | 'custom'; title: string; items: ResumeItem[]; }
export interface ResumeDocument { header: { fullName?: string | null; headline?: string | null; email?: string | null; phone?: string | null; location?: string | null; links: string[] }; sections: ResumeSection[]; }
export interface VersionSummary { id: string; versionNo: number; origin: 'generated' | 'imported' | 'edited' | 'optimized'; templateId: string; parentVersionId?: string | null; promptVersion?: string | null; aiModel?: string | null; generatedAt: string; }
export interface ResumeView { id: string; name: string; targetTitle?: string | null; targetCompany?: string | null; currentVersionId?: string | null; createdAt: string; updatedAt: string; versions: VersionSummary[]; }
export interface VersionView {
  id: string; resumeId: string; versionNo: number; origin: string; parentVersionId?: string | null; content: ResumeDocument;
  templateId: string; style: ResumeStyle; sourceSnapshotId?: string | null; targetTitle?: string | null;
  provenance: { promptId?: string | null; promptVersion?: string | null; aiProvider?: string | null; aiModel?: string | null }; generatedAt: string;
}
export interface GenerateRequest {
  profileId: string; trackId?: string | null; name?: string | null; targetTitle?: string | null; targetCompany?: string | null;
  length: 'one_page' | 'two_page' | 'full'; templateId: 'classic' | 'modern' | 'senior'; style?: ResumeStyle; ai?: boolean;
}
export interface GenerateResult { resume: ResumeView; version: VersionView; warnings: string[]; pageCount: number; jobId?: string | null; }
export interface TemplateInfo { id: string; name: string; description: string; defaultSectionOrder: string[]; }

export function emptyProfile(): ProfileContent {
  return {
    contact: {}, headline: null, summary: null, links: [], preferredIndustries: [], preferredLocations: [], targetTitles: [],
    employments: [], skills: [], educations: [], certifications: [], projects: [], tracks: [],
  };
}

/** Fills in arrays the API may omit (it drops nulls) so templates can bind without null checks. */
export function normalizeProfile(c: Partial<ProfileContent> | null | undefined): ProfileContent {
  const p = { ...emptyProfile(), ...(c ?? {}) } as ProfileContent;
  p.contact = p.contact ?? {};
  for (const k of ['links', 'preferredIndustries', 'preferredLocations', 'targetTitles', 'employments', 'skills',
    'educations', 'certifications', 'projects', 'tracks'] as const) {
    (p as any)[k] = (p as any)[k] ?? [];
  }
  p.employments = p.employments.map(e => ({ ...e, current: !!e.current, achievements: e.achievements ?? [] }));
  p.projects = p.projects.map(pr => ({ ...pr, highlights: pr.highlights ?? [] }));
  return p;
}
