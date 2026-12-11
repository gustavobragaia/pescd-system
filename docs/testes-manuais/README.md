# Testes manuais

Plano e registro das sessões de testes manuais do PESCD (bullet J).

## Como as sessões são feitas

- Cada sessão cobre um grupo de stories do `REQUISITOS.md` e fica num arquivo próprio.
- Os casos são escolhidos com os critérios vistos em aula:
  - **classes de equivalência:** entradas válidas e inválidas de cada campo;
  - **análise de valor-limite:** onde há fronteira (tamanho do PDF até 5 MB, frequência de 0 a 100%, datas da oferta, quantidade de registros);
  - **pré-condições de status:** a ação só aparece no status exigido pela story;
  - **controle de acesso (RNG-1)** e **oferta concluída (RNG-4)**.
- Cada caso tem um print em `evidencias/`.
- Toda falha vira uma issue com o label `bug` (passos, resultado esperado citando a regra, resultado obtido e evidência), linkada na tabela.

## Formato da tabela

| ID | Story / regra | Critério | Entrada | Resultado esperado | Resultado obtido | Situação | Evidência |
|---|---|---|---|---|---|---|---|

## Sessões

| Arquivo | Stories | Responsável |
|---|---|---|
| [al.md](al.md) | AL.01–AL.04, V.01, U.01, controle de acesso e RNG-4 | Gustavo Bragaia |
| [ps.md](ps.md) | PS.01–PS.03 | Lucas Martinez Domingues |
| `s.md` | S.01–S.04 | Caio Miyaji |
| `ad01prs.md` | AD.01 e PR.01–PR.04 | Anderson Soares |
