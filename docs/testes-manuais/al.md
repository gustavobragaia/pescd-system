# Testes manuais — Aluno, Visitante, Login e controle de acesso

Sessão executada em 10/12/2026 por Gustavo Bragaia.

Cobre AL.01, AL.02, AL.03, AL.04, V.01, U.01, os casos de controle de acesso (RNG-1) e de oferta concluída (RNG-4).

## Ambiente

- Backend e front-end rodando localmente (`./mvnw spring-boot:run` e `npm run dev`), com o PostgreSQL e o SeaweedFS do `docker-compose.yml`.
- Versão testada: `main` no commit `3eb5496`.
- As ofertas do `DataInitializer` têm datas de 2024 a 2026/1. Para os casos de AL.02, AL.03 e AL.04, criei pela API, logado como `secretario`, uma oferta nova em andamento e um aluno novo inscrito nela (entra com o e-mail como usuário e o RA como senha, regra do S.02). Cada caso usa o seu próprio aluno.
- Para AL.04, o plano de cada aluno foi enviado e aprovado pelo `alevada` antes do caso.
- Para o RNG-4, a oferta "Processamento Digital de Imagens" (os dois alunos já concluídos) foi encerrada pelo responsável `ccomin` e depois pelo `secretario`.

## Critérios usados

- **Classes de equivalência:** arquivo PDF válido, arquivo que não é PDF, arquivo vazio; campos preenchidos e vazios; usuário existente e inexistente.
- **Análise de valor-limite:**
  - tamanho do arquivo (AL.02 RN-3, máximo 5 MB): 0 bytes, 5 MB − 100 KB, exatamente 5 MB e 5 MB + 1 KB;
  - frequência do relatório (AL.04 RN-1, 0 a 100%): -1, 0, 100 e 101;
  - carga horária da documentação (AL.03): 0.
- **Pré-condição de status (PC-4):** cada envio só aparece no status exigido, e o formulário aberto direto pela URL não aceita o envio fora dele.
- **Controle de acesso (RNG-1):** aluno abrindo telas de outros perfis, aluno abrindo a inscrição de outro aluno e visitante abrindo a tela do aluno.
- **Oferta concluída (RNG-4):** nenhuma opção de inserir ou alterar.

## Casos

