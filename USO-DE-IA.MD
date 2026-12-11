# Uso de Inteligência Artificial

Este documento registra quais ferramentas e agentes de IA o grupo usou no
projeto e de que forma foram usados.

## Ferramentas utilizadas

| Ferramenta | Tipo | Modelo |
| --- | --- | --- |
| [Claude Code](https://claude.com/claude-code) (app desktop) | Agente de programação | Claude Opus 5.5 (Anthropic) |

## Como a IA foi utilizada

### Entrega preliminar

O Claude Code foi usado como agente, com acesso ao repositório clonado e à
conta do GitHub de um integrante, para apoiar as tarefas da lista de issues:

| Issue | Uso da IA |
| --- | --- |
| #A / Fork | Nenhum. O fork foi criado manualmente pelo grupo. |
| #B | Redigiu o texto das issues A–G e as criou no repositório pela API do GitHub. |
| #C | Gerou o `ES2-README.MD` com um breve resumo do projeto, a partir de informações prévias fornecidas pelo grupo (nomes, perfis do GitHub e documentos existentes no repositório). |
| #D | Nenhum. Os colaboradores foram adicionados manualmente pelo dono do repositório. |
| #E | Gerou a primeira versão deste arquivo, que passou por alterações em versões subsequentes. |
| #F | Executou o build (backend e front-end) para conferir os passos e escreveu o roteiro do vídeo. A gravação foi feita pelo grupo. |
| #G | Subiu o sistema, navegou pelas telas e escreveu o roteiro da demo. A gravação foi feita pelo grupo. |

### Entrega final

Cada integrante descreve abaixo como usou ferramentas de IA nas suas tarefas
(bullets H a Q).

#### Anderson Soares

Utilizei ferramentas de IA como apoio ao desenvolvimento do projeto, distribuindo as atividades entre o **ChatGPT** e o **GitHub Copilot**.

- **Entendimento do projeto:** Utilizei o GitHub Copilot para explorar o repositório, compreender a arquitetura, identificar o funcionamento dos módulos e entender as regras de negócio implementadas.

- **Geração de testes:** Utilizei o ChatGPT para analisar o código existente e gerar testes de unidade a partir das implementações. Os testes gerados foram revisados, ajustados e executados para verificar seu comportamento e garantir que correspondessem aos requisitos do projeto.

- **Desenvolvimento e correção de código:** O GitHub Copilot foi utilizado como principal ferramenta de apoio à implementação das tarefas, identificação de problemas, sugestões de melhorias e correções no código.

- **Documentação e organização:** Utilizei o ChatGPT para auxiliar na elaboração da documentação, redação de descrições de issues e pull requests e correção de mensagens de commits e nomes de branches, buscando manter a padronização e a clareza do repositório.

Em todas as atividades, as sugestões geradas pelas ferramentas foram acompanhadas e revisadas, cabendo a mim validar as alterações, executar os testes e decidir quais sugestões seriam incorporadas ao projeto.

#### Caio Miyaji

Usei o Claude Code (Claude Opus 5.5) como agente, com acesso ao repositório
clonado, à minha conta do GitHub e a um navegador, nas seguintes frentes:

- **Execução das tarefas a partir do plano do grupo.** Passei para a LLM o
  plano com a divisão dos bullets H a Q: testes de unidade do secretário (H),
  E2E de V.01 e S.01 a S.04 (I), testes manuais de S.* (J), SonarCloud (M),
  Mud4 (N-4) e O-2, P-2 e Q-2.
- **Código feito em conjunto.** A LLM escreveu o código e os testes, e eu
  acompanhei cada passo, revisei os diffs e pedi ajustes. Depois de uma revisão
  completa, por exemplo, os testes com `@EnumSource` de um caso só viraram
  `@Test` comuns. Todos os testes foram rodados localmente e no CI antes de
  cada PR.
- **Encontrar bugs e sugerir mudanças.** A LLM comparou o código com as regras
  do `REQUISITOS.md` e achou o bug da importação de CSV que matriculava quem
  não é aluno (S.02), que virou o Q-2, e sugeriu a extração da leitura do CSV
  para uma classe própria (P-2). O bug do encerramento da oferta pelo
  secretário (S.04) apareceu quando ela escreveu o teste E2E: o teste falhou
  antes da correção, e só depois a tela foi corrigida.
- **Medição da cobertura.** Usei o JaCoCo configurado pelo Lucas
  (`./mvnw verify`, relatório em `target/site/jacoco/`). As cinco classes do
  meu H (`SecretaryOfferService`, `OfferService` e os três controllers)
  ficaram com 100% de linhas e de desvios.
- **Configuração do ambiente e do SonarCloud.** Criou a organização e o
  projeto no SonarCloud e trocou o perfil de regras de Java para o "Sonar way
  comprehensive". O token não passou pela LLM: eu o gero e mando só ao
  Gustavo, que cadastra o secret no repositório.
- **Evidências e documentação.** Os testes manuais de S.*
  (`docs/testes-manuais/s.md`) foram executados com o agente operando o
  navegador, a partir dos casos definidos, e tirando os prints. Ela também
  ajudou a redigir as descrições das issues e dos PRs, as issues de bug e os
  relatórios de estudo que usei para me preparar para a apresentação (estes
  fora do repositório).

#### Gustavo Bragaia

_A preencher pelo integrante._

#### Lucas Martinez Domingues

Usei o Claude Code (Claude Opus 5.5) como agente, com acesso ao repositório
clonado, à minha conta do GitHub e a um navegador, nas seguintes frentes:

- **Planejamento das tarefas do grupo.** Usei a LLM para dividir os bullets
  H a Q entre os quatro integrantes de forma estratégica, equilibrando a carga
  para que ninguém ficasse sobrecarregado. Como eu apresento antes do grupo,
  fiquei com os "fundamentos" de que os outros dependem: JaCoCo (K), estrutura
  dos testes E2E (I), status novos usados pelas mudanças e a pipeline de CI (L).
- **Encontrar vulnerabilidades e bugs e sugerir mudanças.** A LLM interpretou
  a análise do SonarCloud (vulnerabilidade `java:S4502`, CSRF desligado na API),
  comparou o código com as regras do `REQUISITOS.md` para encontrar o bug do
  reencerramento de oferta (RNG-4) e sugeriu as alterações da Mud1, do O, do P
  e do Q.
- **Código feito em conjunto.** As alterações foram desenvolvidas em conjunto:
  a LLM propunha o código e os testes, e eu revisava cada diff, pedia ajustes e
  só então aprovava o commit. Todos os testes foram rodados localmente e no CI
  antes de cada PR.
- **Medição da cobertura.** A cobertura foi medida com o JaCoCo 0.8.16, que
  configurei no `pom.xml` (K): ele instrumenta o código enquanto os testes
  rodam e, na fase `verify` (`./mvnw verify`), gera o relatório em
  `target/site/jacoco/`. O CI publica o mesmo relatório como artefato
  (`cobertura-jacoco`).
- **Evidências e documentação.** Me apoiei na LLM para gerar as evidências:
  os testes manuais de PS.* (`docs/testes-manuais/ps.md`) foram executados com
  o agente operando o navegador, a partir dos casos definidos, e tirando os
  prints; os prints da análise do SonarCloud (`docs/sonar/`) também foram
  tirados pelo agente. Ela também ajudou a redigir a documentação: as seções do
  `README.md`, as descrições das issues e dos PRs, as issues de bug e os
  relatórios de estudo que usei para me preparar para a apresentação (estes
  fora do repositório).
