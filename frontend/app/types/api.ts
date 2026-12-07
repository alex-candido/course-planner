// Respostas da API (records do Spring em backend/.../dto).

export interface InstitutionSummary {
  slug: string, acronym: string, name: string, category: string, categoryLabel: string, categoryPlural: string
  organization: string, city: string, state: string, courseCount: number
}

export interface CurriculumRef { code: string, slug: string, current: boolean }

export interface InstitutionDetail {
  institution: InstitutionSummary
  campuses: {
    slug: string, name: string, city: string, state: string
    courses: {
      slug: string, name: string, degree: string, degreeLabel: string, shift: string, shiftLabel: string
      standardSemesters: number, totalHours: number, current: CurriculumRef, curricula: CurriculumRef[]
    }[]
  }[]
}

export interface CurriculumItem {
  code: string, name: string, hours: number, kind: string, mandatory: boolean, activity: boolean
  scheduledInTerms: boolean, suggestedTerm: number | null, prerequisites: string[]
}

export interface CurriculumDetail {
  slug: string, code: string
  course: {
    slug: string, name: string, degree: string, shift: string, institutionSlug: string, institutionAcronym: string
    institutionName: string, campusSlug: string, campusName: string, campusCity: string, campusState: string
  }
  limits: {
    totalMinHours: number, mandatoryHours: number, electiveMinHours: number, activityHours: number
    minHoursPerTerm: number, maxHoursPerTerm: number
  }
  standardSemesters: number, minSemesters: number, maxSemesters: number
  curricula: CurriculumRef[], components: CurriculumItem[]
  tracks: { slug: string, name: string, description: string | null, components: string[] }[]
}

export interface ProgressBar { label: string, doneHours: number, requiredHours: number, complete: boolean }
export interface ProgressReport { total: ProgressBar, groups: ProgressBar[] }

export interface TranscriptCheck {
  progress: ProgressReport
  alerts: { kind: string, target: string, message: string }[]
}

export interface ComponentView {
  code: string, name: string, workloadHours: number, kind: string, nature: string, mandatory: boolean
  suggestedTerm: number | null, inTrack: boolean, missing: string[]
}

export interface PlanView {
  progress: ProgressReport, track: string | null, maxHoursPerTerm: number, maxComponentsPerTerm: number | null
  deferred: string[], minHoursPerTerm: number, maxHoursAllowed: number
  terms: { number: number, label: string, hours: number, components: ComponentView[] }[]
  alongTheWay: ComponentView[], unplanned: ComponentView[], missingElectiveHours: number
  available: ComponentView[], blocked: ComponentView[], graduation: string | null
}
