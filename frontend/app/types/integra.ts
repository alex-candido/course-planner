// Atalhos para os tipos da API (gerados do OpenAPI do backend em types/api.d.ts: não edite aquele arquivo;
// para atualizar, com a API no ar: bun run api:types).
import type { components } from './api'

type Schemas = components['schemas']

export type InstitutionSummary = Schemas['InstitutionSummary']
export type InstitutionDetail = Schemas['InstitutionDetail']
export type CampusCourses = Schemas['CampusCourses']
export type CourseCard = Schemas['CourseCard']
export type CurriculumRef = Schemas['CurriculumRef']
export type CurriculumDetail = Schemas['CurriculumDetail']
export type CurriculumItem = Schemas['CurriculumItem']
export type TrackView = Schemas['TrackView']
export type TranscriptCheck = Schemas['TranscriptCheck']
export type ProgressBar = Schemas['ProgressBar']
export type ComponentView = Schemas['ComponentView']
export type PlanView = Schemas['PlanView']
export type PlanTerm = Schemas['PlanTerm']
export type Completed = Schemas['Completed']
export type Adjustment = Schemas['Adjustment']

/** O que a tela precisa de cada cadeira da estrutura, pelo código (nome, horas, tipo, ★ da trilha). */
export interface CatalogItem { code: string, name: string, hours: number, label: string, inTrack: boolean }

/** O que o aluno informou (GET /api/curricula/{slug}/check e /plan): done=CODIGO e h.CODIGO=horas. */
export type StudentQuery = Record<string, string | string[]>

/** Opções do plano (GET /api/curricula/{slug}/plan). */
export interface PlanOptionsQuery {
  track?: string
  hours?: string
  courses?: string
  skip?: string[]
  add?: string[]
}
