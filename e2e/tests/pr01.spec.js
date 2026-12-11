import { test, expect } from '../fixtures/test.js';

test('PR.01 - professor responsável conclui o relatório de um aluno', async ({ page, loginAs, responsavelDashboardPage, responsavelEnrollmentPage }) => {
  await loginAs('aendo');
  await responsavelDashboardPage.goto();

  await expect(page).toHaveURL('/professor/responsavel');
  await expect(responsavelDashboardPage.heading).toBeVisible();

  const lucasRow = responsavelDashboardPage.rowFor('Lucas Ferreira');
  const action = lucasRow.getByRole('link', { name: 'Concluir relatório' });

  if (await action.count()) {
    await action.click();

    await expect(page).toHaveURL(/\/professor\/responsavel\/ofertas\/[^/]+\/alunos\/[^/]+/);
    await expect(page.getByRole('heading', { name: 'Lucas Ferreira', exact: true })).toBeVisible();

    await responsavelEnrollmentPage.concludeReport({
      parecer: 'Relatório concluído com base no estágio realizado.',
      frequencia: 95,
      nota: 'A',
    });

    await expect(page.getByText('Relatório concluído.', { exact: true })).toBeVisible();
    await expect(page.getByRole('button', { name: '✓ Concluir relatório' })).toHaveCount(0);
    await expect(page.getByText('Concluído pelo responsável', { exact: true }).first()).toBeVisible();
  } else {
    await responsavelDashboardPage.goto();
    await expect(page).toHaveURL('/professor/responsavel');
    await expect(responsavelDashboardPage.rowFor('Lucas Ferreira')).toContainText(/Concluído pelo responsável|Relatório aprovado pelo supervisor/);
  }
});
