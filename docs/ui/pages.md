# Páginas: especificação da interface

Decisões de UX das telas do site (`frontend/`, Nuxt), que lê a API do backend. Só dados reais: o que está no seed.

## Fluxo

| # | Página | Endereço | Objetivo | Situação |
|---|---|---|---|---|
| 1 | Início | `/` | encontrar a instituição | **fechada** |
| 2 | Instituição | `/institutions/{slug}` | encontrar o curso na instituição | **fechada** |
| 3 | Etapa 2: o que já cursei | `/curricula/{slug}` | informar a situação do aluno | **fechada** |
| 4 | Etapa 3: o plano | `/curricula/{slug}/plan?…` | o caminho até a formatura | **fechada** (refinar depois) |
| 5 | Meus planos | `/plans` | voltar a planos salvos (localStorage) | **fechada** |

## Rotas (estilo `shallow` do Rails) — fechadas
Nome do recurso antes do identificador, em inglês (textos da tela em português). As **listas** ficam aninhadas no pai; os **itens** ficam no primeiro nível, porque têm identificador único no sistema.

```ruby
# equivalente em Rails (config/routes.rb)
root "home#index"
resources :institutions, only: [:index, :show], shallow: true do
  resources :campuses, only: [:index, :show] do
    resources :courses, only: [:index, :show] do
      resources :curricula, only: [:show] do
        resource :plan, only: [:show]
      end
    end
  end
end
resources :plans, only: [:index]
```

| Ação | Rota | Página |
|---|---|---|
| `institutions#index` | `/institutions` | redireciona para a inicial |
| `institutions#show` | `/institutions/ufc` | Instituição |
| `courses#index` | `/campuses/{slug}/courses` | lista de um campus (se precisar) |
| `courses#show` | `/courses/ufc-pici-engenharia-de-computacao` | ficha do curso (se precisar) |
| `curricula#show` | `/curricula/ufc-pici-engenharia-de-computacao-2024-1` | Etapa 2 |
| `plans#show` | `/curricula/ufc-pici-engenharia-de-computacao-2024-1/plan` | Etapa 3 |
| `plans#index` | `/plans` | Meus planos |

No Spring: um controller por recurso (`InstitutionController`, `CourseController`, `CurriculumController`, `PlanController`), cada um com o seu `@RequestMapping`.
**Ajuste de modelo (depois da UI):** `slug` único no sistema para curso e estrutura curricular (hoje é único só dentro do pai).


## Regras para todas as páginas
- O estado fica na **URL** (compartilhar, favoritos). "Salvar plano" guarda no `localStorage`; sem login.
- **Nomes em vez de códigos**; o código só como detalhe discreto.
- **Uma ação principal por tela**; cor reservada à situação das cadeiras (concluída, pode cursar, bloqueada).
- **Ícones** Lucide (SVG, mixin `+icon`), poucos e sempre com rótulo.
- **Cada número vem de um único lugar no Java**; o template só lê campos (nada de método no Pug).
- As páginas vêm renderizadas do servidor (Nuxt SSR); busca, filtros e o painel ao vivo rodam no navegador.
- **Trilha (breadcrumb) linkável:** todo item é link para a sua página, menos o último (a página atual, sem link e marcado com `aria-current="page"`). O campus leva à instituição filtrada por ele. Ex.: Início (`/`) › UFC (`/institutions/ufc`) › Campus do Pici (`/institutions/ufc?campus=pici`) › Engenharia de Computação.

## 1. Início (`/`) — fechada
Objetivo: levar o aluno até a instituição. De cima para baixo:

