// Planos salvos no navegador (localStorage, sem login). Carregado antes do Alpine em todas as páginas.
const PLANS_KEY = "integra.plans";

function readPlans() {
  try {
    return JSON.parse(localStorage.getItem(PLANS_KEY)) || [];
  } catch {
    return [];
  }
}

function writePlans(plans) {
  localStorage.setItem(PLANS_KEY, JSON.stringify(plans));
}

document.addEventListener("alpine:init", () => {
  // Botão "Salvar plano" da etapa 3: pede um nome e guarda o link do plano com o resumo de agora.
  // O resumo é lido na hora (o htmx pode ter refeito o plano depois que a página abriu).
  Alpine.data("savePlan", () => ({
    naming: false,
    saved: false,
    name: "",
    init() {
      this.name = this.$root.dataset.course;
    },
    save() {
      const { course, context } = this.$root.dataset;
      const summary = document.getElementById("plan-result").dataset.summary;
      const plans = readPlans();
      plans.unshift({
        id: Date.now().toString(36),
        name: this.name.trim() || course,
        course,
        context,
        summary,
        url: location.pathname + location.search,
        savedAt: new Date().toISOString(),
      });
      writePlans(plans);
      this.naming = false;
      this.saved = true;
    },
  }));

  // Página "Meus planos": lista, duplica, renomeia e apaga (com confirmação na própria página).
  Alpine.data("myPlans", () => ({
    plans: [],
    renaming: null,
    newName: "",
    confirming: null,
    init() {
      this.plans = readPlans();
    },
    date(plan) {
      return new Date(plan.savedAt).toLocaleDateString("pt-BR", { day: "numeric", month: "short", year: "numeric" });
    },
    duplicate(plan) {
      const copy = { ...plan, id: Date.now().toString(36), name: plan.name + " (cópia)", savedAt: new Date().toISOString() };
      this.plans.unshift(copy);
      writePlans(this.plans);
    },
    startRename(plan) {
      this.renaming = plan.id;
      this.newName = plan.name;
    },
    rename(plan) {
      plan.name = this.newName.trim() || plan.name;
      this.renaming = null;
      writePlans(this.plans);
    },
    remove(plan) {
      this.plans = this.plans.filter((p) => p.id !== plan.id);
      this.confirming = null;
      writePlans(this.plans);
    },
  }));
});
