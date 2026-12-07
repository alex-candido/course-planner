<script setup lang="ts">
import type { CatalogItem } from '~/types/integra'

const route = useRoute()
const slug = route.params.slug as string
const { fetchCurriculum, fetchPlan } = useCurricula()
const { data: detail, error } = await useAsyncData(`curriculum:${slug}`, () => fetchCurriculum(slug))
if (error.value || !detail.value) {
  throw createError({ statusCode: 404, statusMessage: 'Estrutura curricular não encontrada', fatal: true })
}
const curriculum = computed(() => detail.value!)
const course = computed(() => curriculum.value.course)
useSeoMeta({ title: () => `Plano · ${course.value.name} · Integra Universidade` })

const { student } = useStudentState()
const { options, update, deferTo, addTo, undoTo, undoAllTo } = usePlanOptions()
const { data: plan } = await useAsyncData(
  `plan:${slug}`,
  () => fetchPlan(slug, student.value, options.value),
  { watch: [student, options] },
)

const catalog = computed(() => {
  const track = new Set(curriculum.value.tracks.find(t => t.slug === plan.value?.track)?.components ?? [])
  return new Map<string, CatalogItem>(curriculum.value.components.map(c => [c.code, {
    code: c.code, name: c.name, hours: c.hours, inTrack: track.has(c.code),
    label: c.activity ? c.kind : (c.mandatory ? 'Obrigatória' : 'Optativa'),
  }]))
})

const crumbs = computed(() => courseCrumbs(curriculum.value))
const context = computed(() => curriculumContext(curriculum.value))
const editTo = computed(() => ({ path: `/curricula/${slug}`, query: route.query }))
const summary = computed(() => {
  if (!plan.value) return ''
  const total = plan.value.progress.total
  const track = curriculum.value.tracks.find(t => t.slug === plan.value?.track)
  const terms = count(plan.value.terms.length, 'semestre', 'semestres')
  const graduation = plan.value.graduation
    ? `formatura em ${plan.value.graduation} (${terms})`
    : 'pronto para se formar'

  return [
    `${percent(total.doneHours, total.requiredHours)}% concluído`,
    graduation,
    track ? `trilha ${track.name}` : null,
  ].filter(Boolean).join(' · ')
})
</script>

<template lang="pug">
.integra-page-plan
  .plan-top
    SiteContainer
      .plan-top-inner
        SiteBreadcrumb(:items="[...crumbs, { label: course.name, to: editTo }, { label: 'Plano' }]")
        .plan-heading
          div
            h1.plan-title {{ course.name }}
            p.plan-facts {{ context }}
          PlanActions(:edit-to="editTo" :course="course.name" :context="context" :summary="summary")
        CommonSteps(:current="3" :links="[crumbs[2]?.to, editTo, undefined]")
  SiteContainer
    .plan-body(v-if="plan")
      PlanSummary(:plan="plan")
      PlanOptions(:plan="plan" :tracks="curriculum.tracks" @change="update")
      PlanAdjustments(
        v-if="plan.adjustments.length" :plan="plan" :catalog="catalog" :undo-to="undoTo"
        :undo-all-to="undoAllTo")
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
