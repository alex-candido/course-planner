<!-- Logo do Integra Universidade: uma rota com três marcos; o último (a formatura) é maior e laranja. -->
<template lang="pug">
span.integra-site-logo
  svg.site-logo-mark(viewBox="0 0 32 32" aria-hidden="true")
    path(d="M5 26 C 13 26, 9 16, 16 16 S 20 6, 26 6" fill="none" stroke="#0f4c5c" stroke-width="2.5" stroke-linecap="round")
    circle(cx="5" cy="26" r="2.6" fill="#0f4c5c")
    circle(cx="16" cy="16" r="2.6" fill="#0f4c5c")
    circle(cx="26" cy="6" r="4.2" fill="#f28c28")
  span.site-logo-name
    | Integra
    span.site-logo-suffix Universidade
</template>

<style>
.integra-site-logo {
  @apply inline-flex items-center gap-2;
  .site-logo-mark { @apply block h-7 w-7; }
  .site-logo-name { @apply font-display text-xl font-bold tracking-tight text-brand; }
  .site-logo-suffix { @apply ml-1.5 font-medium text-muted; }
}
</style>
