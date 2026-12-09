# Plano da entrega final — PESCD (Engenharia de Software 2)

Este arquivo descreve o que cada integrante deve fazer nos bullets **H a Q** da especificação do projeto prático. Ele foi escrito para ser entregue a um assistente de código junto com o pedido do integrante, por exemplo:

> "Eu sou o **Caio**. Leia este arquivo e execute as minhas tarefas da fase atual, seguindo todas as regras da seção 1."

O assistente deve ler o arquivo inteiro, mas executar **apenas** as tarefas da seção do integrante que fez o pedido, e respeitar as dependências da seção 4.

---

## 0. Estado atual (atualizado em 26/11/2026) — leia antes de começar

O **Lucas** apresenta antes do grupo e já concluiu a parte dele (detalhes na seção 7.4). O que muda para os outros:

### 0.1 PRs abertos do Lucas e a ordem de merge

Os PRs da pipeline, da Mud1, do O, do P e do Q estão **empilhados**: cada um sai da branch do anterior e aponta para ela, e não para a `main`. Por isso, **revisar e mergear nesta ordem**:

```
#15 (K, JaCoCo)            → main
#21 (L, CI)                → base K-lucas-jacoco
#23 (N-1, Mud1)            → base L-lucas-ci
#24 (O-4, CSRF)            → base N-1-lucas-bloquear-usuarios
#25 (P-4, refatoração)     → base O-4-lucas-csrf-api   (traz também o commit do #18)
#27 (Q-4, bug)             → base P-4-lucas-refatora-status
```

Ao mergear um PR, **apague a branch dele**: o GitHub muda sozinho a base do PR seguinte para a `main`. Os PRs #16 (status novos), #17 (`/e2e`), #18 (testes do supervisor) e #31 (testes manuais de PS) saem direto da `main` e podem entrar em qualquer ordem. O #16 deve entrar antes das Mud2, Mud3 e Mud4.

### 0.2 Mudanças que afetam todo mundo

