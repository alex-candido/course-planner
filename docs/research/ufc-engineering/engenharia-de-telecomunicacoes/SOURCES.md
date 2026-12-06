# Engenharia de Telecomunicações (UFC Fortaleza): fontes

**Currículo:** 2024.1. O código vem da lista pública de currículos do SIGAA ("Detalhes da Estrutura Curricular 2024.1, Criado em 2024"; o anterior é o 2015.1). O conteúdo vem do PPC de out/2023 (cabeçalho "Projeto Pedagógico ... 2022"), que define essa matriz.

## Arquivos salvos (em ../sources/engenharia-de-telecomunicacoes/)
| Arquivo | URL | Uso |
|---|---|---|
| ppc-engtelecom-out2023-final.pdf | https://telecom.ufc.br/wp-content/uploads/2025/04/ppc-engtelecom-out2023-final.pdf | **Fonte principal.** Quadro III (totais, p.28), Quadro X (integralização: semestre, código, CH, pré-requisitos, p.44-50), Quadro XII (limites de CH por semestre, p.50), Quadro XV (equivalências do currículo antigo para o novo, p.80-82). O texto do PDF tem fontes codificadas (não é extraível), então as tabelas foram lidas visualmente a partir de páginas renderizadas. |
| matriz-curricular-2024.png | https://telecom.ufc.br/wp-content/uploads/2025/04/matriz-2.png | Fluxograma 2024 (sem códigos), usado para conferir |
| estrutura-curricular-telecom.ufc.br.html | https://telecom.ufc.br/pt/estrutura/ | Tabela de totais (133 cr/2128 h obrigatórias; 768 h optativas; 368 h extensão; 336 h estágio+AC+PFC; total 3600 h) |
| documentos-telecom.ufc.br.html | https://telecom.ufc.br/pt/documentos/ | Página que linka o PPC |
| ementas-telecom.ufc.br.html | https://telecom.ufc.br/pt/ementas/ | Ementas do currículo **2015** (só confirma códigos antigos, como TI0125) |
| sigaa-public-curriculos-engenharia-de-telecomunicacoes.html | https://si3.ufc.br/sigaa/public/curso/curriculo.jsf?lc=pt_BR&id=1994679 | Lista pública de currículos (código 2024.1) |

**Precisa de navegador:** o "Relatório da Estrutura Curricular" 2024.1 no SIGAA (link JSF/postback na página acima, id 755905820). Não foi aberto, como pedido. **É a única fonte pública que traria os códigos que faltam.**

## Lacuna principal: componentes sem código
O PPC deixa a coluna "Código" vazia para todo componente novo, cujo código foi criado depois pela PROGRAD. São 41 dos 86 componentes (lista em `PENDING-uncoded-components.csv`):
- 15 obrigatórias (736 h), entre elas Introdução à Engenharia e Metodologia Científica, Circuitos Digitais e o Lab., Circuitos Elétricos e o Lab., Processos Estocásticos I, Circuitos Eletrônicos e o Lab., Computação Numérica, Materiais Eletrônicos e Optoeletrônicos, Guias e Ondas, Princípios e Sistemas de Comunicações e o Lab., Antenas, e Ética e Legislação;
- 3 atividades (496 h): PFC I, PFC II e Atividades de Extensão (368 h). A extensão não tem linha própria no Quadro X, só no Quadro III e no fluxograma;
- 23 optativas.
Esses componentes **não** estão em components.csv nem em curriculum-components.csv. Os pré-requisitos que envolvem algum deles estão, por nome, em `PENDING-prerequisites-by-name.csv` (63 linhas).

## Totais
- Publicados (Quadro III e site): total 3600; obrigatórias 2128 (disciplinas); optativas 768 (até 128 de optativas livres); atividades 704 = 336 (estágio 160 + AC 48 + PFC I 64 + PFC II 64) + 368 de extensão. Mínimo por semestre 224, máximo 640 (Quadro XII). 2128 + 768 + 704 = 3600: **fecha no PPC** (as minhas somas do Quadro X batem: 2128 h de disciplinas obrigatórias, 336 h de atividades).
- **Nos CSVs** (curricula.csv traz os totais publicados): as obrigatórias com código somam só 1392 h de 2128 (faltam 736) e as atividades com código só 208 h de 704 (TI0134 160 + ECT0001 48; faltam 496). Optativas com código: 17, que somam 1104 h e cobrem o mínimo de 768.

