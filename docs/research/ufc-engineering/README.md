# Coleta das estruturas curriculares de engenharia da UFC

Registro técnico da coleta feita em 2026-12-06 para ampliar o seed além de Engenharia de Computação 2024.1.
**Os três cursos estão no seed** (`src/main/resources/seed/`). Esta pasta guarda as fontes e o material de
trabalho de onde eles saíram.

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
| [Engenharia de Computação](engenharia-de-computacao/SOURCES.md) | 2024.1 | **completa** (conferida no SIGAA) | 115 | 2400 + 512 + 688 = 3600 h, fecha |
| [Engenharia Elétrica](engenharia-eletrica/SOURCES.md) | 2023.1 | **completa** | 94 (82 novos) | 2624 + 576 + 588 = 3788 h, fecha |
| [Engenharia de Telecomunicações](engenharia-de-telecomunicacoes/SOURCES.md) | 2024.1 | **completa** | 86 | 2128 + 768 + 704 = 3600 h, fecha |

- **Elétrica:** a coordenação publica o próprio "Relatório da Estrutura Curricular" do SIGAA em PDF (`ementas-2023.1.pdf`), com códigos, horas, pré-requisitos e equivalências.
- **Telecomunicações:** os códigos, nomes, horas, natureza e semestre vêm do **relatório público do SIGAA 2024.1**, aberto pelo navegador e salvo em [`sources/.../sigaa-relatorio-estrutura-curricular-2024.1.md`](sources/engenharia-de-telecomunicacoes/sigaa-relatorio-estrutura-curricular-2024.1.md). Esse relatório não traz pré-requisitos: os 90 pré-requisitos vêm do PPC (lidos por nome) e foram traduzidos para os códigos do relatório. Todos apontam para cadeiras da própria matriz.
  - **O relatório corrigiu o que tinha sido deduzido:** POO é `TI0196` (não `TI0142`); Atividades Complementares é `ECT0003` (não `ECT0001`); a extensão é `EXT0043`; Projeto de Final de Curso I e II são `TI0211` e `TI0212`; `TI0060` (Materiais Eletrônicos) é obrigatória. Os 13 códigos de ciclo básico deduzidos antes (`CB0704`, `CB0705`…) foram confirmados.
  - Os CSVs desta pasta (`engenharia-de-telecomunicacoes/*.csv` e `PENDING-*`) são o material **anterior** ao relatório, guardado como registro. O seed foi gerado a partir do relatório.
  - Ficou de fora só o pré-requisito com "OU" de `TI0230` (Empreendedorismo e Startups Tecnológicas); a cadeira entra sem pré-requisito.

## Processo automatizado (`sigaa.py`)

Para conferir um curso que já está no seed, ou começar um novo, sem navegador e sem login:

```bash
cd docs/research/ufc-engineering
python3 sigaa.py courses engenharia                       # cursos da UFC e o id de cada um no SIGAA
python3 sigaa.py report 2103424 2024.1 sources/engenharia-de-computacao/sigaa-relatorio-estrutura-curricular-2024.1.md
python3 sigaa.py check engenharia-de-computacao 2024.1 sources/engenharia-de-computacao/sigaa-relatorio-estrutura-curricular-2024.1.md
```

- **O que o `report` faz:** baixa o "Relatório da Estrutura Curricular" público, que traz código, nome, horas, natureza e semestre.
- **O que o `check` faz:** compara o seed com o relatório (cadeiras que faltam ou sobram, horas, natureza, semestre e nome). Ele sai com erro se houver divergência.
- **Conferência de 2026-12-06:** os três cursos do seed conferem.
- **Limite:** o relatório público **não traz pré-requisitos**. Para um curso novo, eles vêm do PPC ou do PDF da coordenação, como foi feito com Elétrica e Telecom.

## Achados que afetam o modelo

1. **O pré-requisito depende do currículo, não só da cadeira.** ✅ Resolvido na V5: o pré-requisito agora é do item da matriz (`CurriculumComponent`) e o `prerequisites.csv` diz de qual estrutura é cada linha. Em Computação, `CB0707` exige `CB0705`; em Elétrica, exige `TL0018`. No modelo atual o pré-requisito fica em `CurricularComponent`, compartilhado por todos os cursos. Juntar os dois faria `CB0707` exigir os dois Cálculos em todo curso.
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

- Ampliar para as demais engenharias da UFC com o mesmo processo: o relatório público do SIGAA (códigos) mais o PPC ou o PDF da coordenação (pré-requisitos).
