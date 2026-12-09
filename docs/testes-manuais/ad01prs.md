# Testes manuais — Administrador e Professor Responsável (AD.01, PR.01, PR.02, PR.03 e PR.04)

Sessão executada em 09/12/2026 por Anderson.

## Ambiente

- Backend em `http://localhost:8082` e front-end em `http://localhost:5173`.
- PostgreSQL e SeaweedFS do `docker-compose.yml` em execução.
- Dados do `DataInitializer`:
  - `admin` / `admin123`;
  - `aendo` / `123456`, responsável pela oferta Desenvolvimento Web I;
  - `mnaldi` / `123456`, responsável pela oferta Aprendizado de Máquina I;
  - `ccomin` / `123456`, responsável pela oferta Processamento Digital de Imagens.
- Evidências disponíveis em `docs/testes-manuais/evidencias/`.


## Critérios usados

- **Classe de equivalência:** identificação de entradas válidas e inválidas para cada campo ou operação, incluindo perfis autorizados e não autorizados.
- **Análise de valor-limite:** aplicada à frequência em PR.01 e PR.02, considerando os limites de 0 a 100. Os valores -1 e 101 representam entradas inválidas, enquanto 0 e 100 representam os limites válidos.
- **Pré-condição de estado:** PR.01 exige relatório aprovado pelo supervisor; PR.02 exige documentação enviada; PR.03 exige que todos os alunos estejam no estado concluído pelo responsável.
- **Controle de acesso:** verifica se o administrador não pode bloquear, desbloquear ou remover a própria conta e se o responsável acessa apenas ofertas vinculadas a ele.

## Casos de teste

