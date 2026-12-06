# Coleta das estruturas curriculares de engenharia da UFC

Registro técnico da coleta feita em 2026-12-06 para ampliar o seed além de Engenharia de Computação 2024.1.
Os dados aqui **ainda não estão no seed** (`src/main/resources/seed/`): são o material de trabalho, com as
fontes, para a próxima etapa.

## Método

- **Só fontes públicas:** páginas das coordenações, PPCs e a lista pública de currículos do SIGAA. Nada com login.
- **Formato:** os CSVs já seguem o formato de listas do seed (desde `f4ca015`):
  - `components.csv`;
  - `prerequisites.csv` (`component_code;prerequisite_code`);
  - `equivalences.csv` (`component_code;alternative;code`);
  - `curricula.csv`, `curriculum-components.csv`, `courses.csv`.
- **Catálogo compartilhado:** uma cadeira que já existe no catálogo (por exemplo, `CB0704`) não se repete no `components.csv` do curso, mas aparece no `curriculum-components.csv` dele.
- **Documentos originais:** salvos em `sources/<curso>/`, com a URL de cada um no `SOURCES.md` do curso. Os dois maiores (o PPC de Telecom, com 12 MB, e o fluxograma em PNG) ficam só na cópia local (`.gitignore`).

## Resultado

| Curso | Currículo | Situação | Componentes | Totais |
|---|---|---|---|---|
| Engenharia de Computação | 2024.1 | já no seed | 115 | 2400 + 512 + 688 = 3600 h |
| [Engenharia Elétrica](engenharia-eletrica/SOURCES.md) | 2023.1 | **completa** | 94 (82 novos) | 2624 + 576 + 588 = 3788 h, fecha |
| [Engenharia de Telecomunicações](engenharia-de-telecomunicacoes/SOURCES.md) | 2024.1 | **parcial** | 45 de 86 com código | 2128 + 768 + 704 = 3600 h no PPC; nos CSVs faltam 736 h obrigatórias e 496 h de atividades |

- **Elétrica:** a coordenação publica o próprio "Relatório da Estrutura Curricular" do SIGAA em PDF (`ementas-2023.1.pdf`), com códigos, horas, pré-requisitos e equivalências.
- **Telecomunicações:** o PPC deixa em branco o código das 41 cadeiras criadas na reforma. Elas estão em `PENDING-uncoded-components.csv`, e os pré-requisitos delas, por nome, em `PENDING-prerequisites-by-name.csv`. Treze códigos de ciclo básico foram **inferidos** por nome e carga horária (lista no `SOURCES.md`).
- **Para completar Telecom:** abrir no navegador o relatório público do SIGAA 2024.1 (`si3.ufc.br/sigaa/public/curso/curriculo.jsf?lc=pt_BR&id=1994679` → "Relatório da Estrutura Curricular"). É a única fonte pública com esses códigos.

## Achados que afetam o modelo

1. **O pré-requisito depende do currículo, não só da cadeira.** Em Computação, `CB0707` exige `CB0705`; em Elétrica, exige `TL0018`. No modelo atual o pré-requisito fica em `CurricularComponent`, compartilhado por todos os cursos. Juntar os dois faria `CB0707` exigir os dois Cálculos em todo curso.
   - **Proposta:** o pré-requisito passa para `CurriculumComponent` (a cadeira dentro de uma matriz), como a natureza e o semestre, seguindo a regra "classificação que depende do contexto vira atributo da associação".
   - **Equivalência:** continua na cadeira; na UFC ela é da disciplina.
   - **Até decidir:** os pré-requisitos e equivalências que estes cursos dão a cadeiras que já estão no catálogo ficam em `*-existing-components.csv`.
2. **Pré-requisito com "OU" existe, mas é raro:** um caso em Telecom, Empreendedorismo e Startups Tecnológicas = `TI0129 E (TI0130 OU TI0121)`, e a cadeira ainda não tem código. O resto é lista, como o modelo espera.
3. **Co-requisitos** (cursar junto, como um laboratório com a teórica): 12 em Elétrica e 5 em Telecom. Estão fora do modelo e listados nos `SOURCES.md`.
4. **Mesmo nome, códigos diferentes:**
   - Cálculo I/II são `TL0017/TL0018` em Elétrica e `CB0704/CB0705` em Computação;
   - Álgebra Linear é `CB0702` em Elétrica e Telecom, mas `CB0706` no catálogo (que tem `CB0702` como equivalente);
   - Inteligência Computacional Aplicada é `TI0125` em Telecom e `TI0175` em Computação.

   São cadeiras diferentes no catálogo, e as equivalências ligam umas às outras.
5. **Ordem da mesclagem:** `CB0702`, `CB0682` e `CB0708` são usadas pelos dois cursos novos, mas estão só no `components.csv` de Elétrica, então ela entra junto com Telecom ou antes.

## Próximos passos

- Decidir o achado 1 (pré-requisito por matriz).
- Completar Telecom pelo SIGAA, ou trocá-la por outra engenharia cuja coordenação publique o relatório em PDF, como Elétrica.
- Levar os cursos para o seed e ampliar o teste do seed para conferir os totais de cada curso.
