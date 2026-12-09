import { test, expect } from '../fixtures/test.js';

test('PR.04 - professor responsável acompanha uma oferta e busca alunos', async ({ page, loginAs, responsavelDashboardPage, responsavelOfferDetailsPage }) => {
  await loginAs('ccomin');
  await responsavelDashboardPage.goto();

  await expect(page).toHaveURL('/professor/responsavel');
  await expect(responsavelDashboardPage.heading).toBeVisible();

  await responsavelDashboardPage.openOfferDetails('Processamento Digital de Imagens');

  await expect(page).toHaveURL(/\/professor\/responsavel\/ofertas\/[^/]+$/);
  await expect(page.getByRole('heading', { name: 'Processamento Digital de Imagens', exact: true })).toBeVisible();
  await expect(page.getByRole('heading', { name: 'Alunos inscritos', exact: true })).toBeVisible();

  await responsavelOfferDetailsPage.searchStudent('Lucas');

  await expect(page.getByRole('row').filter({ hasText: 'Lucas Ferreira' })).toBeVisible();
  await expect(page.getByRole('row').filter({ hasText: 'Beatriz Costa' })).toHaveCount(0);
});
