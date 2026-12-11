import { test, expect } from '../fixtures/test.js';

test('PR.02 - professor responsável analisa a documentação de um aluno', async ({ page, loginAs, responsavelDashboardPage, responsavelEnrollmentPage }) => {
  await loginAs('mnaldi');
  await responsavelDashboardPage.goto();

  await expect(page).toHaveURL('/professor/responsavel');
  await expect(responsavelDashboardPage.heading).toBeVisible();

  const joaoRow = responsavelDashboardPage.rowFor('João Lima');
  const action = joaoRow.getByRole('link', { name: 'Analisar documentação' });

  if (await action.count()) {
    await action.click();

    await expect(page).toHaveURL(/\/professor\/responsavel\/ofertas\/[^/]+\/alunos\/[^/]+/);
    await expect(page.getByRole('heading', { name: 'João Lima', exact: true })).toBeVisible();

    await responsavelEnrollmentPage.analyzeDocumentation({
      parecer: 'Documentação analisada e aprovada pelo professor responsável.',
      frequencia: 92,
      nota: 'B',
    });

    await expect(page.getByText('Documentação analisada e aprovada.', { exact: true })).toBeVisible();
    await expect(page.getByRole('button', { name: '✓ Concluir análise' })).toHaveCount(0);
  } else {
    await expect(joaoRow).toContainText('Concluído pelo responsável');
  }
});
