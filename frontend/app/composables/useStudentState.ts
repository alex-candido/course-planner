import type { LocationQuery } from 'vue-router'
import type { StudentQuery } from '~/types/integra'

/**
 * O que o aluno informou fica na URL (done=CODIGO repetido, h.CODIGO=horas): dá para compartilhar, e a
 * etapa 2 e o plano leem o mesmo estado.
 */
export function useStudentState() {
  const route = useRoute()
  const router = useRouter()

  const done = computed<string[]>({
    get: () => toArray(route.query.done),
    set: (codes) => { router.replace({ query: { ...route.query, done: codes.length ? codes : undefined } }) },
  })

  const activityHours = computed<Record<string, number>>(() => Object.fromEntries(Object.entries(route.query)
    .filter(([key, value]) => key.startsWith('h.') && /^\d{1,4}$/.test(String(value)))
    .map(([key, value]) => [key.slice(2), Number(value)])))

  function setHours(code: string, value: string) {
    const clean = /^\d{1,4}$/.test(value) && Number(value) > 0 ? value : undefined
    router.replace({ query: { ...route.query, [`h.${code}`]: clean } })
  }

  /** Só o estado do aluno (sem as opções do plano): vai para a API e para os links entre as etapas. */
  const student = computed<StudentQuery>(() => Object.fromEntries(Object.entries(route.query)
    .filter(([key]) => key === 'done' || key.startsWith('h.'))
    .map(([key, value]) => [key, key === 'done' ? toArray(value) : String(value)])))

  return { done, activityHours, setHours, student }
}

export function toArray(value: LocationQuery[string] | undefined): string[] {
  if (value == null) return []
  return (Array.isArray(value) ? value : [value]).filter((v): v is string => !!v)
}