1. **Header:** logo (início), "Meus planos", "Sobre".
2. **Banner:** título e uma frase do que o app faz.
3. **Instituições:**
   - **Busca só de instituições** (no curso, a busca fica na página da instituição): por sigla ("ufc"), nome ("federal do ceará") ou cidade da sede ("fortaleza"); ignora acentos e maiúsculas, casa por pedaço.
   - **Filtros:** categoria administrativa (Todas, Federais, Estaduais, Municipais, Particulares) e estado (UF). Combinam entre si e com a busca. Ficam na URL (`/?q=ufc&category=federal&uf=CE`).
   - **Prévia por categoria** com "Todas": cada grupo mostra até 4 cards e "ver todas (N)"; grupo vazio não aparece. Clicar numa categoria mostra o grupo completo.
   - **Card / resultado:** sigla em destaque, nome completo, selo da categoria, tipo (Universidade, Instituto Federal, Centro Universitário, Faculdade), cidade/UF da sede, cursos no catálogo ("3 cursos"). Clique → página da instituição.
   - **Resultados ao digitar**, respeitando os filtros (o catálogo vem inteiro da API e é filtrado no site).
   - **Sem resultado:** "Ainda não temos *X* no catálogo", lembrando os filtros ativos.
4. **Como funciona:** três passos com ícone e uma frase (escolha o curso; marque o que já cursou, o app avisa se algo não bate; veja e salve o plano).
5. **Footer:** logo, origem dos dados (estruturas curriculares públicas, SIGAA), trabalho de POO (SMD0017, UFC), repositório.

Fica de fora de propósito: contagens de cadeiras, horas e turno (vão para a instituição e para a ficha do curso).

**Contexto:** o Censo da Educação Superior 2024 (Inep) registra 317 instituições públicas (122 federais, 139 estaduais, 56 municipais) e 2.561 no total. Por isso a busca e os filtros são o centro, e não uma lista com tudo.

**Ajustes de modelo (depois da UI):** `Institution` ganha categoria administrativa (`FEDERAL(0)`, `STATE(1)`, `MUNICIPAL(2)`, `PRIVATE(3)`), organização acadêmica (universidade, instituto federal, centro universitário, faculdade) e cidade/UF da sede. O título da seção é "Instituições".

## 2. Instituição (`/{instituição}`) — fechada
Objetivo: encontrar o curso dentro da instituição.

1. **Trilha:** "Início › UFC" (continua nas páginas seguintes: "Início › UFC › Campus do Pici › Engenharia de Computação").
2. **Cabeçalho:** sigla, selos de categoria (Federal…) e tipo (Universidade…), nome completo, cidade/UF da sede, resumo ("3 cursos · 1 campus").
3. **Filtros:** busca **só de cursos** desta instituição (ao digitar); campus em botões; turno e grau em listas. Combinam e ficam na URL (`/institutions/ufc?campus=pici&shift=night&q=eng`).
4. **Cursos agrupados por campus** (título do grupo: nome do campus e cidade/UF):
   - linha do curso: nome + perfil numa linha (grau · turno · duração padrão · horas);
   - clique → etapa 2 na estrutura vigente; com mais de uma estrutura, "outras estruturas" para o aluno escolher a dele (ex.: 2015.1 para quem entrou antes);
   - sem resultado: "Nenhum curso com esses filtros" + limpar filtros.

Fica de fora: número de cadeiras e listas de disciplinas (vão para a ficha do curso, na etapa 2).

## 3. Etapa 2: o que já cursei (`/curricula/{slug}`) — fechada
Objetivo: o aluno informar a situação dele. A trilha e a carga por semestre **não** ficam aqui (são opções do plano, na etapa 3).

1. **Trilha:** Início › UFC › Campus do Pici › Engenharia de Computação (todos linkáveis, menos o último).
2. **Ficha do curso numa linha:** instituição · campus · grau · turno · duração · horas. Seletor da estrutura curricular (na vigente; quem entrou antes troca, ex.: 2015.1).
3. **Indicador de etapas:** ① Curso – ② O que já cursei – ③ Plano.
4. **Matriz em seções recolhíveis (Alpine):**
   - um semestre por seção, com "x de y" no título e "marcar todas";
   - cadeira: nome + check; código e horas discretos;
   - optativas numa seção própria, com busca;
   - atividades numa seção própria, com campo de horas (TCC, estágio, complementares, extensão);
   - abre no primeiro semestre ainda incompleto; os completos ficam recolhidos.
