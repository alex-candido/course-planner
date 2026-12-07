<!-- Rodapé: marca, o que o app faz, origem dos dados e o trabalho de POO. -->
<template lang="pug">
footer.integra-site-footer
  SiteContainer
    .site-footer-bar
      div
        SiteLogo
        p.site-footer-text Quanto falta, o que dá para cursar agora e um plano até a formatura.
      div.site-footer-notes
        p Dados das estruturas curriculares públicas (SIGAA).
        p Trabalho final de Programação Orientada a Objetos (SMD0017) · UFC
</template>

<style>
.integra-site-footer {
  @apply border-t border-line bg-white py-8 text-sm text-muted;
  .site-footer-bar { @apply flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between; }
  .site-footer-text { @apply mt-2 max-w-sm; }
  .site-footer-notes { @apply space-y-1 text-xs sm:text-right; }
}
</style>
