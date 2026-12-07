import type { InstitutionDetail, InstitutionSummary } from '~/types/integra'

export function useInstitutions() {
  function fetchInstitutions() {
    return $fetch<InstitutionSummary[]>('/api/institutions')
  }

  function fetchInstitution(slug: string) {
    return $fetch<InstitutionDetail>(`/api/institutions/${slug}`)
  }

  return { fetchInstitutions, fetchInstitution }
}
