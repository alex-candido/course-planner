import type { CurriculumDetail } from '~/types/api'

// A estrutura curricular da página (/curricula/[slug]); 404 se não existir.
export async function useCurriculum() {
  const route = useRoute()
  const slug = String(route.params.slug)
  const { data, error } = await useFetch<CurriculumDetail>(`/api/curricula/${slug}`, { key: `curriculum:${slug}` })
  if (error.value || !data.value) throw createError({ statusCode: 404, statusMessage: 'Estrutura curricular não encontrada', fatal: true })
  const detail = data as Ref<CurriculumDetail>

  const course = detail.value.course
  const institutionPath = `/institutions/${course.institutionSlug}`
  const crumbs = [
    { label: 'Início', to: '/' },
    { label: course.institutionAcronym, to: institutionPath },
    { label: course.campusName, to: { path: institutionPath, query: { campus: course.campusSlug } } },
  ]
  return { slug, detail, crumbs }
}
