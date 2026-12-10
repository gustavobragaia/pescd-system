# Testes manuais — Administrador e Professor Responsável (AD.01, PR.01, PR.02, PR.03 e PR.04)

Sessão executada em 09/12/2026 por Anderson.

## Ambiente

- Interface React executada em `http://localhost:5173`.
- Backend Spring em `http://localhost:8082`, PostgreSQL e SeaweedFS do `docker-compose.yml`.
- Dados do `DataInitializer`:
  - `admin` / `admin123`;
  - `aendo` / `123456`, responsável pela oferta Desenvolvimento Web I;
  - `mnaldi` / `123456`, responsável pela oferta Aprendizado de Máquina I;
  - `ccomin` / `123456`, responsável pela oferta Processamento Digital de Imagens.

## Critérios usados

- **Classes de equivalência:** entradas válidas e inválidas em cadastro, senha, parecer, frequência e busca de alunos.
- **Análise de valor-limite:** frequência na faixa de 0 a 100%, testando -1 e 101 como inválidos; AD.01 testa senha com 5 caracteres abaixo do mínimo de 6.
- **Pré-condição de status:** PR.01 exige relatório aprovado pelo supervisor, PR.02 exige documentação enviada e PR.03 exige que todos os alunos estejam concluídos pelo responsável.
- **Controle de acesso:** o administrador não pode bloquear, desbloquear ou remover a própria conta; o responsável acessa somente suas ofertas.
- **Estado já alterado:** os testes reconhecem estados concluídos ou encerramentos já solicitados em execuções anteriores.

## Casos

