# Testes manuais — Secretário (S.01, S.02, S.03 e S.04)

Sessão executada em 05/12/2026 por Caio.

## Ambiente

- Backend e front-end rodando localmente (`./mvnw spring-boot:run` e `npm run dev`), com o PostgreSQL e o SeaweedFS do `docker-compose.yml`, começando com o banco vazio.
- Versão testada: commit `3eb5496` (branch `main`).
- Dados do `DataInitializer`:
  - quatro ofertas, todas com a data de fim já passada (a mais recente, "Algoritmo e Estrutura de Dados I", termina em 09/07/2026);
  - `alevada` supervisiona `jlima` em "Algoritmo e Estrutura de Dados I", com **plano enviado**;
  - `ccomin` é o professor responsável das ofertas criadas nos testes;
  - `aendo` é professor (usado para testar e-mail de quem não é aluno).
- Ofertas criadas durante a sessão: "Oferta teste manual" (CT-01), "Oferta PESCD 2027/1" (CT-02) e "Oferta datas iguais" (CT-04).

## Critérios usados

- **Classes de equivalência:** entradas válidas e inválidas de cada campo (nome vazio, semestre vazio; aluno novo, repetido, de outra oferta e e-mail de professor; CSV válido e com coluna faltando).
- **Análise de valor-limite:** data de fim igual à data de início e um dia depois (S.01 RN-2); oferta com 0 alunos (S.03 RN-2).
- **Pré-condição de status:** o encerramento só pode ser feito com a oferta "Aguardando encerramento do secretário" (S.04 PC-2).
- **Controle de acesso (RNG-1):** abrir a tela do secretário com o perfil de aluno.

## Casos

