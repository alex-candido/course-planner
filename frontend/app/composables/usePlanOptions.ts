import type { PlanOptionsQuery } from '~/types/integra'

type Option = 'track' | 'hours' | 'courses'

/** Opções do plano na URL (?track=&hours=&courses=&skip=CODIGO-N). "Adiar" acrescenta um skip. */
export function usePlanOptions() {
  const route = useRoute()
  const router = useRouter()

  const options = computed<PlanOptionsQuery>(() => ({
    track: str(route.query.track), hours: str(route.query.hours), courses: str(route.query.courses),
    skip: toArray(route.query.skip),
  }))

  /** Os "adiar" continuam ao mudar uma opção; o que deixar de valer não muda nada no plano. */
  function update(name: Option, value: string) {
    router.replace({ query: { ...route.query, [name]: value || undefined } })
  }

  /** Link de "adiar": tira a cadeira do semestre N do plano e refaz o plano. */
  const deferTo = (code: string, term: number) => ({
    query: { ...route.query, skip: [...toArray(route.query.skip), `${code}-${term}`] },
  })

  /** Links para desfazer um "adiar" (CODIGO-N) ou todos. */
  const undoTo = (skip: string) => ({
    query: { ...route.query, skip: toArray(route.query.skip).filter(s => s !== skip) },
  })
  const undoAllTo = computed(() => ({ query: { ...route.query, skip: undefined } }))

  return { options, update, deferTo, undoTo, undoAllTo }
}

const str = (v: unknown) => (typeof v === 'string' && v !== '' ? v : undefined)
