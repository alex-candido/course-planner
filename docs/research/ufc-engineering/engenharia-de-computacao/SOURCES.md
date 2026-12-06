# Engenharia de Computação (UFC Fortaleza): fontes

**Currículo:** 2024.1 (SIGAA, curso id 2103424; o anterior é o 2015.1).

| Arquivo | URL | Uso |
|---|---|---|
| [sigaa-relatorio-estrutura-curricular-2024.1.md](../sources/engenharia-de-computacao/sigaa-relatorio-estrutura-curricular-2024.1.md) | https://si3.ufc.br/sigaa/public/curso/curriculo.jsf?lc=pt_BR&id=2103424 → "Relatório da Estrutura Curricular" | Código, nome, horas, natureza e semestre das 115 cadeiras (gerado por `sigaa.py report`) |

- **Conferência (2026-12-06):** `python3 sigaa.py check engenharia-de-computacao 2024.1 ...` dá "seed confere com o SIGAA". Os códigos, horas, naturezas, semestres e nomes das 115 cadeiras do seed batem com o relatório oficial.
- **Totais:** 3600 h no total, 512 h de optativas no mínimo (iguais ao `curricula.csv`).
- **Pré-requisitos e equivalências:** o relatório público não traz. Os do seed vieram da sessão que montou o seed (commit `b15485f`), cuja fonte não foi registrada. Para reconferi-los, use o PPC do curso ou a página "Visualizar detalhes do componente" de cada cadeira no SIGAA.