5. **Painel lateral fixo, ao vivo** (`/api/curricula/{slug}/check` a cada marcação):
   - progresso: total (percentual e horas) e por grupo (obrigatórias, optativas, atividades);
   - **alertas de coerência** com contagem no título; linguagem simples; clicar leva à cadeira. Avisam, **não bloqueiam** (pode haver equivalência ou dispensa):
     - cadeira marcada sem o pré-requisito;
     - horas de atividade acima do exigido;
     - semestre adiantado com um anterior vazio (aviso leve);
   - ação principal: "Ver meu plano →".
   - No celular: barra fixa embaixo (percentual, nº de alertas, botão), que abre por cima.

Fica de fora: "o que esta cadeira libera" com códigos (se voltar, como dica ao passar o mouse, com nomes).

## 4. Etapa 3: o plano (`/curricula/{slug}/plan?…`) — fechada (refinar depois)
Objetivo: responder "quando me formo e o que curso em cada semestre".

1. **Trilha e etapas:** a trilha terminando em "Plano"; indicador com a etapa ③ ativa.
2. **Resumo em destaque:** "Faltam X h" com a barra do total e "Formatura prevista: 2030.1 (7 semestres)". Os semestres do plano têm o nome do calendário ("2027.1 · próximo semestre", "2027.2"…), não "1º semestre", para não confundir com o semestre do curso. Se o plano não fecha (bloqueadas ou optativas que não couberam), um aviso explica o que falta.
3. **Opções do plano:** trilha de interesse (optativas dela primeiro, marcadas com ★) e carga por semestre (horas e/ou cadeiras). Mudar uma opção regera o plano na hora; tudo na URL. Os "adiar" em vigor aparecem logo abaixo, um chip por cadeira ("Cálculo I · fora de 2027.1 ✕"), com ✕ para desfazer e "desfazer todas"; continuam valendo quando a trilha ou a carga muda.
4. **Abas:**
   - **Plano:** um cartão por semestre (horas e cadeiras; trilha com ★). Cada cadeira tem **"adiar"** (sai do semestre e o plano é regerado sem ela naquele período). Atividades que não entram em semestre aparecem em "Ao longo do curso".
   - **Pode cursar agora:** obrigatórias primeiro, depois as da trilha, depois as outras optativas.
   - **Bloqueadas:** cada uma com o **nome** do que falta ("Falta: Cálculo II").
   - **Cursadas:** o que já conta, agrupado como a matriz (obrigatórias por semestre, optativas, atividades com "40 h de 300 h"); a que conta por equivalência vem marcada. Termina em "Editar o que cursei".
   - Em todas as listas, o código da cadeira aparece discreto ao lado do nome.
5. **Ações:** "Editar o que cursei" (volta à etapa 2 preenchida, levando as opções do plano para elas voltarem junto) e "Salvar plano" (pede um nome, guarda no `localStorage`; vira "Salvo ✓" e aparece em Meus planos).

## 5. Meus planos (`/plans`) — fechada
Objetivo: voltar aos planos salvos. Fica toda no navegador (`localStorage`), sem login; a lista é desenhada pelo Alpine (o servidor entrega a página vazia).

1. **Trilha:** Início › Meus planos.
2. **Título e aviso:** "Ficam salvos só neste navegador" (para outro lugar, use o link: o plano inteiro está na URL).
3. **Lista** (mais recente primeiro), cada cartão com: nome dado pelo aluno e data; curso · instituição · campus · estrutura; resumo congelado no momento de salvar (percentual concluído, formatura prevista, trilha); ações **Abrir** (URL salva), **Duplicar**, **Renomear**, **Apagar** (confirmação na própria página, sem diálogo do navegador).
4. **Vazio:** "Você ainda não salvou nenhum plano" + "Encontrar meu curso" (inicial).