Cada caso possui uma evidência na seção [Evidências](#evidências).

| ID | Story / regra | Critério | Entrada | Resultado esperado | Resultado obtido | Situação | Evidência |
|---|---|---|---|---|---|---|---|
| CT-01 | AD.01 PC-1, RN-1 | Classe válida | Login como `admin` e abrir a tela Usuários em React | Exibir a tabela de usuários e o formulário de cadastro | Painel React exibido com usuários e formulário | Passou | [ad01-ct01](evidencias/ad01-ct01-novo-usuario.jpg) |
| CT-02 | AD.01 RN-1, RN-2 | Classe válida | Criar usuário professor com dados únicos e senha de 6 caracteres | Criar o usuário e exibi-lo como ativo | Usuário temporário criado e listado | Passou | [ad01-ct02](evidencias/ad01-ct01-novo-usuario.jpg) |
| CT-03 | AD.01 RN-4 | Classe inválida — e-mail duplicado | Usar `admin@pescd.com` em um novo usuário | Recusar o cadastro e informar e-mail duplicado | Cadastro recusado com mensagem clara | Passou | [ad01-ct03](evidencias/ad01-ct02-email-existe.jpg) |
| CT-04 | AD.01 RN-1 | Valor-limite — senha curta | Informar senha com 5 caracteres | Recusar o cadastro por senha menor que 6 caracteres | Validação recusou a senha curta | Passou | [ad01-ct04](evidencias/ad01-ct03-senha-curta.jpg) |
| CT-05 | AD.01 RN-5 | Classe válida | Bloquear e desbloquear um usuário temporário | A situação muda para Bloqueado e depois para Ativo | Estados exibidos corretamente na tabela | Passou | [ad01-ct05](evidencias/ad01-ct05-bloquear-usuario.jpg) |
| CT-06 | AD.01 RN-3 | Classe válida | Remover o usuário temporário criado | Usuário desaparece da tabela | Usuário removido e mensagem exibida | Passou | [ad01-ct06](evidencias/ad01-ct04-remover-usuario.jpg) |
| CT-07 | PR.01 PC-1, PC-2 | Pré-condição válida | Login como `aendo` e abrir o painel responsável | Exibir a oferta e a ação Concluir relatório no status correto | Oferta Desenvolvimento Web I exibida | Passou | [pr01-ct07](evidencias/pr01-ct09-aprovar.jpg) |
| CT-08 | PR.01 RN-3 | Classe inválida — parecer vazio | Abrir conclusão do relatório e tentar enviar sem parecer | Impedir o envio por parecer obrigatório | Campo obrigatório impede o envio vazio | Passou | [pr01-ct08](evidencias/pr01-ct05-aprovar-vazio.jpg) |
| CT-09 | PR.01 RN-3 | Valor-limite inferior inválido | Informar frequência -1 | Recusar valor menor que 0 | Campo bloqueia a frequência inválida | Passou | [pr01-ct09](evidencias/pr01-ct06-frequencia-1.jpg) |
| CT-10 | PR.01 RN-3 | Valor-limite superior inválido | Informar frequência 101 | Recusar valor maior que 100 | Campo bloqueia a frequência inválida | Passou | [pr01-ct10](evidencias/pr01-ct07-frequencia-101.jpg) |
| CT-11 | PR.01 RN-3 | Comparação com requisito — rótulos e ações | Verificar Aprovar Relatório e Cancelar | Deve haver os botões Aprovar Relatório e Cancelar | Interface usa Concluir relatório e não mostra Cancelar | **Falhou** | [pr01-ct08](evidencias/pr01-ct11-sem-cancelar.jpg) |
| CT-12 | PR.01 RN-4 | Classe válida | Preencher parecer, frequência e nota e concluir | Alterar status para concluído pelo responsável | Estado concluído exibido após a ação | Passou | [pr01-ct12](evidencias/pr01-ct09-aprovar.jpg) |
| CT-13 | PR.02 PC-1, PC-2 | Pré-condição válida | Login como `mnaldi` e abrir painel responsável | Exibir documentação enviada e ação de análise | Oferta Aprendizado de Máquina I exibida | Passou | [pr02-ct13](evidencias/pr02-ct10-minhas-ofertas.jpg) |
| CT-14 | PR.02 RN-3 | Valor-limite inferior inválido | Informar frequência -1 | Recusar valor menor que 0 | Campo bloqueia a frequência inválida | Passou | [pr02-ct14](evidencias/pr02-ct11-relatorio-1.jpg) |
| CT-15 | PR.02 RN-3 | Valor-limite superior inválido | Informar frequência 101 | Recusar valor maior que 100 | Campo bloqueia a frequência inválida | Passou | [pr02-ct15](evidencias/pr02-ct12-relatorio-101.jpg) |
| CT-16 | PR.02 RN-3 | Comparação com requisito — rótulos e ações | Verificar Finalizar e Cancelar | Deve haver os botões Finalizar e Cancelar | Interface usa Concluir análise e não mostra Cancelar | **Falhou** | [pr02-ct16](evidencias/pr02-ct13-relatorio-concluido.jpg) |
| CT-17 | PR.03 RN-3 | Comparação com requisito — rótulos e ações | Verificar Encerrar Oferta e Cancelar | Exibir Encerrar Oferta e Cancelar | Interface apresenta Encerrar oferta e não mostra Cancelar | **Falhou** | [pr03-ct17](evidencias/pr03-ct16-encerrar-oferta.jpg) |
| CT-18 | PR.03 RN-4 | Pré-condição válida | Solicitar encerramento após preencher lições aprendidas | Alterar oferta para aguardando encerramento do secretário | Estado pendente ou já solicitado exibido corretamente conforme execução | Passou | [pr03-ct18](evidencias/pr03-ct17-encerramento-ja-existe.jpg) |
| CT-19 | PR.04 RN-1 | Busca válida | Informar `Lucas` no campo de busca | Exibir Lucas Ferreira e excluir Beatriz Costa | Resultado parcial encontrado corretamente | Passou | [pr04-ct19](evidencias/pr04-ct18-busca-existe.jpg) |
| CT-20 | PR.04 RN-1 | Busca inválida | Informar `NomeQueNaoExiste` | Não exibir alunos e informar ausência de resultados | Nenhum aluno exibido na tabela | Passou | [pr04-ct20](evidencias/pr04-ct19-busca-nao-existe.jpg) |


## Evidências

Os prints de cada caso, na ordem da tabela.

### AD.01

**CT-01 — painel de usuários.** A tela React lista os usuários e apresenta o formulário de criação.

![CT-01](evidencias/ad01-ct01-novo-usuario.jpg)

**CT-02 — usuário criado.** O usuário temporário aparece na tabela com perfil Professor e situação Ativa.

![CT-02](evidencias/ad01-ct01-novo-usuario.jpg)

**CT-03 — e-mail duplicado.** A interface apresenta a rejeição do e-mail já cadastrado.

![CT-03](evidencias/ad01-ct02-email-existe.jpg)

**CT-04 — senha curta.** A interface bloqueia a criação com senha menor que seis caracteres.

![CT-04](evidencias/ad01-ct03-senha-curta.jpg)

**CT-05 — bloquear e desbloquear.** O usuário muda da situação Ativo para Bloqueado e volta para Ativo.

![CT-05](evidencias/ad01-ct05-bloquear-usuario.jpg)

**CT-06 — usuário removido.** O usuário temporário desaparece da tabela após a confirmação.

![CT-06](evidencias/ad01-ct04-remover-usuario.jpg)

### PR.01

**CT-07 — painel responsável.** A tela do professor `aendo` lista a oferta Desenvolvimento Web I e o aluno elegível.

![CT-07](evidencias/pr01-ct09-aprovar.jpg)

**CT-08 — parecer vazio.** O navegador impede o envio sem preencher o parecer.

![CT-08](evidencias/pr01-ct05-aprovar-vazio.jpg)

**CT-09 — frequência -1.** O campo impede o valor abaixo do limite mínimo.

![CT-09](evidencias/pr01-ct06-frequencia-1.jpg)

**CT-10 — frequência 101.** O campo impede o valor acima do limite máximo.

![CT-10](evidencias/pr01-ct07-frequencia-101.jpg)

**CT-11 — Cancelar ausente.** A interface usa “Concluir relatório” e não possui o botão “Cancelar” exigido pelo requisito.

![CT-11](evidencias/pr01-ct08-sem-cancelar.jpg)

**CT-12 — relatório concluído.** Após conclusão, o status muda para Concluído pelo responsável.

![CT-12](evidencias/pr01-ct09-aprovar.jpg)

### PR.02

**CT-13 — painel responsável.** A tela do professor `mnaldi` apresenta a oferta Aprendizado de Máquina I e João Lima.

![CT-13](evidencias/pr02-ct10-minhas-ofertas.jpg)

**CT-14 — frequência -1.** O campo impede o valor abaixo do limite mínimo.

![CT-14](evidencias/pr02-ct11-relatorio-1.jpg)

**CT-15 — frequência 101.** O campo impede o valor acima do limite máximo.

![CT-15](evidencias/pr02-ct12-relatorio-101.jpg)

**CT-16 — Cancelar ausente.** A interface usa “Concluir análise” e não possui o botão “Cancelar” exigido pelo requisito.

![CT-16](evidencias/pr02-ct13-relatorio-concluido.jpg)

### PR.03

**CT-17 — Cancelar ausente.** O formulário usa “Encerrar oferta”, mas não apresenta o botão “Cancelar” exigido pelo requisito.

![CT-17](evidencias/pr03-ct16-encerrar-oferta.jpg)

**CT-18 — encerramento solicitado.** A oferta permanece aguardando encerramento do secretário ou já aparece como encerramento solicitado em execução repetida.

![CT-18](evidencias/pr03-ct17-encerramento-ja-existe.jpg)

### PR.04

**CT-19 — busca por aluno existente.** A busca por “Lucas” retorna Lucas Ferreira e exclui Beatriz Costa.

![CT-19](evidencias/pr04-ct18-busca-existe.jpg)

**CT-20 — busca sem correspondência.** A pesquisa por “NomeQueNaoExiste” não retorna nenhum aluno.

![CT-20](evidencias/pr04-ct19-busca-nao-existe.jpg)