| ID | Story / regra | Critério | Entrada | Resultado esperado | Resultado obtido | Situação | Evidência |
|---|---|---|---|---|---|---|---|
| CT-01 | AD.01 RN-1, RN-2 | Classe de equivalência válida — dados únicos | Criar usuário professor informando nome, e-mail, nome de usuário e senha únicos, respeitando as validações dos campos. | Criar o usuário e exibi-lo na tabela. | Usuário criado com sucesso e exibido na listagem. | Passou | [ad01-ct01](evidencias/ad01-ct01-novo-usuario.jpg) |
| CT-02 | AD.01 RN-4 | Classe de equivalência inválida — e-mail duplicado | Criar usuário utilizando `admin@pescd.com`, e-mail já cadastrado. | Recusar o cadastro e informar que o e-mail já está em uso. | Cadastro recusado. | Passou | [ad01-ct02](evidencias/ad01-ct02-email-existe.jpg) |
| CT-03 | AD.01 RN-1 | Análise de valor-limite — senha abaixo do mínimo | Criar usuário informando uma senha de 5 caracteres. | Recusar a senha por possuir menos de 6 caracteres. | Validação impediu o cadastro com a senha curta. | Passou | [ad01-ct03](evidencias/ad01-ct03-senha-curta.jpg) |
| CT-04 | AD.01 RN-2, RN-3 | Classe de equivalência válida — remoção | Remover um usuário temporário previamente criado. | Remover o usuário e retirá-lo da listagem, apresentando uma mensagem de confirmação. | Usuário removido da tabela e mensagem exibida. | Passou | [ad01-ct04](evidencias/ad01-ct04-remover-usuario.jpg) |
| CT-05 | PR.01 RN-3 | Classe de equivalência inválida — parecer vazio | Abrir a conclusão do relatório e tentar enviar sem preencher o parecer obrigatório. | Impedir o envio e informar que o parecer é obrigatório. | Campo obrigatório impede o envio sem preenchimento. | Passou | [pr01-ct05](evidencias/pr01-ct05-aprovar-vazio.png) |
| CT-06 | PR.01 RN-3 | Análise de valor-limite — frequência abaixo do mínimo | Informar frequência igual a -1. | Recusar o valor por estar abaixo do limite mínimo de 0. | Navegador bloqueia o valor abaixo do limite mínimo. | Passou | [pr01-ct06](evidencias/pr01-ct06-frequencia-1.png) |
| CT-07 | PR.01 RN-3 | Análise de valor-limite — frequência acima do máximo | Informar frequência igual a 101. | Recusar o valor por ultrapassar o limite máximo de 100. | Navegador bloqueia o valor acima do limite máximo. | Passou | [pr01-ct07](evidencias/pr01-ct07-frequencia-101.jpg) |
| CT-08 | PR.01 RN-3 | Comparação com o requisito — rótulos e ações | Abrir o formulário de conclusão do relatório e verificar a presença dos botões Aprovar Relatório e Cancelar. | Exibir os botões Aprovar Relatório e Cancelar, conforme especificado no requisito. | A interface exibe Concluir relatório e não apresenta o botão Cancelar. | **Falhou** | [pr01-ct08](evidencias/pr01-ct08-sem-cancelar.jpg) |
| CT-09 | PR.01 RN-4 | Classe de equivalência válida — Aprovação do relatório | Preencher o parecer, a frequência e a nota e concluir o relatório. | Alterar o estado para aprovado pelo responsável. | Estado aprovado pelo responsável exibido em nova execução. | Passou | [pr01-ct09](evidencias/pr01-ct09-aprovar.jpg) |
| CT-10 | PR.02 PC-1, PC-2 | Pré-condição válida — documentação enviada | Entrar como `mnaldi` e acessar o painel do responsável. | Exibir as ofertas vinculadas ao responsável e permitir a análise da documentação quando estiver no estado exigido. | Oferta Aprendizado de Máquina I e aluno João Lima exibidos. | Passou | [pr02-ct10](evidencias/pr02-ct10-minhas-ofertas.png) |
| CT-11 | PR.02 RN-3 | Análise de valor-limite — frequência abaixo do mínimo | Informar frequência igual a -1. | Recusar o valor por estar abaixo do limite mínimo de 0. | Navegador bloqueia o valor abaixo do limite mínimo. | Passou | [pr02-ct11](evidencias/pr02-ct11-relatorio-1.jpg) |
| CT-12 | PR.02 RN-3 | Análise de valor-limite — frequência acima do máximo | Informar frequência igual a 101. | Recusar o valor por ultrapassar o limite máximo de 100. | Navegador bloqueia o valor acima do limite máximo. | Passou | [pr02-ct12](evidencias/pr02-ct12-relatorio-101.png) |
| CT-13 | PR.02 RN-4 | Classe de equivalência válida — conclusão da análise | Preencher o parecer, a frequência e a nota e concluir a análise da documentação. | Alterar o estado para concluído pelo responsável e registrar a data e hora da conclusão. | Estado concluído pelo responsável exibido em nova execução. | Passou | [pr02-ct13](evidencias/pr02-ct13-relatorio-concluido.png) |
| CT-14 | PR.03 RN-3 | Classe de equivalência inválida — lições aprendidas vazias | Abrir o formulário de encerramento e tentar solicitar o encerramento sem preencher as lições aprendidas. | Impedir o encerramento e informar que o preenchimento das lições aprendidas é obrigatório. | Formulário bloqueia a operação com o campo vazio. | Passou | [pr03-ct14](evidencias/pr03-ct15-campo-vazio.png) |
| CT-15 | PR.03 RN-3 | Comparação com o requisito — rótulos e ações | Abrir o formulário de encerramento e verificar a presença dos botões Encerrar Oferta e Cancelar. | Exibir os botões Encerrar Oferta e Cancelar, conforme especificado no requisito. | A interface apresenta Encerrar oferta, mas não disponibiliza o botão Cancelar. | **Falhou** | [pr03-ct15](evidencias/pr03-ct16-encerrar-oferta.png) |
| CT-16 | PR.03 RNG-4 | Pré-condição de estado inválida — solicitação duplicada | Tentar solicitar novamente o encerramento de uma oferta que já está aguardando encerramento do secretário. | Impedir uma nova solicitação de encerramento enquanto a oferta estiver aguardando a aprovação do secretário. | Sistema mantém o estado aguardando encerramento do secretário, sem realizar uma nova solicitação. | Passou | [pr03-ct16](evidencias/pr03-ct17-encerramento-ja-existe.jpg) |
| CT-17 | PR.04 RN-1 | Classe de equivalência válida — busca parcial | Informar `Lucas` no campo de busca de alunos. | Exibir somente os alunos cujo nome corresponda ao termo pesquisado, incluindo Lucas Ferreira. | Resultado contém Lucas Ferreira e exclui Beatriz Costa. | Passou | [pr04-ct17](evidencias/pr04-ct18-busca-existe.jpg) |
| CT-18 | PR.04 RN-1 | Classe de equivalência inválida — busca sem correspondência | Informar `NomeQueNaoExiste` no campo de busca de alunos. | Não exibir alunos na tabela de resultados e informar que nenhum aluno foi encontrado. | Nenhum aluno exibido na tabela de resultados. | Passou | [pr04-ct18](evidencias/pr04-ct19-busca-nao-existe.jpg) |


