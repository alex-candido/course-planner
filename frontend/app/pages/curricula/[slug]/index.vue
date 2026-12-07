<script setup lang="ts">
const route = useRoute()
const slug = route.params.slug as string
const { fetchCurriculum, fetchCheck } = useCurricula()
const { data: detail, error } = await useAsyncData(`curriculum:${slug}`, () => fetchCurriculum(slug))
if (error.value || !detail.value) {
  throw createError({ statusCode: 404, statusMessage: 'Estrutura curricular não encontrada', fatal: true })
}
const curriculum = computed(() => detail.value!)
const course = computed(() => curriculum.value.course)
useSeoMeta({ title: () => `${course.value.name} · Integra Universidade` })

const { done, activityHours, setHours, student } = useStudentState()
const { data: check } = await useAsyncData(
  `check:${slug}`,
  () => fetchCheck(slug, student.value),
  { watch: [student] },
)

const crumbs = computed(() => courseCrumbs(curriculum.value))
const limits = computed(() => curriculum.value.limits)
const components = computed(() => curriculum.value.components)
const terms = computed(() => termGroups(components.value, done.value))
const electives = computed(() => components.value.filter(c => !c.mandatory && !c.activity))
const activities = computed(() => components.value.filter(c => c.activity))
const group = (i: number) => check.value?.progress.groups[i]
const electiveLabel = computed(() => hoursOf(group(1)?.doneHours ?? 0, limits.value.electiveMinHours))
const activityLabel = computed(() => hoursOf(group(2)?.doneHours ?? 0, group(2)?.requiredHours ?? 0))

const firstOpen = terms.value.find(t => !t.complete)?.anchor
const total = computed(() => check.value?.progress.total)
const planTo = computed(() => ({ path: `/curricula/${slug}/plan`, query: route.query }))
</script>

<template lang="pug">
.integra-page-curriculum
  .curriculum-top
    SiteContainer
      .curriculum-top-inner
        SiteBreadcrumb(:items="[...crumbs, { label: course.name }]")
        CurriculaCourseFacts(:detail="curriculum")
        CommonSteps(:current="2" :links="[crumbs[2]?.to, undefined, planTo]")
  SiteContainer
    .curriculum-body
      .curriculum-matrix
        p.curriculum-hint Marque o que você já cursou. Os semestres completos ficam recolhidos.
        CurriculaTermSection(
          v-for="t in terms" :key="t.anchor" v-model="done"
          :anchor="t.anchor" :title="t.title" :items="t.items"
          :count-label="`${t.marked} de ${t.items.length}`"
          :complete="t.complete" :open="t.anchor === firstOpen")
        CurriculaTermSection(
          v-if="electives.length" v-model="done"
          anchor="electives" title="Optativas" :items="electives"
          :count-label="electiveLabel" searchable)
        CurriculaActivitySection(
          v-if="activities.length" :items="activities" :informed="activityHours"
          :count-label="activityLabel" :open="!firstOpen" @change="setHours")
      .curriculum-side
        CurriculaProgressPanel(v-if="check" :check="check" :plan-to="planTo")
      CurriculaMobileBar(
        v-if="total" :plan-to="planTo"
        :percent="percent(total.doneHours, total.requiredHours)"
        :alerts="check?.alerts.length ?? 0")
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
