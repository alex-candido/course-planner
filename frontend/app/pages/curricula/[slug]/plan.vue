<script setup lang="ts">
import type { CatalogItem } from '~/types/integra'

// Etapa 3: o plano até a formatura, com opções (trilha, carga) e "adiar" na URL.
const route = useRoute()
const slug = route.params.slug as string
const { fetchCurriculum, fetchPlan } = useCurricula()
const { data: detail, error } = await useAsyncData(`curriculum:${slug}`, () => fetchCurriculum(slug))
if (error.value || !detail.value) {
  throw createError({ statusCode: 404, statusMessage: 'Estrutura curricular não encontrada', fatal: true })
}
const course = computed(() => detail.value?.course ?? {})
useSeoMeta({ title: () => `Plano · ${course.value.name} · Integra Universidade` })

const { student } = useStudentState()
const { options, update, deferTo, addTo, undoTo, undoAllTo } = usePlanOptions()
const { data: plan } = await useAsyncData(`plan:${slug}`, () => fetchPlan(slug, student.value, options.value), {
  watch: [student, options],
})

// cada cadeira da estrutura pelo código: nome e detalhes para "+ adicionar" e para os ajustes
const catalog = computed(() => {
  const track = new Set(detail.value?.tracks?.find(t => t.slug === plan.value?.track)?.components ?? [])
  return new Map<string, CatalogItem>((detail.value?.components ?? []).map(c => [c.code ?? '', {
    code: c.code ?? '', name: c.name ?? '', hours: c.hours ?? 0, inTrack: track.has(c.code ?? ''),
    label: c.activity ? (c.kind ?? '') : (c.mandatory ? 'Obrigatória' : 'Optativa'),
  }]))
})

const crumbs = computed(() => detail.value ? courseCrumbs(detail.value) : [])
const context = computed(() => detail.value ? curriculumContext(detail.value) : '')
// leva também as opções do plano (trilha, carga, adiar): a etapa 2 as mantém na URL e devolve ao voltar
const editTo = computed(() => ({ path: `/curricula/${slug}`, query: route.query }))
// resumo congelado ao salvar (aparece em Meus planos)
const summary = computed(() => {
  if (!plan.value) return ''
  const total = plan.value.progress?.total ?? {}
  const track = detail.value?.tracks?.find(t => t.slug === plan.value?.track)
  const terms = plan.value.terms?.length ?? 0
  return [`${percent(total.doneHours ?? 0, total.requiredHours ?? 0)}% concluído`,
    plan.value.graduation ? `formatura em ${plan.value.graduation} (${count(terms, 'semestre', 'semestres')})` : 'pronto para se formar',
    track ? `trilha ${track.name}` : null].filter(Boolean).join(' · ')
})
</script>

<template lang="pug">
.integra-page-plan
  .plan-top
    SiteContainer
      .plan-top-inner
        SiteBreadcrumb(:items="[...crumbs, { label: course.name ?? '', to: editTo }, { label: 'Plano' }]")
        .plan-heading
          div
            h1.plan-title {{ course.name }}
            p.plan-facts {{ context }}
          PlanActions(:edit-to="editTo" :course="course.name ?? ''" :context="context" :summary="summary")
        CommonSteps(:current="3" :links="[crumbs[2]?.to, editTo, undefined]")
  SiteContainer
    .plan-body(v-if="plan")
      PlanSummary(:plan="plan")
      PlanOptions(:plan="plan" :tracks="detail?.tracks ?? []" @change="update")
      PlanAdjustments(v-if="plan.adjustments?.length" :plan="plan" :catalog="catalog" :undo-to="undoTo" :undo-all-to="undoAllTo")
      PlanTabs(:plan="plan" :catalog="catalog" :defer-to="deferTo" :add-to="addTo" :edit-to="editTo")
</template>

<style>
.integra-page-plan {
  .plan-top { @apply border-b border-line bg-white; }
  .plan-top-inner { @apply space-y-5 py-6; }
  .plan-heading { @apply flex flex-wrap items-end justify-between gap-4; }
  .plan-title { @apply font-display text-3xl font-bold tracking-tight; }
  .plan-facts { @apply mt-1 text-sm text-muted; }
  .plan-body { @apply space-y-6 py-8; }
}
</style>
