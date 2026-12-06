# Engenharia Elétrica (UFC Fortaleza): fontes

**Currículo:** 2023.1 (SIGAA: "Estrutura Curricular 2023.1, Criado em 2023"; é a mais recente de 9 listadas). Matriz: ENGENHARIA ELÉTRICA - FORTALEZA - Presencial - MT - BACHARELADO.

## Arquivos salvos (em ../sources/engenharia-eletrica/)
| Arquivo | URL | Uso |
|---|---|---|
| ementas-2023.1.pdf | https://ccee.ufc.br/wp-content/uploads/2025/05/ementas-2023.1-pagina1-2.pdf | **Fonte principal.** Apesar do nome, é o "Relatório da Estrutura Curricular" do SIGAA para o 2023.1, exportado em PDF e publicado pela coordenação: totais, todos os componentes, CH detalhada, pré-requisitos, equivalências e co-requisitos. O texto foi extraído com PyMuPDF, lendo as colunas pela posição x. |
| estrutura-curricular-e-ementas-ccee.ufc.br.html | https://ccee.ufc.br/pt/estrutura-curricular-e-ementas-2/ | Página-índice da coordenação |
| plano-de-ensino-2023-1-formularios-ccee.ufc.br.html | https://ccee.ufc.br/pt/estrutura-curricular-e-ementas-2/plano-de-ensino-2023-1/1706-2/formularios/ | Página que linka o PDF acima |
| sigaa-public-curriculos-engenharia-eletrica.html | https://si3.ufc.br/sigaa/public/curso/curriculo.jsf?lc=pt_BR&id=657475 | Lista pública de currículos (confirma que o 2023.1 é o mais recente) |

**Precisa de navegador:** o "Relatório da Estrutura Curricular" no próprio SIGAA (link JSF/postback na página acima) não foi aberto. O PDF da coordenação traz o mesmo relatório.

## Totais (publicados no relatório)
- Total mínimo: 3788 h. Optativas mínimas: 576 h (no máximo 192 h de optativas livres). Por período letivo: mínimo 192 h, médio 336 h, máximo 480 h. Prazo: 10 a 15 semestres.
- O SIGAA publica "Carga Horária Obrigatória 2832h", "Extensão 380h" e "Atividade Acadêmica Específica 588h". Os 2832 h não contam a extensão: 2624 h de disciplinas obrigatórias + 588 h de atividades = 3212 h = 2832 + 380. Os 380 h de extensão são os 300 h do EXT0026 mais 80 h de extensão embutidas em disciplinas obrigatórias (TH0237, TH0242, TH0244, TH0248, TH0259, TH0288).
- No curricula.csv: mandatory_hours=2624 (disciplinas), elective_min_hours=576, activity_hours=588 (TH0186 estágio 160 + TH0278 TCC 64 + ELE0001 complementares 64 + EXT0026 extensão 300). 2624 + 576 + 588 = 3788: **fecha**.

## Observações
- Não há termo para o 9º semestre (CH 0 no relatório). As optativas aparecem no relatório sob "10º Semestre", mas foram gravadas sem semestre sugerido.
- **Co-requisitos (fora do modelo, não entram no prerequisites.csv):** TH0243→TH0242, TH0245→TH0244, TH0247→TH0246, TH0249→TH0248, TH0251→TH0250, TH0254→TH0252, TH0256→TH0255, TH0258→TH0257, TH0260→TH0259, TH0262→TH0261, TH0266→TH0265, TH0270→TH0288.
- Nenhum pré-requisito tem "OU". Todos os códigos de pré-requisito estão neste currículo ou no catálogo.
- Equivalências: "( A OU B )" vira alternativas separadas; "( A ) E ( B )" vira uma alternativa só, com os dois códigos.
- Nomes: o SIGAA publica em MAIÚSCULAS; converti para caixa de título. Acentos corrigidos onde o SIGAA não os tem: VARIAVEL→Variável (CB0682), FENOMENOS→Fenômenos (TF0312), GERACAO/TRANSMISSAO→Geração/Transmissão (TH0181, mantido "Dist."), POTENCIA→Potência (TH0193), TRANSMISSAO→Transmissão (TH0192), IDENTIFICACAO→Identificação (TH0203).
- Cálculo I/II deste curso são TL0017/TL0018, não CB0704/CB0705.
- Arquivos extras, porque os componentes do catálogo são compartilhados entre cursos:
  - `prerequisites-existing-components.csv`: pré-requisitos que este currículo dá a componentes que **já estão no catálogo**. Ficaram fora do prerequisites.csv principal porque o pré-requisito vale para o componente em qualquer curso (lista "todos obrigatórios"). Exemplo: aqui CB0707 exige TL0018, mas no catálogo exige CB0705; juntar os dois deixaria CB0707 exigindo os dois Cálculos II.
  - `equivalences-existing-components.csv`: equivalências novas para componentes que já estão no catálogo, com a numeração de alternativa continuando depois da maior que já existe no repositório.
- Cabeçalho do equivalences.csv: `component_code;alternative;code`. É o nome de coluna que o CurriculumSeeder lê (`row.get("alternative")`), em vez do `option` do pedido.
- Os componentes CB0702, CB0682 e CB0708 também são usados por Telecom. Eles estão **só aqui** (o components.csv de Telecom os omite), então este arquivo precisa ser mesclado junto ou antes.
