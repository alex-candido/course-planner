import type { InstitutionSummary } from '~/types/integra'

export interface InstitutionFilters { q: string, category: string, uf: string }

/**
 * Busca da página inicial: os filtros vivem na URL (?q=&category=&uf=, dá para compartilhar). O catálogo
 * é pequeno: vem inteiro no SSR e a busca (sem acento) e os filtros rodam no site, ao digitar.
 */
export function useInstitutionSearch() {
  const route = useRoute()
  const router = useRouter()
  const { fetchInstitutions } = useInstitutions()
  const { data } = useAsyncData('institutions', fetchInstitutions, { default: () => [] as InstitutionSummary[] })

  const filters = computed<InstitutionFilters>(() => ({
    q: str(route.query.q), category: str(route.query.category), uf: str(route.query.uf),
  }))
  const filtered = computed(() => !!(filters.value.q || filters.value.category || filters.value.uf))
  const states = computed(() => [...new Set(data.value.map(i => i.state ?? ''))].filter(Boolean).sort())
  const found = computed(() => {
    const { q, category, uf } = filters.value
    return data.value.filter(i =>
      (!q || plain(`${i.acronym} ${i.name} ${i.city}`).includes(plain(q.trim())))
      && (!category || i.category === category)
      && (!uf || i.state === uf))
  })

  /** Troca filtros na URL (vazio sai da URL). */
  function update(patch: Partial<InstitutionFilters>) {
    const next = { ...route.query } as Record<string, string | undefined>
    for (const [k, v] of Object.entries(patch)) next[k] = v || undefined
    router.replace({ query: next })
  }

  const clear = () => router.replace({ query: {} })

  return { filters, filtered, states, found, update, clear }
}

const str = (v: unknown) => (typeof v === 'string' ? v : '')
