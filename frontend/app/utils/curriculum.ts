import type { CurriculumDetail } from '~/types/integra'

type Item = CurriculumDetail['components'][number]

export function courseCrumbs(detail: CurriculumDetail) {
  const course = detail.course
  const institutionPath = `/institutions/${course.institutionSlug}`
  return [
    { label: 'Início', to: '/' },
    { label: course.institutionAcronym, to: institutionPath },
    { label: course.campusName, to: { path: institutionPath, query: { campus: course.campusSlug } } },
  ]
}

export function curriculumContext(detail: CurriculumDetail) {
  return `${detail.course.institutionAcronym} · ${detail.course.campusName} · Estrutura ${detail.code}`
}

export function termGroups(components: Item[], done: string[]) {
  const mandatory = components.filter(c => c.mandatory && !c.activity && c.suggestedTerm != null)
  const numbers = [...new Set(mandatory.map(c => c.suggestedTerm))].sort((a, b) => a! - b!)
  return numbers.map((n) => {
    const items = mandatory.filter(c => c.suggestedTerm === n)
    const marked = items.filter(c => done.includes(c.code)).length
    return { anchor: `term-${n}`, title: `${n}º semestre`, items, marked, complete: marked === items.length }
  })
}
