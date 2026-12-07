<script setup lang="ts">
import type { InstitutionDetail } from '~/types/api'

const route = useRoute()
const { data, error } = await useFetch<InstitutionDetail>(`/api/institutions/${route.params.slug}`)
if (error.value || !data.value) throw createError({ statusCode: 404, statusMessage: 'Instituição não encontrada', fatal: true })
const detail = data as Ref<InstitutionDetail>
useHead({ title: `${detail.value.institution.acronym} · Integra` })

const q = useQueryState('q')
const campus = useQueryState('campus')
const shift = useQueryState('shift')
const degree = useQueryState('degree')

const allCourses = computed(() => detail.value.campuses.flatMap(c => c.courses))
const unique = (pairs: [string, string][]) => [...new Map(pairs).entries()].map(([value, label]) => ({ value, label }))
const campuses = computed(() => detail.value.campuses.map(c => ({ value: c.slug, label: c.name.replace(/^Campus d[aeo]s? /, '') })))
const shifts = computed(() => unique(allCourses.value.map(c => [c.shift, c.shiftLabel])))
const degrees = computed(() => unique(allCourses.value.map(c => [c.degree, c.degreeLabel])))
const summary = computed(() => `${count(allCourses.value.length, 'curso', 'cursos')} · ${count(detail.value.campuses.length, 'campus', 'campi')}`)

const filtered = computed(() => !!(q.value || campus.value || shift.value || degree.value))
const groups = computed(() => detail.value.campuses
  .filter(c => !campus.value || c.slug === campus.value)
  .map(c => ({ ...c, courses: c.courses.filter(course =>
    (!q.value || plain(course.name).includes(plain(q.value.trim())))
    && (!shift.value || course.shift === shift.value)
    && (!degree.value || course.degree === degree.value)) }))
  .filter(c => c.courses.length))

function clear() {
  navigateTo({ query: {} }, { replace: true })
}
</script>

<template lang="pug">
.integra-page-institution
  .institution-top
    SiteContainer
      .institution-top-inner
        SiteBreadcrumb(:items="[{ label: 'Início', to: '/' }, { label: detail.institution.acronym }]")
        InstitutionHeader(:institution="detail.institution" :summary="summary")
  SiteContainer
    .institution-body
      InstitutionCourseSearch(v-if="allCourses.length" v-model:q="q" v-model:campus="campus" v-model:shift="shift" v-model:degree="degree" :campuses="campuses" :shifts="shifts" :degrees="degrees")
      InstitutionCourseResults(:campuses="groups" :acronym="detail.institution.acronym" :filtered="filtered" :has-courses="allCourses.length > 0" :campus="campus" @clear="clear" @show-campus="campus = $event")
</template>

<style>
.integra-page-institution {
  .institution-top { @apply border-b border-line bg-white; }
  .institution-top-inner { @apply py-6; }
  .institution-body { @apply py-8; }
}
</style>
