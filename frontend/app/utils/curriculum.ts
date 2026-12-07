import type { CurriculumDetail } from '~/types/integra'

export function courseCrumbs(detail: CurriculumDetail) {
  const course = detail.course
  const institutionPath = `/institutions/${course?.institutionSlug}`
  return [
    { label: 'Início', to: '/' },
    { label: course?.institutionAcronym ?? '', to: institutionPath },
    { label: course?.campusName ?? '', to: { path: institutionPath, query: { campus: course?.campusSlug } } },
  ]
}

export function curriculumContext(detail: CurriculumDetail) {
  return `${detail.course?.institutionAcronym} · ${detail.course?.campusName} · Estrutura ${detail.code}`
}
