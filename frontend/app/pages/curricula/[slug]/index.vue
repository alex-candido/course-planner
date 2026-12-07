<script setup lang="ts">
import type { TranscriptCheck } from '~/types/api'

const { slug, detail, crumbs } = await useCurriculum()
useHead({ title: `${detail.value.course.name} · Integra` })
const { done, activityHours, setHours, studentQuery } = useStudentState()

const { data: check } = await useFetch<TranscriptCheck>(`/api/curricula/${slug}/check`, {
  query: studentQuery, key: `check:${slug}`,
})

const components = computed(() => detail.value.components)
const terms = computed(() => {
  const mandatory = components.value.filter(c => c.mandatory && !c.activity && c.suggestedTerm != null)
  const numbers = [...new Set(mandatory.map(c => c.suggestedTerm!))].sort((a, b) => a - b)
  return numbers.map((n) => {
    const items = mandatory.filter(c => c.suggestedTerm === n)
    const marked = items.filter(c => done.value.includes(c.code)).length
    return { anchor: `term-${n}`, title: `${n}º semestre`, items, marked, complete: marked === items.length }
  })
})
const electives = computed(() => components.value.filter(c => !c.mandatory && !c.activity))
const activities = computed(() => components.value.filter(c => c.activity))
const group = (i: number) => check.value?.progress.groups[i]
const electiveLabel = computed(() => `${hours(Math.min(group(1)?.doneHours ?? 0, detail.value.limits.electiveMinHours))} de ${hours(detail.value.limits.electiveMinHours)}`)
const activityLabel = computed(() => `${hours(Math.min(group(2)?.doneHours ?? 0, group(2)?.requiredHours ?? 0))} de ${hours(group(2)?.requiredHours ?? 0)}`)

// abre no primeiro semestre ainda incompleto; os completos ficam recolhidos (só na chegada, para não fechar
// a seção enquanto o aluno marca)
const firstOpen = terms.value.find(t => !t.complete)?.anchor
const total = computed(() => check.value?.progress.total)
const planTo = computed(() => ({ path: `/curricula/${slug}/plan`, query: studentQuery.value }))
</script>

<template lang="pug">
.integra-page-curriculum
  .curriculum-top
    SiteContainer
      .curriculum-top-inner
        SiteBreadcrumb(:items="[...crumbs, { label: detail.course.name }]")
        TranscriptCourseFacts(:detail="detail")
        CommonSteps(:current="2")
  SiteContainer
    .curriculum-body
      .curriculum-matrix
        p.curriculum-hint Marque o que você já cursou. Os semestres completos ficam recolhidos.
        TranscriptTermSection(v-for="t in terms" :key="t.anchor" v-model="done" :anchor="t.anchor" :title="t.title" :count-label="`${t.marked} de ${t.items.length}`" :items="t.items" :complete="t.complete" :open="t.anchor === firstOpen")
        TranscriptTermSection(v-if="electives.length" v-model="done" anchor="electives" title="Optativas" :count-label="electiveLabel" :items="electives" searchable)
        TranscriptActivitySection(v-if="activities.length" :items="activities" :informed="activityHours" :count-label="activityLabel" :open="!firstOpen" @change="setHours")
      .curriculum-side
        TranscriptProgressPanel(v-if="check" :check="check" :plan-to="planTo")
      TranscriptMobileBar(v-if="total" :percent="percent(total.doneHours, total.requiredHours)" :alerts="check?.alerts.length ?? 0" :plan-to="planTo")
</template>

<style>
.integra-page-curriculum {
  .curriculum-top { @apply border-b border-line bg-white; }
  .curriculum-top-inner { @apply space-y-5 py-6; }
  .curriculum-body { @apply grid items-start gap-6 py-8 pb-28 lg:grid-cols-[1fr_20rem] lg:pb-8; }
  .curriculum-matrix { @apply space-y-3; }
  .curriculum-hint { @apply text-sm text-muted; }
  .curriculum-side { @apply lg:sticky lg:top-6; }
}
</style>
