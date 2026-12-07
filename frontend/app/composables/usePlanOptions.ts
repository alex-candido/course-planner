import type { PlanOptionsQuery } from '~/types/integra'

type Option = 'track' | 'hours' | 'courses'
type Adjustment = 'skip' | 'add'

/**
 * Opções do plano na URL (?track=&hours=&courses=) e os ajustes do aluno, no formato CODIGO-N:
 * skip (adiar: fora do semestre N) e add (adicionar: no semestre N). Os ajustes continuam ao mudar uma opção.
 */
export function usePlanOptions() {
  const route = useRoute()
  const router = useRouter()

  const options = computed<PlanOptionsQuery>(() => ({
    track: str(route.query.track), hours: str(route.query.hours), courses: str(route.query.courses),
    skip: toArray(route.query.skip), add: toArray(route.query.add),
  }))

  function update(name: Option, value: string) {
    router.replace({ query: { ...route.query, [name]: value || undefined } })
  }

  // adicionar e adiar a mesma cadeira se anulam: cada link tira o ajuste contrário dela
  const others = (kind: Adjustment, code: string) =>
    toArray(route.query[kind]).filter(v => !v.startsWith(`${code}-`))

  const deferTo = (code: string, term: number) => ({
    query: { ...route.query, add: others('add', code), skip: [...toArray(route.query.skip), `${code}-${term}`] },
  })
  const addTo = (code: string, term: number) => ({
    query: { ...route.query, skip: others('skip', code), add: [...others('add', code), `${code}-${term}`] },
  })
  const undoTo = (kind: Adjustment, value: string) => ({
    query: { ...route.query, [kind]: toArray(route.query[kind]).filter(v => v !== value) },
  })
  const undoAllTo = computed(() => ({ query: { ...route.query, skip: undefined, add: undefined } }))

  return { options, update, deferTo, addTo, undoTo, undoAllTo }
}

const str = (v: unknown) => (typeof v === 'string' && v !== '' ? v : undefined)