- **Mud1 → Lucas, Mud2 → Anderson.** O Lucas fez a Mud1 (a mais simples). O Anderson fica com a **Mud2** (issue #11, seção 7.1). Mud3 (Gustavo) e Mud4 (Caio) não mudam.
- **CSRF ligado na API (PR #24).** Depois do merge, **todo POST, PUT e DELETE em `/api/**` exige o cabeçalho `X-XSRF-TOKEN`** com o valor do cookie `XSRF-TOKEN`.
  - O front React já faz isso sozinho (`frontend/src/api/client.js`).
  - Os testes E2E pela tela funcionam normalmente.
  - Chamadas por `curl`, Postman ou Swagger precisam mandar o cabeçalho, senão são recusadas.
  - Testes `@WebMvcTest` de endpoints que alteram dados: faça um GET antes para pegar o cookie e mande-o no POST com o cabeçalho (exemplo em `src/test/java/br/ufscar/pescd/config/CsrfApiTest.java`). **Não use** o `.with(csrf())` do spring-security-test: ele troca o repositório de tokens do filtro e quebra outros testes do mesmo contexto.
- **CI (PR #21).** Roda em todo PR, sobe o PostgreSQL e o SeaweedFS e executa `./mvnw -B verify`. Um PR só deve ser mergeado com o CI verde.
- **Banco local e status novos (PR #16).** O Hibernate cria restrições `CHECK` com os valores do enum, e o `ddl-auto: update` não as atualiza. Depois do merge do #16, rode o SQL da nota no `README.md` (ou `docker compose down -v`), senão salvar os status novos dá erro.
- **`docs/` no Git (PR #31).** O `.gitignore` ignorava a pasta `/docs/` inteira. Agora ignora `/docs/*`, com exceções para `docs/testes-manuais/` e `docs/sonar/`.
- **Nomes de classes de teste.** O Lucas usou sufixos para não colidir com os testes do H de vocês: `UserServiceBloqueioTest`, `CustomUserDetailsServiceBloqueioTest`, `AdminUserBloqueioApiTest` e `ProfessorResponsavelServiceEncerramentoTest`. Os nomes `UserServiceTest`, `CustomUserDetailsServiceTest` e `ProfessorResponsavelServiceTest` continuam livres.
- **Sonar.** O perfil padrão que o Lucas usou (*Sonar way core*) só achou 1 problema, já corrigido. Para os O dos outros, o projeto do grupo deve usar o perfil **Sonar way** completo (seção 7.2).
- **Bugs livres para o Q:** #28, #29 e #30, encontrados nos testes manuais de PS. Também há as sugestões da seção 8.

---


## 1. Regras obrigatórias (valem para tudo)

### 1.1 Nenhum vestígio de IA no repositório

O repositório é público e os logs do GitHub são usados para avaliar a participação de cada estudante. Por isso:

- **Commits:** nunca adicionar `Co-Authored-By` de assistente, "Generated with ...", links de ferramentas de IA, emojis de robô ou qualquer menção a IA. A linha `Co-authored-by` só pode citar **integrantes do grupo** que ajudaram de verdade.
- **Mensagens de commit:** em português, no imperativo, curtas e no estilo das que já existem no repositório (ex.: `Adiciona testes do UserService`, `Corrige validação da data de fim da oferta`). Sem listas longas, sem texto explicativo excessivo.
- **Comentários no código:** só onde o código ao redor já costuma ter comentários, no mesmo idioma e estilo. Nunca escrever comentários que narram o que foi feito (`// Adicionado para...`, `// Agora vamos...`, `// Correção: ...`), nem que mencionem IA, assistente ou prompt. Teste bem nomeado dispensa comentário, exceto o caminho do GFC quando o professor pedir.
- **Issues, PRs e revisões:** escritos em primeira pessoa, como o próprio estudante escreveria, de forma objetiva. Sem títulos ou seções com cara de relatório gerado.
- **Arquivos:** não criar arquivos de notas, resumos, planos ou rascunhos no repositório. **Este arquivo (`PLANO-ENTREGA-FINAL.md`) nunca deve ser commitado.**
- **`USO-DE-IA.MD`:** é exigido pela especificação (bullet E) e é o **único** lugar do repositório em que o uso de ferramentas de IA aparece. Cada integrante atualiza a sua parte desse arquivo na fase 3, descrevendo com honestidade quais ferramentas usou e para quê.

### 1.2 Conta e identidade

- Cada integrante trabalha **com a própria conta** do GitHub e a própria identidade do git. Antes do primeiro commit, confira:
  ```bash
  git config user.name
  git config user.email
  ```
  Os valores devem ser os da conta do integrante. Nunca commitar ou abrir PR em nome de outra pessoa.

### 1.3 Fluxo de trabalho

- **Nunca** commitar direto na `main`. Uma branch por issue, a partir da `main` atualizada:
  ```bash
  git switch main && git pull
  git switch -c <bullet>-<nome>-<assunto>     # ex.: H-caio-secretary-service, N-2-reprovar-plano
  ```
- Abrir PR para a `main` com:
  - título curto no padrão `(#H) Testes do SecretaryOfferService`;
  - descrição breve do que foi feito e, se alguém ajudou, o crédito a essa pessoa;
  - `Closes #<número>` para issues que o PR conclui, ou `Refs #<número>` para as issues compartilhadas (H e I).
- **O revisor** (tabela da seção 3) revisa e aprova o PR. **Ninguém faz merge do próprio PR sem aprovação.** Depois do merge, o revisor fecha a issue.
- A partir do momento em que a pipeline existir (bullet L), **todo PR precisa estar com o CI verde** antes do merge.
- Nenhum PR pode **reduzir a cobertura** de testes nem **quebrar a pipeline** (exigência dos bullets N, O, P e Q).
- Bug encontrado vira issue com label `bug`, contendo: passos para reproduzir, resultado esperado (citando a regra do `REQUISITOS.md`), resultado obtido e evidência (print ou teste que falha).

---

## 2. Contexto do projeto

- **Repositório do grupo:** https://github.com/gustavobragaia/pescd-system (fork de `andreendo/pescd-system`)
- **Requisitos:** `REQUISITOS.md` (user stories V.01, U.01, AD.01, S.01–S.04, AL.01–AL.04, PS.01–PS.03, PR.01–PR.04)
- **Backend:** Java 17, Spring Boot 4.0.6, Spring Security com sessão HTTP, JPA/PostgreSQL, arquivos PDF no SeaweedFS. Código em `src/main/java/br/ufscar/pescd/` (`controller`, `service`, `repository`, `entity`, `dto`, `security`, `storage`, `config`).
- **Frontend:** React 18 + Vite 5 em `frontend/`. O Vite faz proxy de `/api` para o backend.

### 2.1 Como rodar localmente

```bash
docker compose up -d              # PostgreSQL (5432) e SeaweedFS (9333, 8081, 8888)
./mvnw spring-boot:run            # API em http://localhost:8082 (Swagger em /swagger-ui.html)
cd frontend && npm install && npm run dev   # interface em http://localhost:5173
```

### 2.2 Dados de exemplo (criados pelo `DataInitializer` a cada inicialização)

| Perfil | Usuário | Senha |
|---|---|---|
| Administrador | `admin` | `admin123` |
| Secretário | `secretario` | `123456` |
| Professores | `alevada`, `mnaldi`, `ccomin`, `aendo` | `123456` |
| Alunos | `lferreira`, `msouza`, `jlima`, `bcosta` | `123456` |

Situações já semeadas (úteis para os testes E2E):

- `jlima` em "Algoritmo e Estrutura de Dados I" com status **plano enviado**, supervisor `alevada` (PS.01, PS.02).
- `bcosta` em "Desenvolvimento Web I" com **relatório enviado**, supervisor `aendo` (PS.03).
- `lferreira` em "Desenvolvimento Web I" com **relatório aprovado pelo supervisor**, responsável `aendo` (PR.01).
- `jlima` em "Aprendizado de Máquina I" com **documentação enviada**, responsável `mnaldi` (PR.02).

Dois comportamentos importantes:

1. O `DataInitializer` faz *upsert*: **reiniciar o backend devolve esses registros ao status inicial**. Os testes E2E que mudam o estado (aprovar plano, aprovar relatório etc.) dependem de um backend recém-iniciado, ou devem criar os próprios dados.
2. As ofertas semeadas têm datas de 2024 a 2026/1, e todas já terminaram. Antes de escrever os testes das stories que exigem oferta "em andamento" (AL.02, AL.03, AL.04), verifique como o status da oferta é calculado. Se ele depender das datas, o teste deve criar uma oferta nova (logado como `secretario`) com datas que incluam o dia de hoje.

### 2.3 Integrantes

| Integrante | GitHub |
|---|---|
| Anderson Soares | `anderson-bsoares` |
| Caio Miyaji | `caioishii` |
| Gustavo Bragaia | `gustavobragaia` |
| Lucas Martinez Domingues | `lucasmd30` |

---

## 3. Quadro de responsabilidades

| Bullet | Anderson | Caio | Gustavo | Lucas |
|---|---|---|---|---|
| **H** — testes de unidade | UserService, OfferApiMapper, segurança, controllers Admin/Auth, ApiExceptionHandler | SecretaryOfferService, OfferService, controllers Secretary/Offer | StudentOfferService, SeaweedFsStorageService, controllers Student | ✅ SupervisorProfessorService (#18). ProfessorResponsavelService e os controllers do supervisor e do responsável ficam para quem tiver tempo |
| **I** — testes E2E | AD.01, PR.01, PR.02, PR.03, PR.04 | V.01, S.01, S.02, S.03, S.04 | AL.01, AL.02, AL.03, AL.04 | ✅ estrutura do `/e2e`, PageObjects base e o primeiro teste da U.01 (#17). U.01 (demais perfis), PS.01, PS.02 e PS.03 ficam para quem tiver tempo |
| **J** — testes manuais | sessão de AD.01 e PR.* | sessão de S.* | **lidera** | ✅ sessão de PS.* (#31) |
| **K** — cobertura | | | | ✅ JaCoCo configurado (#15); relatório final na fase 3 |
| **L** — GitHub Actions | job de E2E e badge final | | | ✅ workflow com o job de testes e cobertura (#21) |
| **M** — SonarCloud | | **lidera** | cadastra o secret `SONAR_TOKEN` | |
| **N** — mudanças | **N-2 · Mud2** (trocou com o Lucas) | N-4 · Mud4 | N-3 · Mud3 | ✅ **N-1 · Mud1** (#23) |
| **O** — problema do Sonar | O-1 | O-2 | O-3 | ✅ O-4 (#24) |
| **P** — refatoração | P-1 | P-2 | P-3 | ✅ P-4 (#25) |
| **Q** — bug fix | Q-1 | Q-2 | Q-3 | ✅ Q-4 (#27) |

**Revisores (rodízio):** os PRs do **Anderson** são revisados pelo **Lucas**; os do **Caio**, pelo **Anderson**; os do **Gustavo**, pelo **Caio**; os do **Lucas**, pelo **Gustavo**.

---

## 4. Fases e dependências

| Fase | O que acontece | Depende de |
|---|---|---|
| **0 — Preparação** | Criação das issues (cada um cria as suas, seção 5). Lucas: JaCoCo (K), estrutura do `/e2e` e PR com os status novos. Anderson: início do workflow (L). | — |
| **1 — Testes e infraestrutura** | Todos: H e I. Gustavo: J. Anderson: E2E no CI (L). Caio: SonarCloud (M). | H depende do JaCoCo; I depende da estrutura do `/e2e`; M depende de K e L |
| **2 — Mudanças e qualidade** | Todos: N, O, P e Q. | Pipeline (L) e Sonar (M) funcionando; para N-2/N-3/N-4, o PR dos status mergeado |
| **3 — Fechamento** | Relatório de cobertura final, atualização dos `.md`, revisão e fechamento de todas as issues. | Tudo acima |

Se uma dependência ainda não estiver na `main`, o assistente **não** deve reimplementá-la por conta própria: avise o integrante para combinar com o responsável.

**Estado em 26/11/2026:** todas as entregas da fase 0 e a pipeline (L) já estão em PRs abertos, esperando revisão (seção 0). Enquanto não forem mergeados, quem precisar delas pode criar a branch a partir da branch do PR correspondente, em vez da `main`.

---

## 5. Issues a criar (fase 0)

O bullet B exige uma issue por tarefa. **Já existem** (26/11/2026):

| Nº | Issue | Responsável |
|---|---|---|
| #8 | (#H) Testes de unidade | os 4 |
| #9 | (#I) Testes E2E com Playwright | os 4 |
| #10 | (#K) Relatório de cobertura | Lucas |
| #11 | (#N-2) Mud2 - Professor supervisor reprova plano de trabalho | **sem responsável: o Anderson deve se atribuir** |
| #12 | (#O-4) Correção de problema do Sonar - proteção CSRF desligada na API | Lucas |
| #13 | (#P-4) Refatoração - Extract Method na pré-condição de status do SupervisorProfessorService | Lucas |
| #14 | (#Q-4) Correção de bug - responsável reencerrava oferta já concluída | Lucas |
| #19 | (#L) GitHub Actions | Lucas (o Anderson pode se atribuir também, pelo job de E2E) |
| #22 | (#N-1) Mud1 - Administrador bloqueia/desbloqueia usuários | Lucas |
| #26 | bug: professor responsável consegue reencerrar uma oferta já concluída | Lucas (corrigido no #27) |
| #28 | bug: frequência do relatório não vem preenchida com o valor do aluno (PS.03) | livre, serve de Q |
| #29 | bug: formulários de aprovação do supervisor não têm o botão Cancelar | livre, serve de Q |
| #30 | bug: erro de validação aparece como "Validation failed." | livre, serve de Q |

**Ainda faltam** as issues abaixo. Cada integrante cria as suas, com a própria conta. As do Lucas já foram todas criadas. O Anderson **não** cria mais a N-1 (já existe, #22) e assume a #11 (Mud2).

| Quem cria | Issues |
|---|---|
| Lucas | ✅ todas criadas (ver a tabela acima) |
| Anderson | `(#O-1)`, `(#P-1)`, `(#Q-1)`. A `(#L)` e a `(#N-1)` já existem; para a Mud2, use a #11 |
| Caio | `(#M) Análise do SonarCloud`, `(#N-4) Mud4 - Professor responsável devolve documentação`, `(#O-2)`, `(#P-2)`, `(#Q-2)` |
| Gustavo | `(#J) Testes manuais`, `(#N-3) Mud3 - Professor supervisor reprova relatório`, `(#O-3)`, `(#P-3)`, `(#Q-3)` |

Modelo de comando (ajuste título, corpo e responsável):

```bash
gh issue create -R gustavobragaia/pescd-system \
  --title "(#N-1) Mud1 - Administrador bloqueia/desbloqueia usuários" \
  --body "Responsável: @anderson-bsoares
Revisor: @lucasmd30

O administrador pode bloquear e desbloquear usuários, exceto ele mesmo. Usuário bloqueado não consegue logar e recebe uma mensagem de erro clara." \
  --assignee anderson-bsoares
```

As issues O, P e Q começam com o título genérico (`(#O-1) Correção de problema do Sonar`, `(#P-1) Refatoração`, `(#Q-1) Correção de bug`) e o responsável atualiza título e descrição quando escolher o item concreto.

---

## 6. Convenções técnicas comuns

### 6.1 Testes de unidade (bullet H e testes das mudanças)

- JUnit 5 e Mockito, que já vêm pelos `spring-boot-starter-*-test` do `pom.xml` (confirme com `./mvnw dependency:tree`).
- **Sem contexto Spring:** usar `@ExtendWith(MockitoExtension.class)`, `@Mock` para repositórios, storage e encoder, e `@InjectMocks` para a classe testada. Nunca `@SpringBootTest` nos testes novos.
- Controllers podem ser testados chamando os métodos diretamente com o serviço mockado. Se o grupo preferir testar a camada HTTP, `@WebMvcTest` também é aceitável, desde que não precise de banco.
- Estrutura **Arrange / Act / Assert**, um comportamento por teste, nome descritivo (ex.: `aprovarPlanoComStatusDiferenteDePlanoEnviadoLancaExcecao`).
- `assertThrows` para exceções, verificando também a mensagem; `verify(...)` para efeitos colaterais (salvar no repositório, registrar log de status).
- Os casos saem das **regras de negócio do `REQUISITOS.md`** (pré-condições PC-x e regras RN-x), não só do código. Para cada `if`, cubra o lado verdadeiro e o falso (branch coverage).
- Pacote dos testes igual ao da classe testada, em `src/test/java/br/ufscar/pescd/...`.
- Rodar `./mvnw verify` e conferir a cobertura da sua parte em `target/site/jacoco/index.html` antes de abrir o PR.

### 6.2 Testes E2E (bullet I)

- Subprojeto em `/e2e`, Playwright com **JavaScript**, padrão **PageObjects**:
  ```
  e2e/
    package.json
    playwright.config.js
    pages/            # um PageObject por tela (LoginPage, UsersPage, OfferCreatePage...)
    fixtures/         # login por perfil e dados de teste
    tests/            # um arquivo por story: v01.spec.js, al02.spec.js...
  ```
- **Seletores só dentro dos PageObjects**, nunca nos arquivos de teste. Usar `getByRole`, `getByLabel` e `getByText`. A tela de login já tem os rótulos "Usuário" e "Senha".
- Pelo menos **1 teste por user story**. O nome do teste cita a story (ex.: `test('AL.02 - aluno envia plano de trabalho', ...)`).
- Arquivos PDF de teste ficam em `e2e/fixtures/files/`, com um PDF pequeno válido e outro acima de 5MB para os casos de limite.
- Rodar com o backend e o `docker compose` de pé: `cd e2e && npx playwright test`.

---

## 7. Tarefas por integrante

### 7.1 Anderson Soares (`anderson-bsoares`) — revisor dele: Lucas

**Fase 1 — L: GitHub Actions (completar o que o Lucas começou)**

O Lucas já fez a primeira parte do L no PR #21 (branch `L-lucas-ci`, issue #19): o `.github/workflows/ci.yml` com o job **`unit`**:
- roda em `push` na `main` e em **todo** `pull_request`;
- Temurin 17 com cache Maven;
- `docker compose up -d`, com espera pelo PostgreSQL (`pg_isready`) e pelo SeaweedFS (`/cluster/status`);
- `./mvnw -B verify`;
- o artefato `cobertura-jacoco`;
- o badge no `README.md`.

O CI está verde em todos os PRs do Lucas. **Não recriar o workflow.** Falta:

1. **Job `e2e`**, no mesmo `ci.yml`, depois que o PR #17 (estrutura do `/e2e`) estiver na `main`:
   - mesmo preparo do backend (`docker compose up -d` e a espera);
   - `cd e2e && npm ci && npx playwright install --with-deps chromium`;
   - `cd frontend && npm ci`;
   - `cd e2e && npm test`. O `playwright.config.js` já sobe a API e o front sozinho pelo `webServer`, com `reuseExistingServer: false` no CI;
   - publicar `e2e/playwright-report/` como artefato com `if: always()`.
2. Combinar com o Caio o passo do Sonar (bullet M).
3. Ao mexer no workflow, partir da branch `L-lucas-ci` (ou da `main`, depois do merge do #21).

**Fase 1 — H: testes de unidade**

Classes: `service/UserService`, `service/OfferApiMapper`, `security/RoleRedirectService`, `security/CustomUserDetailsService`, `security/RoleBasedAuthenticationSuccessHandler`, `controller/AdminUserApiController`, `controller/AdminUserController`, `controller/AuthApiController`, `controller/AuthController`, `controller/ApiExceptionHandler`.

Pontos de atenção: as regras do AD.01 (RN-3, não remover o próprio usuário; RN-4, e-mail único) e o redirecionamento por perfil do U.01 (RN-3 e RN-4, acúmulo de perfis).

**Fase 1 — I: E2E** de AD.01 (CRUD de usuários), PR.01, PR.02, PR.03 e PR.04, usando os PageObjects base do Lucas.

**Fase 1 — J:** executar a sessão de testes manuais de AD.01 e PR.* no formato definido pelo Gustavo e anexar as evidências.

**Fase 2 — N-2: Mud2, professor supervisor reprova o plano** (issue #11; troca com o Lucas)

O Lucas apresentou antes e fez a **Mud1** (bloquear/desbloquear usuários, PR #23). Por isso a **Mud2 passou para o Anderson**. Atribua-se à issue #11.

- Usar o status `PLANO_REPROVADO`, criado no PR #16 do Lucas. Parta da branch `N-lucas-novos-status` ou espere o merge do #16.
- Na tela do PS.02 (`frontend/src/pages/professor/SupervisorEnrollmentPage.jsx`), adicionar a ação "Reprovar" ao lado de "Aprovar plano", com **parecer obrigatório**.
- No `SupervisorProfessorService`, criar o `rejectPlan`. Desde o PR #25 do Lucas, a pré-condição de status é uma linha: `requireStatus(os, StudentOfferStatus.PLANO_ENVIADO)`. Use também o `changeStatus`, que grava o log com timestamp.
- Ao reprovar: salvar o parecer (o `WorkPlan` já tem `supervisorParecer`), mudar o status para `PLANO_REPROVADO` e registrar no log.
- O aluno vê o parecer e consegue reenviar o plano: a pré-condição do AL.02 (`StudentOfferService`) passa a aceitar "não enviado" **ou** "plano reprovado". **Atenção:** `WorkPlan` é `@OneToOne` único por inscrição, então o reenvio precisa **atualizar** o plano existente, e não criar outro.
- Testes de unidade de reprovar (com parecer, status errado e professor que não é o supervisor) e do reenvio. O `SupervisorProfessorServiceTest` do Lucas (PR #18) serve de modelo.
- Atualizar PS.02 e AL.02 no `REQUISITOS.md`.
- **Banco local:** o Hibernate cria restrições `CHECK` com os valores antigos do enum. Rode o SQL da nota no `README.md` do PR #16 (ou `docker compose down -v`), senão salvar `PLANO_REPROVADO` dá erro.
- A Mud3 (Gustavo) é a mesma coisa para o relatório: mantenham as duas parecidas.

**Fase 2 — O-1, P-1 e Q-1:** seção 8.

### 7.2 Caio Miyaji (`caioishii`) — revisor dele: Anderson

**Fase 1 — M: SonarCloud (lidera)**

1. Entrar no SonarCloud com o GitHub e importar `gustavobragaia/pescd-system`. O projeto é público, então o uso é gratuito.
2. Gerar o token e pedir ao **Gustavo** (dono do repositório) que cadastre o secret `SONAR_TOKEN` em *Settings → Secrets and variables → Actions*.
3. Desativar a *Automatic Analysis* no SonarCloud, porque a análise vai rodar pelo CI.
4. Adicionar ao job `unit` do workflow, depois do `verify`:
   ```bash
   ./mvnw -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
     -Dsonar.projectKey=<chave do projeto> \
     -Dsonar.organization=<organização> \
     -Dsonar.host.url=https://sonarcloud.io \
     -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml
   ```
   com `SONAR_TOKEN: ${{ secrets.SONAR_TOKEN }}` no `env`. Combinar a alteração com o Anderson.
5. Adicionar o badge do quality gate no `README.md` e avisar o grupo quando a primeira análise estiver disponível, porque ela gera a lista de onde sai o bullet O.

**O que já se sabe da análise (26/11/2026):** para o O-4, o Lucas rodou o Sonar num projeto **manual**, na conta dele (`es2-projetopratico_pescd-system`), da própria máquina.

- O perfil de regras padrão desse projeto é o **Sonar way core**, que só tem as regras mais importantes.
- A análise achou **só 1 problema**: a vulnerabilidade `java:S4502` (CSRF desligado na API). O Lucas já corrigiu no PR #24.
- Com esse perfil, **não sobra problema para O-1, O-2 e O-3**. No projeto do grupo, configure o perfil **Sonar way** (completo) em *Quality Profiles*, para aparecerem também os *code smells*. Avise o grupo da lista.

**Fase 1 — H: testes de unidade**

Classes: `service/SecretaryOfferService`, `service/OfferService`, `controller/SecretaryOfferApiController`, `controller/SecretaryOfferController`, `controller/OfferApiController`.

Pontos de atenção: o `SecretaryOfferService` é a classe com mais desvios do sistema. Cubram as regras do S.01 (nome montado a partir do semestre quando vazio, data de fim depois da de início), a importação de CSV do S.02 (aluno existente só é matriculado; aluno novo é criado com e-mail como usuário e RA como senha; cabeçalho e linhas inválidas), os status de oferta do S.03 e o encerramento do S.04 (só no status "Aguardando encerramento do secretário").

**Fase 1 — I: E2E** de V.01, S.01, S.02, S.03 e S.04.

**Fase 1 — J:** executar a sessão manual de S.* e anexar as evidências.

**Fase 2 — N-4: Mud4, professor responsável devolve a documentação**

- Usar o status `DOCUMENTACAO_DEVOLVIDA` criado no PR #16 do Lucas. Parta da branch `N-lucas-novos-status` ou espere o merge, e rode o SQL do `README.md` no banco local (restrições `CHECK`).
- Na tela do PR.02, adicionar a ação "Devolver" ao lado de "Finalizar", com **parecer obrigatório**.
- Ao devolver: salvar o parecer, mudar o status do aluno, registrar a mudança no log de status com timestamp.
- O aluno vê o parecer e consegue reenviar a documentação: a pré-condição do AL.03 passa a aceitar "não enviado" **ou** "documentação devolvida".
- Testes de unidade de devolver (com e sem parecer, status errado) e do reenvio.
- Atualizar PR.02 e AL.03 no `REQUISITOS.md`.

**Fase 2 — O-2, P-2 e Q-2:** seção 8.

### 7.3 Gustavo Bragaia (`gustavobragaia`) — revisor dele: Caio

**Fase 0 — secret do Sonar:** como dono do repositório, cadastrar o `SONAR_TOKEN` quando o Caio enviar o token. Também é ele quem confirma que os quatro integrantes têm permissão de escrita.

**Fase 1 — J: testes manuais (lidera)**

1. Criar `docs/testes-manuais/` com um `README.md` contendo o plano e a tabela de casos (ID, story, critério, entrada, resultado esperado, resultado obtido, evidência).
   - **O Lucas já executou a sessão de PS.\*** (PR #31): `docs/testes-manuais/ps.md`, com 17 casos e prints em `docs/testes-manuais/evidencias/`. Use o mesmo formato de tabela (ID, story/regra, critério, entrada, esperado, obtido, situação, evidência), um arquivo por sessão (`al.md`, `s.md`, `pr-ad.md`...), e o `README.md` só como índice.
   - **Atenção:** o `.gitignore` original ignorava a pasta `/docs/` inteira. O PR #31 mudou para `/docs/*` com exceções `!/docs/testes-manuais/` e `!/docs/sonar/`.
   - Crie a issue `(#J) Testes manuais`. Ela ainda não existe.
2. Aplicar os critérios vistos em aula:
   - **Particionamento em classes de equivalência** e **análise de valor-limite** onde há fronteiras: PDF de até 5MB (AL.02, AL.03, AL.04: testar 0 bytes, perto de 5MB, exatamente 5MB e acima), arquivo que não é PDF, frequência de 0 a 100% (AL.04 e PS.03: -1, 0, 100, 101), data de fim igual à e anterior à data de início (S.01), e-mail duplicado (AD.01), CSV sem cabeçalho, com colunas faltando e com aluno repetido (S.02).
   - Testes de **controle de acesso** (RNG-1): acessar a URL de outro perfil estando logado.
   - **Oferta concluída** (RNG-4): nenhuma opção de inserir, atualizar ou excluir.
3. Definir o formato das sessões e distribuir: Anderson (AD.01 e PR.*), Caio (S.*), Lucas (PS.*). O Gustavo executa AL.*, V.01, U.01 e os casos de controle de acesso.
4. Guardar os prints em `docs/testes-manuais/evidencias/`.
5. Cada falha vira issue com label `bug` (seção 1.3), linkada na tabela.

**Fase 1 — H: testes de unidade**

Classes: `service/StudentOfferService`, `storage/SeaweedFsStorageService`, `controller/StudentOfferApiController`, `controller/StudentOfferController`.

Pontos de atenção: as pré-condições de cada envio (AL.02 e AL.03 só com status "não enviado"; AL.04 só com "plano aprovado"), as validações de arquivo (PDF, 5MB) e as mudanças de status. No `SeaweedFsStorageService`, mockar o cliente HTTP para cobrir sucesso e falha do SeaweedFS.

**Fase 1 — I: E2E** de AL.01, AL.02, AL.03 e AL.04. Ver o item 2 da seção 2.2 sobre ofertas "em andamento".

**Fase 2 — N-3: Mud3, professor supervisor reprova o relatório**

- Usar o status `RELATORIO_REPROVADO` criado no PR #16 do Lucas. Parta da branch `N-lucas-novos-status` ou espere o merge, e rode o SQL do `README.md` no banco local (restrições `CHECK`). Para a pré-condição, use o `requireStatus(os, StudentOfferStatus.RELATORIO_ENVIADO)` criado no PR #25.
- Na tela do PS.03, adicionar a ação "Reprovar" ao lado de "Aprovar", com **parecer obrigatório**.
- Ao reprovar: salvar o parecer, mudar o status, registrar no log com timestamp.
- O aluno vê o parecer e consegue reenviar o relatório: a pré-condição do AL.04 passa a aceitar "plano aprovado" **ou** "relatório reprovado".
- Testes de unidade de reprovar e do reenvio.
- Atualizar PS.03 e AL.04 no `REQUISITOS.md`.
- A Mud2 (agora do **Anderson**) segue o mesmo padrão para o plano. Mantenham a implementação parecida e olhem o PR um do outro.
- **Revisão:** você revisa os PRs do Lucas. Ver a ordem de merge na seção 0.

**Fase 2 — O-3, P-3 e Q-3:** seção 8.

### 7.4 Lucas Martinez Domingues (`lucasmd30`) — revisor dele: Gustavo

**Parte do Lucas concluída em 26/11/2026** (ele apresenta antes do resto do grupo). Tudo está em PRs abertos, com o CI verde, esperando a revisão do Gustavo:

| Bullet | O que foi feito | PR | Issue |
|---|---|---|---|
| B | Issues H, I, K, N-2, O-4, P-4 e Q-4 (fase 0), L, N-1 e os bugs | — | #8–#14, #19, #22, #26, #28–#30 |
| K | JaCoCo no `pom.xml` (0.8.16; exclui `PescdApplication`, `config`, `dto` e `entity`), relatório na fase `verify` e a seção "Cobertura de testes" no README | #15 | #10 |
| — | Status novos `PLANO_REPROVADO`, `DOCUMENTACAO_DEVOLVIDA` e `RELATORIO_REPROVADO` (enum, mensagens, cores, RN-2 do S.03 e nota no README sobre as restrições `CHECK` do banco) | #16 | (destrava as Mud2, 3 e 4) |
| I | Estrutura do `/e2e`: Playwright 1.65.1, `playwright.config.js` (sobe a API e o front, `workers: 1`), `BasePage`, `LoginPage`, fixtures `loginAs` e `users.js`, e o teste U.01 do admin | #17 | #9 |
| H | 30 testes do `SupervisorProfessorService` (100% de linhas e branches da classe) | #18 | #8 |
| L | Workflow de CI com o job `unit` e o badge | #21 | #19 |
| N | **Mud1**: bloquear e desbloquear usuários (o admin não bloqueia a si mesmo; o bloqueado recebe 401 "Usuário bloqueado. Procure o administrador."), AD.01 RN-5 e RN-6, 14 testes | #23 | #22 |
| O | Sonar `java:S4502`: CSRF religado na API com `csrf.spa()` e o front envia `X-XSRF-TOKEN`; prints em `docs/sonar/` | #24 | #12 |
| P | Extract Method `requireStatus` no `SupervisorProfessorService` (os testes do #18 passam sem alteração) | #25 | #13 |
| Q | O responsável reencerrava uma oferta já concluída (RNG-4); teste que falhava antes e passa depois | #27 | #14 e #26 |
| J | Sessão manual de PS.*: 17 casos, 3 falhas viraram bugs | #31 | #28, #29, #30 |

**Cobertura:** de 0,3% para 14,3% em branches no topo da pilha. **SonarCloud:** de 1 para 0 vulnerabilidades.

**Ficou para depois:**
- testes do `ProfessorResponsavelService` e dos controllers do supervisor e do responsável (H);
- E2E de U.01 (demais perfis), PS.01, PS.02 e PS.03 (I);
- relatório final do K (fase 3, depois dos testes de todos);
- a parte dele no `USO-DE-IA.MD`.

Qualquer integrante com tempo pode pegar os itens de H e I.

---

## 8. Bullets O, P e Q (todos, fase 2)

Cada integrante faz **um de cada**, de preferência **dentro da área em que escreveu os testes do H**, porque esses testes protegem o código alterado.

### O — problema apontado pelo Sonar

- Escolher no SonarCloud um problema da sua área, dando prioridade a *Bugs* e *Vulnerabilities* antes de *Code Smells*. Avisar no grupo qual escolheu para ninguém pegar o mesmo.
- Atualizar a issue com o link do problema, a regra do Sonar e o arquivo e a linha.
- Corrigir, rodar `./mvnw verify` e conferir que a cobertura não caiu. Depois do merge, confirmar no SonarCloud que o problema sumiu.

### P — refatoração

- Escolher um trecho com um *code smell* claro na sua área. Lugares para procurar: métodos longos nos serviços (como a importação de CSV), lógica repetida entre o controller MVC e o controller da API do mesmo perfil, strings de status repetidas, condicionais grandes.
- A descrição da issue e do PR traz o **rationale**:
  - o problema (qual *smell* e por que atrapalha);
  - a refatoração aplicada, pelo nome do catálogo do Fowler (Extract Method, Extract Class, Replace Magic Literal, Move Method, Decompose Conditional...);
  - o antes e o depois, em trechos curtos;
  - a evidência de que o comportamento não mudou: **os testes do H continuam passando sem nenhuma alteração**.
- Não repetir a mesma refatoração de outro integrante.

### Q — correção de bug

- Já há 3 bugs livres, encontrados nos testes manuais de PS (#31): **#28** (a frequência do PS.03 não vem preenchida com a do aluno; correção no front, em `SupervisorEnrollmentPage.jsx`), **#29** (falta o botão Cancelar nos formulários do supervisor; front) e **#30** ("Validation failed." no lugar da mensagem do campo; `ApiExceptionHandler` e/ou front). O #30 é o único com correção no backend, testável com um teste de unidade que falha antes.
- Escolher uma issue com label `bug` aberta durante o H ou o J. Quem encontrou não precisa ser quem corrige, mas cada bug tem um único responsável: combinem no grupo.
- Primeiro escrever um teste de unidade que **falha** por causa do bug, depois corrigir e ver o teste passar. O PR cita a issue do bug e a issue Q com `Closes`.

---

## 9. Relatório de entendimento (obrigatório ao final de cada fase)

O projeto será apresentado e o professor vai fazer perguntas a **cada integrante** sobre o que mudou. Por isso, ao terminar as tarefas de uma fase, o assistente deve gerar um **relatório minucioso** para o integrante estudar. O objetivo é que ele entenda e consiga explicar, com as próprias palavras, cada decisão tomada.

**Onde salvar:** **fora do repositório** (por exemplo `../relatorios-pescd/<nome>-fase-<n>.md`, na pasta acima do clone). O relatório **nunca** é commitado, seguindo a seção 1.1.

**O que o relatório deve conter, para cada tarefa feita:**

1. **Resumo:** o que foi feito, em que issue e PR, e quais arquivos mudaram.
2. **Testes de unidade (H e testes das mudanças):** para cada teste, qual regra do `REQUISITOS.md` (PC-x ou RN-x) ou qual desvio do código ele cobre, por que aqueles valores de entrada foram escolhidos (classe de equivalência, valor-limite), o que é mockado e por quê, e o que o `verify` confere. Incluir a cobertura de branches da classe antes e depois e quais desvios ficaram sem cobertura, com o motivo.
3. **Testes E2E (I):** o fluxo de cada teste, quais PageObjects foram criados e o que cada um encapsula, de onde vêm os dados (seed ou criados no teste) e por que os seletores escolhidos são estáveis.
4. **Testes manuais (J):** o critério usado em cada caso e por que aquela entrada é interessante.
5. **Bugs (Q e os encontrados no H e no J):** como o bug foi encontrado, qual regra ele viola, a **causa raiz** no código, o código **antes e depois** da correção, e o teste que falhava antes e passa depois.
6. **Mudanças (N):** quais camadas foram alteradas (entidade, enum, serviço, controller, frontend, mensagens) e por quê, o novo fluxo de status em forma de diagrama simples (ex.: `plano enviado → plano reprovado → plano enviado`), as alternativas consideradas e o motivo da escolha, e o que mudou no `REQUISITOS.md`.
7. **Sonar (O):** o que a regra do Sonar diz, por que aquilo é um problema e o antes e depois do código.
8. **Refatoração (P):** o *smell*, o nome da refatoração, o antes e depois, e por que o comportamento continua igual.
9. **Infraestrutura (K, L, M), quando for o caso:** o que cada passo do workflow ou da configuração faz, linha por linha, e o que acontece se ele falhar.
10. **Conceitos envolvidos:** explicação curta dos conceitos de Engenharia de Software 2 que aparecem no trabalho (mock vs. stub, branch coverage, GFC, PageObjects, classes de equivalência, valor-limite, integração contínua, quality gate, refatoração).
11. **Perguntas que o professor pode fazer:** uma lista de 8 a 12 perguntas prováveis sobre a parte do integrante, cada uma com uma resposta curta e correta. Ex.: "Por que você usou Mockito e não `@SpringBootTest`?", "Que desvio esse teste cobre?", "Como você garante que a refatoração não mudou o comportamento?".

O relatório deve ser escrito para alguém que vai **estudar e ser arguido**: explicando o porquê de cada escolha, e não apenas listando o que foi feito. Depois de gerá-lo, o assistente pergunta ao integrante se ficou alguma dúvida e explica de novo o que for preciso.

---

## 10. Fase 3 — fechamento (todos)

- [ ] Lucas: relatório de cobertura final e comparação com a linha de base no README.
- [ ] Todos: `REQUISITOS.md` atualizado com as quatro mudanças.
- [ ] Todos: `README.md` com como rodar os testes de unidade, o E2E e onde ver a cobertura e o Sonar.
- [ ] Todos: cada um atualiza a sua parte do `USO-DE-IA.MD` (bullet E).
- [ ] Revisores: todas as issues de H a Q fechadas, cada uma com o PR associado.
- [ ] `main` com a pipeline verde e o quality gate do Sonar aprovado.