| ID | Story / regra | Critério | Entrada | Resultado esperado | Resultado obtido | Situação | Evidência |
|---|---|---|---|---|---|---|---|
| CT-01 | V.01 RN-1, RN-3 | Classe válida | Visitante abre "Ofertas públicas" | Nome, semestre, início, fim, professor responsável e número de inscritos | Colunas Oferta, Semestre, Período, Responsável e Inscritos | Passou | [v01-ct01](evidencias/v01-ct01-ofertas-publicas.jpg) |
| CT-02 | V.01 RN-2 | — | Mesma tela | Ordenada pelo semestre, decrescente | 2026/2, 2026/1, 2025/2, 2025/1, 2024/2 | Passou | [v01-ct01](evidencias/v01-ct01-ofertas-publicas.jpg) |
| CT-03 | U.01 RN-1, RN-3 | Classe válida | `lferreira` / `123456` | Vai para a tela do aluno | Redirecionado para `/aluno/ofertas` | Passou | [u01-ct03](evidencias/u01-ct03-login-aluno.jpg) |
| CT-04 | U.01 RN-2 | Classe inválida (senha errada) | `lferreira` / `errada` | Mensagem de erro, continua no login | "Nome de usuário ou senha inválidos." | Passou | [u01-ct04](evidencias/u01-ct04-senha-errada.jpg) |
| CT-05 | U.01 RN-2 | Classe inválida (usuário inexistente) | `naoexiste` / `123456` | Mensagem de erro sem dizer qual campo está errado | "Nome de usuário ou senha inválidos." | Passou | [u01-ct05](evidencias/u01-ct05-usuario-inexistente.jpg) |
| CT-06 | U.01 RN-1 | Classe inválida (vazio) | Usuário e senha vazios → "Entrar" | Envio bloqueado | O navegador bloqueou: "Preencha este campo." | Passou | [u01-ct06](evidencias/u01-ct06-campos-vazios.jpg) |
| CT-07 | U.01 RN-4 | Acúmulo de perfis | `aendo` (responsável e supervisor) | Acesso às duas áreas | Menu com "Supervisor" e "Responsável" | Passou | [u01-ct07](evidencias/u01-ct07-professor-acumulo.jpg) |
| CT-08 | AL.01 RN-1 | Classe válida | `lferreira` em "Minhas ofertas" | Nome, semestre, início, fim, professor responsável e status da oferta | Mostra oferta, semestre, período e o status do aluno. Faltam o professor responsável e o status da oferta | **Falhou** | [al01-ct08](evidencias/al01-ct08-minhas-ofertas.jpg) |
| CT-09 | AL.02 RN-1, RN-2, RN-4 | Classe válida | Todos os campos, supervisor da lista e PDF de 2 KB | Status "plano enviado" | "Plano enviado", com o plano nos detalhes e a mudança no histórico | Passou | [al02-ct09](evidencias/al02-ct09-plano-enviado.jpg) |
| CT-10 | AL.02 PC-4 | Pré-condição | Com o plano já enviado, abrir `/plano` pela URL e enviar de novo | Envio recusado | "Ação indisponível: o status atual é "Plano enviado"." | Passou | [al02-ct10](evidencias/al02-ct10-reenvio-pela-url.jpg) |
| CT-11 | AL.02 RN-1 | Classe inválida (vazio) | Formulário vazio → "Enviar plano" | Envio bloqueado | O navegador bloqueou: "Preencha este campo." | Passou | [al02-ct11](evidencias/al02-ct11-campos-vazios.jpg) |
| CT-12 | AL.02 RN-3 | Classe inválida (não é PDF) | Arquivo `.txt` | Envio recusado | "O arquivo deve estar no formato PDF." | Passou | [al02-ct12](evidencias/al02-ct12-nao-pdf.jpg) |
| CT-13 | AL.02 RN-3 | Valor-limite (0 bytes) | PDF vazio | Envio recusado | "O arquivo é obrigatório." | Passou | [al02-ct13](evidencias/al02-ct13-pdf-vazio.jpg) |
| CT-14 | AL.02 RN-3 | Valor-limite válido (abaixo de 5 MB) | PDF de 5 MB − 100 KB | Envio aceito | "Plano enviado" | Passou | [al02-ct14](evidencias/al02-ct14-quase-5mb.jpg) |
| CT-15 | AL.02 RN-3 | Valor-limite válido (exatamente 5 MB) | PDF de 5.242.880 bytes | Envio aceito ("no máximo 5mb") | Envio recusado com "Erro 413" | **Falhou** | [al02-ct15](evidencias/al02-ct15-exatamente-5mb.jpg) |
| CT-16 | AL.02 RN-3 e RNG-2 | Valor-limite inválido (acima de 5 MB) | PDF de 5 MB + 1 KB | Envio recusado com uma mensagem clara | Envio recusado, mas a mensagem é só "Erro 413" | **Falhou** | [al02-ct16](evidencias/al02-ct16-acima-5mb.jpg) |
| CT-17 | AL.03 RN-1, RN-4 | Classe válida | Todos os campos, carga horária 60 e PDF | Status "documentação enviada" e os botões de envio somem | "Documentação enviada", sem botões de envio | Passou | [al03-ct17](evidencias/al03-ct17-documentacao-enviada.jpg) |
| CT-18 | AL.03 RN-1 | Valor-limite inválido (carga 0) | Carga horária 0 | Envio bloqueado | O navegador bloqueou: "O valor deve ser maior ou igual a 1." | Passou | [al03-ct18](evidencias/al03-ct18-carga-zero.jpg) |
| CT-19 | AL.04 PC-4 | Pré-condição | Aluno com status "não enviado" | Sem o botão de enviar relatório | Só os botões de plano e documentação | Passou | [al04-ct19](evidencias/al04-ct19-sem-botao-relatorio.jpg) |
| CT-20 | AL.04 RN-1 (0 a 100%) | Valor-limite inferior inválido | Frequência -1 | Envio bloqueado | "O valor deve ser maior ou igual a 0." | Passou | [al04-ct20](evidencias/al04-ct20-frequencia-menos-1.jpg) |
| CT-21 | AL.04 RN-1 (0 a 100%) | Valor-limite superior inválido | Frequência 101 | Envio bloqueado | "O valor deve ser menor ou igual a 100." | Passou | [al04-ct21](evidencias/al04-ct21-frequencia-101.jpg) |
| CT-22 | AL.04 RN-1, RN-4 | Valor-limite superior válido | Frequência 100 e PDF | Status "relatório enviado" | "Relatório enviado" | Passou | [al04-ct22](evidencias/al04-ct22-frequencia-100.jpg) |
| CT-23 | AL.04 RN-1, RN-4 | Valor-limite inferior válido | Frequência 0 e PDF | Status "relatório enviado" | "Relatório enviado" | Passou | [al04-ct23](evidencias/al04-ct23-frequencia-0.jpg) |
| CT-24 | RNG-1 | Acesso indevido | Aluno abre `/secretaria/ofertas` | Acesso negado | Levado para a página inicial, sem ver os dados | Passou | [acesso-ct24](evidencias/acesso-ct24-aluno-na-secretaria.jpg) |
| CT-25 | RNG-1 | Acesso indevido | Aluno abre `/admin/usuarios` | Acesso negado | Levado para a página inicial, sem ver os dados | Passou | [acesso-ct25](evidencias/acesso-ct25-aluno-no-admin.jpg) |
| CT-26 | RNG-1 | Acesso indevido | `msouza` abre a URL da inscrição de outro aluno | Acesso negado | "Esta inscrição não pertence ao aluno logado." | Passou | [acesso-ct26](evidencias/acesso-ct26-inscricao-de-outro-aluno.jpg) |
| CT-27 | RNG-1 e V.01 RN-3 | Acesso indevido | Visitante abre `/aluno/ofertas` | Pede login | Redirecionado para `/login` | Passou | [acesso-ct27](evidencias/acesso-ct27-sem-login.jpg) |
| CT-28 | RNG-4 | Oferta concluída | `lferreira` abre "Processamento Digital de Imagens", já concluída | Só leitura, sem botões de envio | Sem botões de envio | Passou | [rng4-ct28](evidencias/rng4-ct28-oferta-concluida.jpg) |
| CT-29 | RNG-4 | Oferta concluída | Mesma oferta, digitando `/plano` na URL | Nenhum formulário de envio | O formulário "Enviar plano de trabalho" abre com o botão de envio | **Falhou** | [rng4-ct29](evidencias/rng4-ct29-formulario-pela-url.jpg) |