## Evidências

Cada caso de teste possui uma captura de tela. A seção Evidências apresenta os registros organizados por requisito, com uma breve descrição do que deve ser observado em cada imagem.

### AD.01

**CT-01 — criação de usuário.** O formulário permite cadastrar um professor com dados únicos, e o novo usuário é exibido na listagem.

![CT-01](evidencias/ad01-ct01-novo-usuario.jpg)

**CT-02 — e-mail duplicado.** O sistema recusa o cadastro quando é informado um e-mail que já está registrado.

![CT-02](evidencias/ad01-ct02-email-existe.jpg)

**CT-03 — senha abaixo do mínimo.** A validação impede o cadastro de usuário com senha de apenas cinco caracteres.

![CT-03](evidencias/ad01-ct03-senha-curta.jpg)

**CT-04 — remoção de usuário.** O usuário temporário é removido da listagem e uma mensagem de confirmação é apresentada.

![CT-04](evidencias/ad01-ct04-remover-usuario.jpg)

### PR.01

**CT-05 — parecer obrigatório.** O formulário impede o envio da conclusão do relatório quando o campo de parecer está vazio.

![CT-05](evidencias/pr01-ct05-aprovar-vazio.png)

**CT-06 — frequência abaixo do mínimo.** O navegador bloqueia a entrada de frequência igual a -1, por estar abaixo do limite permitido.

![CT-06](evidencias/pr01-ct06-frequencia-1.png)

**CT-07 — frequência acima do máximo.** O navegador bloqueia a entrada de frequência igual a 101, por ultrapassar o limite permitido.

![CT-07](evidencias/pr01-ct07-frequencia-101.jpg)

**CT-08 — rótulos e ações do formulário.** A interface apresenta o botão “Concluir relatório” em vez de “Aprovar Relatório” e não disponibiliza o botão “Cancelar”, divergindo do requisito.

![CT-08](evidencias/pr01-ct08-sem-cancelar.jpg)

**CT-09 — aprovação do relatório.** Após o preenchimento do parecer, da frequência e da nota, o relatório passa para o estado aprovado pelo responsável”.

![CT-09](evidencias/pr01-ct09-aprovar.jpg)

### PR.02

**CT-10 — painel do responsável.** O painel exibe a oferta Aprendizado de Máquina I e o aluno João Lima para o responsável autenticado.

![CT-10](evidencias/pr02-ct10-minhas-ofertas.png)

**CT-11 — frequência abaixo do mínimo.** O navegador bloqueia a entrada de frequência igual a -1, por estar abaixo do limite permitido.

![CT-11](evidencias/pr02-ct11-relatorio-1.jpg)

**CT-12 — frequência acima do máximo.** O navegador bloqueia a entrada de frequência igual a 101, por ultrapassar o limite permitido.

![CT-12](evidencias/pr02-ct12-relatorio-101.png)

**CT-13 — conclusão da análise.** Após o preenchimento do parecer, da frequência e da nota, a análise da documentação passa para o estado “concluído pelo responsável”.

![CT-13](evidencias/pr02-ct13-relatorio-concluido.png)

### PR.03

**CT-14 — lições aprendidas obrigatórias.** O formulário impede a solicitação de encerramento quando o campo de lições aprendidas não está preenchido.

![CT-14](evidencias/pr03-ct15-campo-vazio.png)

**CT-15 — rótulos e ações do formulário.** A interface apresenta o botão “Encerrar oferta”, mas não disponibiliza o botão “Cancelar”, divergindo do requisito.

![CT-15](evidencias/pr03-ct16-encerrar-oferta.png)

**CT-16 — solicitação de encerramento duplicada.** O sistema mantém a oferta no estado “aguardando encerramento do secretário” e impede uma nova solicitação.

![CT-16](evidencias/pr03-ct17-encerramento-ja-existe.jpg)

### PR.04

**CT-17 — busca parcial de alunos.** A busca pelo termo “Lucas” retorna Lucas Ferreira e exclui alunos cujos nomes não correspondem ao termo pesquisado.

![CT-17](evidencias/pr04-ct18-busca-existe.jpg)

**CT-18 — busca sem correspondência.** A pesquisa por “NomeQueNaoExiste” não retorna alunos na tabela de resultados.

![CT-18](evidencias/pr04-ct19-busca-nao-existe.jpg)
