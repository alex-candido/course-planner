import { useLocalStorage } from '@vueuse/core'

// Planos salvos só neste navegador (localStorage, sem login). A URL guarda o plano inteiro.
export interface SavedPlan {
  id: string, name: string, course: string, context: string, summary: string, url: string, savedAt: string
}

export function useSavedPlans() {
  const plans = useLocalStorage<SavedPlan[]>('integra.plans', [])
  const newId = () => Date.now().toString(36)

  function save(plan: Omit<SavedPlan, 'id' | 'savedAt'>) {
    plans.value = [{ ...plan, id: newId(), savedAt: new Date().toISOString() }, ...plans.value]
  }
  function duplicate(plan: SavedPlan) {
    save({ ...plan, name: `${plan.name} (cópia)` })
  }
  function rename(plan: SavedPlan, name: string) {
    plans.value = plans.value.map(p => p.id === plan.id ? { ...p, name: name.trim() || p.name } : p)
  }
  function remove(plan: SavedPlan) {
    plans.value = plans.value.filter(p => p.id !== plan.id)
  }
  return { plans, save, duplicate, rename, remove }
}
