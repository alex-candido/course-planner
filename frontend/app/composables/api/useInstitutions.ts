import type { InstitutionDetail, InstitutionSummary } from '~/types/integra'

/** Instituições: o catálogo inteiro (a busca roda no site) e uma instituição com os cursos por campus. */
export function useInstitutions() {
  function fetchInstitutions() {
    return $fetch<InstitutionSummary[]>('/api/institutions')
  }

  function fetchInstitution(slug: string) {
    return $fetch<InstitutionDetail>(`/api/institutions/${slug}`)
  }

  return { fetchInstitutions, fetchInstitution }
}