## Códigos inferidos (NÃO publicados no PPC para Telecom)
Atribuí os códigos abaixo por nome e CH idênticos aos de componentes de ciclo básico, de outros departamentos, que já estão no catálogo (Eng. Comp. 2024.1) ou no SIGAA de Elétrica 2023.1. Todos batem também com o Quadro XV (ex.: CB0664→Cálculo Fundamental I, como no catálogo):
CB0704 Cálculo Fundamental I, CB0705 Cálculo Fundamental II, CB0707 Cálculo Fundamental III, CD0381/CD0382 Fundamentos de Física I/II, CD0384 Experimentos de Física, CE0900 Fundamentos de Química Aplicada à Engenharia, TL0015 FEGP, CB0708 Equações Diferenciais, TK0294 Fundamentos de Administração e Economia, TH0235/TH0236 Eletrotécnica Residencial e o Lab., TD0982 Segurança e Saúde Ocupacional.
Atenção: em Elétrica, Cálculo I/II são TL0017/TL0018. A inferência para Telecom (CB0704/CB0705) se apoia só no Quadro XV e no catálogo de Eng. Comp. Confirme no SIGAA.
TI0142 (Programação Orientada a Objetos) e ECT0001 (Atividades Complementares) vêm do Quadro XV, onde aparecem na coluna do currículo novo.

## Inconsistências na fonte
- Inteligência Computacional Aplicada: TI0125 no Quadro X, TI0077 no Quadro XV. Usei TI0125, que também existe na lista de ementas de 2015. Repare que o catálogo de Eng. Comp. tem outro código com o mesmo nome (TI0175).
- O Quadro XV põe TI0136 ao lado de "Ações Integradas de C&T III". Parece erro de digitação; não usei.
- Os pré-requisitos do fluxograma (PNG) às vezes diferem do Quadro X, por exemplo em AICT I e Antenas. Segui o Quadro X do PPC.
- Álgebra Linear: o PPC de Telecom e o SIGAA de Elétrica usam CB0702 como código atual, mas o catálogo de Eng. Comp. usa CB0706, que tem CB0702 como equivalente.
- Prováveis códigos que já existem, para componentes sem código (não usados, só candidatos): Computação Quântica I ↔ TI0187 (catálogo, 64 h); Circuitos Elétricos ↔ TI0168 (catálogo, 64 h); Materiais Eletrônicos e Optoeletrônicos ↔ TI0060 (optativa em Elétrica 2023.1).

## Pré-requisitos com "OU" (fora do prerequisites.csv)
- Empreendedorismo e Startups Tecnológicas: (Gestão de Projetos E Gestão de Serviços) OU (Gestão de Projetos E Gestão da Inovação Tecnológica). Ou seja, TI0129 E (TI0130 OU TI0121).

## Co-requisitos (fora do modelo)
Lab. de Circuitos Digitais → Circuitos Digitais; Lab. de Circuitos Elétricos → Circuitos Elétricos; Lab. de Circuitos Eletrônicos → Circuitos Eletrônicos; Lab. de PSC → PSC; TH0236 → TH0235.

## Equivalências
Vêm do Quadro XV (do currículo 2015.1 para o novo); só gravei as que têm código antigo diferente do novo. Para componentes novos: CB0708 ← CB0801, gravada como alternativa 2 porque o Elétrica já usa a 1 (CB0681). As que se aplicam a componentes do catálogo estão em `equivalences-existing-components.csv` (só CB0707 ← CB0536; as outras já existem no repositório). Exceção: o Quadro XV dá TK0294 ← TK0143 sozinho, e o repositório exige TK0134 + TK0143 juntos. As equivalências antigas dos componentes sem código estão na última coluna do PENDING-uncoded-components.csv. Detalhe: PFC I ← TI0137 + TI0138 juntos; TI0133 (TCC 160 h) cobre AICT III + PFC I + PFC II juntos.

## Outros
- Pré-Engenharia I/II e Orientação Acadêmica e Profissional I/II são optativas com semestre sugerido no Quadro X (1, 2, 2, 3). Nas demais optativas o quadro diz "06–10", então ficaram sem semestre.
- `prerequisites-existing-components.csv`: pré-requisitos deste PPC para componentes que já estão no catálogo, com uma coluna dizendo se a linha já existe no repositório. Divergências: TI0111 exige CB0705 aqui, CB0707 no repositório; TI0116 exige CB0707 aqui, CB0705 + CB0706 no repositório.
- CB0702, CB0682 e CB0708 ficam só no components.csv do Elétrica.
- Cabeçalho do equivalences.csv: `component_code;alternative;code`, o que o CurriculumSeeder lê.
