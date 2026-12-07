<!-- Um plano salvo: nome, data, curso, resumo congelado e as ações (apagar pede confirmação aqui mesmo). -->
<script setup lang="ts">
import { ArrowRight } from '@lucide/vue'
import type { SavedPlan } from '~/composables/useSavedPlans'

const props = defineProps<{ plan: SavedPlan }>()
const { duplicate, rename, remove } = useSavedPlans()
const renaming = ref(false)
const confirming = ref(false)
const newName = ref('')
const input = ref<HTMLInputElement>()
const date = computed(() => new Date(props.plan.savedAt).toLocaleDateString('pt-BR', { day: 'numeric', month: 'short', year: 'numeric' }))

async function startRename() {
  newName.value = props.plan.name
  renaming.value = true
  await nextTick()
  input.value?.select()
}
function submitRename() {
  rename(props.plan, newName.value)
  renaming.value = false
}
</script>

<template lang="pug">
li.integra-plans-saved-plan
  .saved-plan-head
    p.saved-plan-name(v-if="!renaming") {{ plan.name }}
    form.saved-plan-rename(v-else @submit.prevent="submitRename")
      input.saved-plan-rename-input(ref="input" v-model="newName" type="text" maxlength="60" aria-label="Novo nome")
      button.btn-primary(type="submit") Salvar
      button.btn-secondary(type="button" @click="renaming = false") Cancelar
    span.saved-plan-date Salvo em {{ date }}
  p.saved-plan-course
    span.saved-plan-course-name {{ plan.course }}
    span.saved-plan-context {{ plan.context }}
  p.saved-plan-summary {{ plan.summary }}
  .saved-plan-actions(v-if="!confirming")
    NuxtLink.btn-primary(:to="plan.url")
      span Abrir
      ArrowRight.size-4
    button.btn-secondary(type="button" @click="duplicate(plan)") Duplicar
    button.btn-secondary(type="button" @click="startRename") Renomear
    button.saved-plan-delete(type="button" @click="confirming = true") Apagar
  .saved-plan-confirm(v-else role="alert")
    span.saved-plan-confirm-text Apagar este plano? Não dá para desfazer.
    button.btn-secondary(type="button" @click="confirming = false") Cancelar
    button.saved-plan-delete-confirm(type="button" @click="remove(plan)") Sim, apagar
</template>

<style>
.integra-plans-saved-plan {
  @apply card space-y-2;
  .saved-plan-head { @apply flex flex-wrap items-center justify-between gap-2; }
  .saved-plan-name { @apply font-display text-lg font-bold; }
  .saved-plan-date { @apply text-xs text-muted; }
  .saved-plan-rename { @apply flex flex-wrap gap-2; }
  .saved-plan-rename-input { @apply field h-10 w-64; }
  .saved-plan-course { @apply flex flex-wrap gap-x-2 text-sm; }
  .saved-plan-course-name { @apply font-medium; }
  .saved-plan-context { @apply text-muted; }
  .saved-plan-summary { @apply rounded-lg bg-canvas px-3 py-2 text-sm; }
  .saved-plan-actions { @apply flex flex-wrap items-center gap-2 pt-2; }
  .saved-plan-actions .btn-primary { @apply gap-1.5; }
  .saved-plan-actions, .saved-plan-confirm {
    .btn-primary, .btn-secondary, .saved-plan-delete, .saved-plan-delete-confirm { @apply px-3 py-1.5 text-xs; }
  }
  .saved-plan-delete { @apply btn ml-auto text-muted hover:text-ink hover:underline; }
  .saved-plan-confirm { @apply flex flex-wrap items-center gap-2 pt-2; }
  .saved-plan-confirm-text { @apply mr-auto text-sm font-medium; }
  .saved-plan-delete-confirm { @apply btn border border-transparent bg-red-600 text-white hover:bg-red-700; }
}
</style>
