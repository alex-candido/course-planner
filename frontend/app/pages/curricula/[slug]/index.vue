<script setup lang="ts">
// Etapa 2: a matriz para marcar o que já cursou e o painel ao vivo (progresso e avisos).
const route = useRoute()
const slug = route.params.slug as string
const { fetchCurriculum, fetchCheck } = useCurricula()
const { data: detail, error } = await useAsyncData(`curriculum:${slug}`, () => fetchCurriculum(slug))
if (error.value || !detail.value) {
  throw createError({ statusCode: 404, statusMessage: 'Estrutura curricular não encontrada', fatal: true })
}
const course = computed(() => detail.value?.course ?? {})
useSeoMeta({ title: () => `${course.value.name} · Integra Universidade` })

const { done, activityHours, setHours, student } = useStudentState()
const { data: check } = await useAsyncData(`check:${slug}`, () => fetchCheck(slug, student.value), { watch: [student] })

const crumbs = computed(() => detail.value ? courseCrumbs(detail.value) : [])
const limits = computed(() => detail.value?.limits ?? {})
const components = computed(() => detail.value?.components ?? [])
const terms = computed(() => {
  const mandatory = components.value.filter(c => c.mandatory && !c.activity && c.suggestedTerm != null)
  const numbers = [...new Set(mandatory.map(c => c.suggestedTerm ?? 0))].sort((a, b) => a - b)
  return numbers.map((n) => {
    const items = mandatory.filter(c => c.suggestedTerm === n)
    const marked = items.filter(c => done.value.includes(c.code ?? '')).length
    return { anchor: `term-${n}`, title: `${n}º semestre`, items, marked, complete: marked === items.length }
  })
})
const electives = computed(() => components.value.filter(c => !c.mandatory && !c.activity))
const activities = computed(() => components.value.filter(c => c.activity))
const group = (i: number) => check.value?.progress?.groups?.[i]
const electiveLabel = computed(() => `${hours(Math.min(group(1)?.doneHours ?? 0, limits.value.electiveMinHours ?? 0))} de ${hours(limits.value.electiveMinHours ?? 0)}`)
const activityLabel = computed(() => `${hours(Math.min(group(2)?.doneHours ?? 0, group(2)?.requiredHours ?? 0))} de ${hours(group(2)?.requiredHours ?? 0)}`)

// abre no primeiro semestre ainda incompleto; os completos ficam recolhidos (só na chegada, para não fechar
// a seção enquanto o aluno marca)
const firstOpen = terms.value.find(t => !t.complete)?.anchor
const total = computed(() => check.value?.progress?.total)
const planTo = computed(() => ({ path: `/curricula/${slug}/plan`, query: route.query }))
</script>

<template lang="pug">
.integra-page-curriculum
  .curriculum-top
    SiteContainer
      .curriculum-top-inner
        SiteBreadcrumb(:items="[...crumbs, { label: course.name ?? '' }]")
        CurriculaCourseFacts(v-if="detail" :detail="detail")
        CommonSteps(:current="2" :links="[crumbs[2]?.to, undefined, planTo]")
  SiteContainer
    .curriculum-body
      .curriculum-matrix
        p.curriculum-hint Marque o que você já cursou. Os semestres completos ficam recolhidos.
        CurriculaTermSection(v-for="t in terms" :key="t.anchor" v-model="done" :anchor="t.anchor" :title="t.title" :count-label="`${t.marked} de ${t.items.length}`" :items="t.items" :complete="t.complete" :open="t.anchor === firstOpen")
        CurriculaTermSection(v-if="electives.length" v-model="done" anchor="electives" title="Optativas" :count-label="electiveLabel" :items="electives" searchable)
        CurriculaActivitySection(v-if="activities.length" :items="activities" :informed="activityHours" :count-label="activityLabel" :open="!firstOpen" @change="setHours")
      .curriculum-side
        CurriculaProgressPanel(v-if="check" :check="check" :plan-to="planTo")
      CurriculaMobileBar(v-if="total" :percent="percent(total.doneHours ?? 0, total.requiredHours ?? 0)" :alerts="check?.alerts.length ?? 0" :plan-to="planTo")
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