## Resumo

- **29 casos:** 25 passaram e 4 falharam.
- **Falhas registradas como bugs:**
  - CT-08: a tela do aluno não mostra o professor responsável nem o status da oferta — [#73](https://github.com/gustavobragaia/pescd-system/issues/73);
  - CT-15: PDF de exatamente 5 MB é recusado — [#74](https://github.com/gustavobragaia/pescd-system/issues/74);
  - CT-16: arquivo acima de 5 MB mostra só "Erro 413" — [#75](https://github.com/gustavobragaia/pescd-system/issues/75);
  - CT-29: formulários de envio abrem pela URL numa oferta concluída — [#76](https://github.com/gustavobragaia/pescd-system/issues/76).

## Observações

- As datas das ofertas aparecem um dia antes nas telas do aluno (por exemplo, 09/03/2025 para uma oferta que começa em 10/03/2025). Isso já está registrado na [#54](https://github.com/gustavobragaia/pescd-system/issues/54).
- O CT-15 e o CT-16 têm a mesma causa: o `application.yml` limita o `max-request-size` em 5MB, e esse limite vale para a requisição inteira (arquivo mais os campos do formulário). A requisição é barrada antes de chegar ao `StudentOfferService`, que tem a mensagem certa.
- No CT-10, o formulário também abre pela URL, mas o backend recusa o envio pela pré-condição de status. No CT-29 o envio também seria recusado, porque o aluno já está concluído, mas a RNG-4 pede que a opção nem apareça.
- No CT-24 e no CT-25, o acesso é negado sem nenhuma mensagem: o aluno só é levado para a página inicial (o mesmo que o Lucas observou no CT-17 do `ps.md`).
- A validação da frequência e da carga horária é feita pelo navegador (`min` e `max` do campo). O backend também valida (`@Min`/`@Max` no `ReportForm` e `@Positive` no `DocumentationForm`).

## Evidências das falhas

**CT-08 — "Minhas ofertas"** (`lferreira`). Sem as colunas de professor responsável e de status da oferta.

![CT-08](evidencias/al01-ct08-minhas-ofertas.jpg)

**CT-15 — PDF de exatamente 5 MB.** O envio é recusado com "Erro 413".

![CT-15](evidencias/al02-ct15-exatamente-5mb.jpg)

**CT-16 — PDF acima de 5 MB.** A mensagem não diz o que aconteceu.

![CT-16](evidencias/al02-ct16-acima-5mb.jpg)

**CT-29 — oferta concluída, formulário aberto pela URL.**

![CT-29](evidencias/rng4-ct29-formulario-pela-url.jpg)
