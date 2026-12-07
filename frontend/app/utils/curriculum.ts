import type { CurriculumDetail } from '~/types/integra'

// Trilha comum à etapa 2 e ao plano: Início › UFC › Campus do Pici (o curso e o "Plano" a página acrescenta).
export function courseCrumbs(detail: CurriculumDetail) {
  const course = detail.course
  const institutionPath = `/institutions/${course?.institutionSlug}`
  return [
    { label: 'Início', to: '/' },
    { label: course?.institutionAcronym ?? '', to: institutionPath },
    { label: course?.campusName ?? '', to: { path: institutionPath, query: { campus: course?.campusSlug } } },
  ]
}

// UFC · Campus do Pici · Estrutura 2024.1
export function curriculumContext(detail: CurriculumDetail) {
  return `${detail.course?.institutionAcronym} · ${detail.course?.campusName} · Estrutura ${detail.code}`
}
