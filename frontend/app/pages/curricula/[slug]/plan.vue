<script setup lang="ts">
import type { PlanView } from '~/types/api'

const { slug, detail, crumbs } = await useCurriculum()
useHead({ title: `Plano · ${detail.value.course.name} · Integra` })
const route = useRoute()
const router = useRouter()
const { studentQuery } = useStudentState()

const { data: plan } = await useFetch<PlanView>(`/api/curricula/${slug}/plan`, {
  query: computed(() => route.query), key: `plan:${slug}`,
})

const editTo = computed(() => ({ path: `/curricula/${slug}`, query: studentQuery.value }))
// mudar uma opção desfaz os "adiar" (eles valem para o plano em que foram feitos)
function setOption(name: 'track' | 'hours' | 'courses', value: string) {
  router.replace({ query: { ...route.query, [name]: value || undefined, skip: undefined } })
}
const deferTo = (code: string, term: number) => ({
  query: { ...route.query, skip: [...toArray(route.query.skip), `${code}-${term}`] },
})

const course = detail.value.course
const context = `${course.institutionAcronym} · ${course.campusName} · Estrutura ${detail.value.code}`
const summary = computed(() => {
  if (!plan.value) return ''
  const { total } = plan.value.progress
  const track = detail.value.tracks.find(t => t.slug === plan.value!.track)
  return [`${percent(total.doneHours, total.requiredHours)}% concluído`,
    plan.value.graduation ? `formatura em ${plan.value.graduation} (${count(plan.value.terms.length, 'semestre', 'semestres')})` : 'pronto para se formar',
    track ? `trilha ${track.name}` : null].filter(Boolean).join(' · ')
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
        CommonSteps(:current="3")
  SiteContainer
    .plan-body(v-if="plan")
      PlanSummary(:plan="plan")
      PlanOptions(:plan="plan" :tracks="detail.tracks" @change="setOption")
      PlanTabs(:plan="plan" :defer-to="deferTo")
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
