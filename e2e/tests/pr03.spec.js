import { test, expect } from '../fixtures/test.js';

test('PR.03 - professor responsável solicita o encerramento de uma oferta', async ({ page, loginAs, responsavelDashboardPage, responsavelCloseOfferPage }) => {
  await loginAs('ccomin');
  await responsavelDashboardPage.goto();

  await expect(page).toHaveURL('/professor/responsavel');
  await expect(responsavelDashboardPage.heading).toBeVisible();

  await responsavelDashboardPage.openCloseOffer('Processamento Digital de Imagens');

  await expect(page).toHaveURL(/\/professor\/responsavel\/ofertas\/[^/]+\/encerrar/);
  await expect(page.getByRole('heading', { name: 'Encerrar oferta', exact: true })).toBeVisible();

  const waitingStatus = page.locator('dl.detail-grid').getByText('Aguardando encerramento do secretário', { exact: true });

  if (await waitingStatus.count()) {
    await expect(waitingStatus).toBeVisible();
  } else {
    await responsavelCloseOfferPage.closeOffer('A oferta foi concluída pelos alunos com acompanhamento adequado.');
    await expect(page).toHaveURL('/professor/responsavel');
  }
});