Cada caso tem um print. A seção [Evidências](#evidências), no fim, mostra todos eles com o que observar em cada um.

| ID | Story / regra | Critério | Entrada | Resultado esperado | Resultado obtido | Situação | Evidência |
|---|---|---|---|---|---|---|---|
| CT-01 | S.01 RN-1, RN-3, RN-4 | Classe válida | Nome "Oferta teste manual", semestre 2026/2, 03/08/2026 a 11/12/2026, responsável César Comin | Oferta criada "Em andamento", com data e usuário de criação registrados | Oferta criada "Em andamento" com o César Comin. No banco, `created_at` e `created_by` = `secretario` | Passou | [s01-ct01a](evidencias/s01-ct01a-formulario-preenchido.jpg), [s01-ct01b](evidencias/s01-ct01b-oferta-criada.jpg) |
| CT-02 | S.01 RN-1 (nome opcional) | Classe válida (nome vazio) | Nome vazio, semestre 2027/1, 01/03/2027 a 09/07/2027 | Nome montado a partir do semestre | Oferta criada com o nome "Oferta PESCD 2027/1" | Passou | [s01-ct02](evidencias/s01-ct02-nome-vazio.jpg) |
| CT-03 | S.01 RN-2 | Valor-limite inválido (fim = início) | Início e fim em 10/08/2026 | Criação recusada | "A data de fim deve ser depois da data de início." | Passou | [s01-ct03](evidencias/s01-ct03-fim-igual-ao-inicio.jpg) |
| CT-04 | S.01 RN-2 | Valor-limite válido (fim = início + 1 dia) | Início 10/08/2026 e fim 11/08/2026 | Oferta criada | Oferta "Oferta datas iguais" criada | Passou | [s01-ct04](evidencias/s01-ct04-fim-um-dia-depois.jpg) |
| CT-05 | S.01 RN-1 (semestre obrigatório) | Classe inválida (vazio) | Semestre vazio | Envio bloqueado | O navegador bloqueou: "Preencha este campo." | Passou | [s01-ct05](evidencias/s01-ct05-semestre-vazio.jpg) |
| CT-06 | S.02 RN-1 | Classe válida (aluno novo) | Ana Pereira, `ana.pereira@estudante.ufscar.br`, RA 812345 | Aluno cadastrado e inscrito com "Não enviado" | "Aluno adicionado à oferta." e a Ana na lista com "Não enviado" | Passou | [s02-ct06](evidencias/s02-ct06-aluno-novo.jpg) |
| CT-07 | S.02 RN-2 | Classe inválida (aluno repetido) | Os mesmos dados do CT-06 | Inscrição recusada | "Este aluno já está inscrito nesta oferta." | Passou | [s02-ct07](evidencias/s02-ct07-aluno-repetido.jpg) |
| CT-08 | S.02 RN-1 | Classe inválida (e-mail de professor) | André Endo, `andre.endo@ufscar.br` | Inscrição recusada | "O e-mail informado pertence a um usuário que não é aluno." | Passou | [s02-ct08](evidencias/s02-ct08-email-de-professor.jpg) |
| CT-09 | S.02 RN-2 (aluno em várias ofertas) | Classe válida (aluno já existente) | `marina.souza@estudante.ufscar.br`, já inscrita em "Algoritmo e Estrutura de Dados I" | Aluna inscrita sem criar outro usuário | "Aluno adicionado à oferta." e a Marina na lista | Passou | [s02-ct09](evidencias/s02-ct09-aluna-de-outra-oferta.jpg) |
| CT-10 | S.02 RN-3 | Classe válida (CSV) | CSV com a Bruna Alves (nova, RA 812346) e o João Lima (já existe) | Os dois inscritos; a Bruna cadastrada | "2 aluno(s) importado(s) do CSV." e os dois na lista | Passou | [s02-ct10](evidencias/s02-ct10-csv-valido.jpg) |
| CT-11 | S.02 RN-3 | Classe inválida (coluna faltando) | CSV com a linha `812347,Carla Dias`, sem e-mail | Importação recusada | "Linha 2 inválida: esperado RA,NOME_COMPLETO,EMAIL." e ninguém inscrito | Passou | [s02-ct11](evidencias/s02-ct11-csv-coluna-faltando.jpg) |
| CT-12 | S.02 RN-1, RN-3 | Classe inválida (e-mail de professor no CSV) | CSV com a linha `800001,André Endo,andre.endo@ufscar.br` | Linha recusada, como no CT-08 | "1 aluno(s) importado(s) do CSV." e o professor inscrito como aluno | **Falhou** | [s02-ct12](evidencias/s02-ct12-csv-com-professor.jpg) |
| CT-13 | S.02 RN-3 (usuário e senha) | Classe válida | Login com `bruna.alves@estudante.ufscar.br` e a senha 812346 (o RA) | A aluna entra e vê a oferta | Entrou como "Bruna Alves · ALUNO" e vê "Oferta teste manual" | Passou | [s02-ct13](evidencias/s02-ct13-login-aluno-csv.jpg) |
| CT-14 | S.03 RN-1 | — | Abrir a lista de ofertas | Lista com nome, semestre, período e status, com as datas cadastradas | A lista tem as informações, mas as datas aparecem um dia antes: 03/03/2026 vira 02/03/2026 | **Falhou** | [s03-ct14](evidencias/s03-ct14-lista-de-ofertas.jpg) |
| CT-15 | S.03 RN-1 ("Em atraso") | — | Olhar o status das ofertas que terminaram em 2024 e 2025 | Status "Em atraso" | Todas aparecem "Em andamento" | **Falhou** | [s03-ct14](evidencias/s03-ct14-lista-de-ofertas.jpg) |
| CT-16 | S.03 RN-2 | Classe válida | "Detalhes" de "Algoritmo e Estrutura de Dados I" | Alunos inscritos e o status de cada um | Lucas Ferreira e Marina Souza "Não enviado", João Lima "Plano enviado" | Passou | [s03-ct16](evidencias/s03-ct16-detalhes-da-oferta.jpg) |
| CT-17 | S.03 RN-2 | Valor-limite (0 alunos) | "Detalhes" da "Oferta PESCD 2027/1", sem alunos | Mensagem de que não há alunos inscritos | "Nenhum aluno inscrito ainda." | Passou | [s01-ct02](evidencias/s01-ct02-nome-vazio.jpg) |
| CT-18 | S.03 RN-3 | — | `alevada` aprova o plano do João Lima; o secretário abre "Ver detalhes" do João | Dados do aluno e o log das mudanças de status | Nome, e-mail, status, supervisor e o histórico "Plano enviado → Plano aprovado" com data e hora | Passou | [s03-ct18](evidencias/s03-ct18-historico-do-aluno.jpg) |
| CT-19 | S.04 PC-2, RN-1 | Pré-condição | "Oferta teste manual", "Em andamento" | O botão "Encerrar oferta" não aparece | O botão aparece; ao clicar, "Validation failed." | **Falhou** | [s04-ct19](evidencias/s04-ct19-encerrar-em-andamento.jpg) |
| CT-20 | S.04 RN-2 | Classe válida | `ccomin` encerra a "Oferta PESCD 2027/1" (PR.03); o secretário clica em "Encerrar oferta" | Confirmação com as instruções; depois, status "Concluída" | Não pede confirmação: aparece "Validation failed." e a oferta continua aguardando | **Falhou** | [s04-ct20](evidencias/s04-ct20-encerrar-aguardando.jpg) |
| CT-21 | RNG-1 (controle de acesso) | Acesso indevido | Aluna `lferreira` abre `/secretaria/ofertas` | Acesso negado | Redirecionada para a página inicial. A API `/api/secretary/offers` respondeu 403 | Passou | [acesso-ct21](evidencias/acesso-ct21-aluno-na-tela-do-secretario.jpg) |

## Resumo

- **21 casos:** 16 passaram e 5 falharam.
- **Falhas registradas como bugs:**
  - CT-12: a importação por CSV inscreve um professor como aluno — [#47](https://github.com/gustavobragaia/pescd-system/issues/47);
  - CT-14: as datas das ofertas aparecem um dia antes — [#54](https://github.com/gustavobragaia/pescd-system/issues/54);
  - CT-15: oferta vencida não aparece como "Em atraso" — [#55](https://github.com/gustavobragaia/pescd-system/issues/55);
  - CT-19 e CT-20: o secretário não consegue encerrar a oferta, e o botão aparece em qualquer status — [#52](https://github.com/gustavobragaia/pescd-system/issues/52).

## Observações

- O bug de datas (#54) é só na tela: no banco, a "Oferta teste manual" está gravada com 2026-08-03 a 2026-12-11, como foi digitado. Por isso ele aparece em quase todos os prints.
- A "Oferta PESCD 2027/1" começa em 2027 e aparece "Em andamento". A S.03 RN-1 não diz qual status uma oferta que ainda não começou deve ter.
- A S.04 RN-1 fala em um botão "Encerrar" na lista de ofertas. No sistema, o botão fica na tela de detalhes da oferta.
- O histórico do João Lima (CT-18) estava vazio antes da aprovação, porque os dados do `DataInitializer` não registram log. Por isso o plano foi aprovado pelo `alevada` antes do caso.
- No CT-21, o acesso é negado, mas sem nenhuma mensagem: o aluno só é levado para a página inicial.

## Evidências

Os prints de cada caso, na ordem da tabela. O usuário logado aparece no canto superior direito de cada tela.

| Usuário | Papel nos testes |
|---|---|
| `secretario` | cria as ofertas, adiciona os alunos e acompanha as ofertas |
| `bruna.alves@estudante.ufscar.br` | aluna cadastrada pelo CSV do CT-10 |
| `alevada` | supervisor do João Lima (aprova o plano antes do CT-18) |
| `ccomin` | responsável pela "Oferta PESCD 2027/1" (encerra a oferta antes do CT-20) |
| `lferreira` | aluno |

### S.01

**CT-01 — criar oferta.** O formulário preenchido (primeiro print) e a oferta criada, "Em andamento", com o César Comin como responsável (segundo print). O período aparece como 02/08/2026 – 10/12/2026, um dia antes do que foi digitado (#54).

![CT-01a](evidencias/s01-ct01a-formulario-preenchido.jpg)

![CT-01b](evidencias/s01-ct01b-oferta-criada.jpg)

**CT-02 — nome vazio.** A oferta foi criada com o nome "Oferta PESCD 2027/1", montado a partir do semestre.

![CT-02](evidencias/s01-ct02-nome-vazio.jpg)

**CT-03 — fim igual ao início.** A criação é recusada com "A data de fim deve ser depois da data de início.".

![CT-03](evidencias/s01-ct03-fim-igual-ao-inicio.jpg)

**CT-04 — fim um dia depois do início.** A oferta é criada.

![CT-04](evidencias/s01-ct04-fim-um-dia-depois.jpg)

**CT-05 — semestre vazio.** O navegador bloqueia o envio com "Preencha este campo.".

![CT-05](evidencias/s01-ct05-semestre-vazio.jpg)

### S.02

**CT-06 — aluno novo.** Aparece "Aluno adicionado à oferta." e a Ana Pereira na lista com "Não enviado".

![CT-06](evidencias/s02-ct06-aluno-novo.jpg)

**CT-07 — aluno repetido.** Com os mesmos dados, aparece "Este aluno já está inscrito nesta oferta." e a lista continua com um aluno.

![CT-07](evidencias/s02-ct07-aluno-repetido.jpg)

**CT-08 — e-mail de professor.** Aparece "O e-mail informado pertence a um usuário que não é aluno." e ninguém é inscrito.

![CT-08](evidencias/s02-ct08-email-de-professor.jpg)

**CT-09 — aluna de outra oferta.** A Marina Souza, que já está em "Algoritmo e Estrutura de Dados I", também é inscrita nesta oferta.

![CT-09](evidencias/s02-ct09-aluna-de-outra-oferta.jpg)

**CT-10 — CSV válido.** Aparece "2 aluno(s) importado(s) do CSV." e a Bruna Alves e o João Lima entram na lista.

![CT-10](evidencias/s02-ct10-csv-valido.jpg)

**CT-11 — CSV com coluna faltando.** Aparece "Linha 2 inválida: esperado RA,NOME_COMPLETO,EMAIL." e a lista continua com quatro alunos.

![CT-11](evidencias/s02-ct11-csv-coluna-faltando.jpg)

**CT-12 — CSV com e-mail de professor (falhou, #47).** Pela tela, o mesmo e-mail é recusado (CT-08), mas pelo CSV aparece "1 aluno(s) importado(s) do CSV." e o André Endo entra na lista de alunos.

![CT-12](evidencias/s02-ct12-csv-com-professor.jpg)

**CT-13 — login do aluno cadastrado pelo CSV.** Com o e-mail e o RA, a Bruna entra ("Bruna Alves · ALUNO") e vê a "Oferta teste manual".

![CT-13](evidencias/s02-ct13-login-aluno-csv.jpg)

### S.03

**CT-14 e CT-15 — lista de ofertas (falharam, #54 e #55).** A lista tem nome, semestre, período, status e inscritos. As datas aparecem um dia antes (a seed cadastra 03/03/2026 para "Algoritmo e Estrutura de Dados I"), e as ofertas que terminaram em 2024 e 2025 aparecem "Em andamento", e não "Em atraso". O print foi tirado no início da sessão, antes de criar as ofertas dos testes.

![CT-14](evidencias/s03-ct14-lista-de-ofertas.jpg)

**CT-16 — detalhes da oferta.** Os três alunos de "Algoritmo e Estrutura de Dados I" com o status de cada um.

![CT-16](evidencias/s03-ct16-detalhes-da-oferta.jpg)

**CT-17 — oferta sem alunos.** O print do CT-02 mostra a "Oferta PESCD 2027/1" com "Alunos inscritos (0)" e "Nenhum aluno inscrito ainda.".

**CT-18 — detalhes do aluno.** Os dados do João Lima e o histórico com a mudança de "Plano enviado" para "Plano aprovado", com data e hora.

![CT-18](evidencias/s03-ct18-historico-do-aluno.jpg)

### S.04

**CT-19 — encerrar oferta em andamento (falhou, #52).** O botão "Encerrar oferta" aparece com a oferta "Em andamento". Ao clicar, aparece "Validation failed." e nada muda.

![CT-19](evidencias/s04-ct19-encerrar-em-andamento.jpg)

**CT-20 — encerrar oferta aguardando o secretário (falhou, #52).** A oferta está "Aguardando encerramento do secretário". Ao clicar em "Encerrar oferta", o sistema não pede confirmação nem mostra as instruções: aparece "Validation failed." e o status não muda.

![CT-20](evidencias/s04-ct20-encerrar-aguardando.jpg)

### Controle de acesso

**CT-21 — aluno abrindo a tela do secretário.** Logada como `lferreira` ("Lucas Ferreira · ALUNO"), a aluna digitou `/secretaria/ofertas` e foi levada para a página inicial, sem ver as ofertas.

![CT-21](evidencias/acesso-ct21-aluno-na-tela-do-secretario.jpg)
