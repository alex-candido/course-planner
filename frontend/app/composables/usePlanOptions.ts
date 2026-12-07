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

  /** Mudar uma opção desfaz os "adiar" (eles valem para o plano em que foram feitos). */
  function update(name: Option, value: string) {
    router.replace({ query: { ...route.query, [name]: value || undefined, skip: undefined } })
  }

  /** Link de "adiar": tira a cadeira do semestre N do plano e refaz o plano. */
  const deferTo = (code: string, term: number) => ({
    query: { ...route.query, skip: [...toArray(route.query.skip), `${code}-${term}`] },
  })

  return { options, update, deferTo }
}

const str = (v: unknown) => (typeof v === 'string' && v !== '' ? v : undefined)
