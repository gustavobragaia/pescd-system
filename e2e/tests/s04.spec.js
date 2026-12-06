import { test, expect } from '../fixtures/test.js';
import { OfferCreatePage } from '../pages/OfferCreatePage.js';
import { SecretaryOfferDetailsPage } from '../pages/SecretaryOfferDetailsPage.js';
import { ResponsavelCloseOfferPage } from '../pages/ResponsavelCloseOfferPage.js';
import { newOffer } from '../fixtures/offers.js';

test('S.04 - secretário encerra a oferta depois do professor responsável', async ({ page, loginAs }) => {
  const offer = newOffer();
  await loginAs('secretario');
  const createPage = new OfferCreatePage(page);
  await createPage.goto();
  await createPage.create(offer);
  const details = new SecretaryOfferDetailsPage(page);
  await expect(details.title).toHaveText(offer.name);
  const offerId = page.url().split('/').pop();
  await expect(details.closeOfferButton).toBeHidden();
  await details.logout();

  await loginAs('ccomin');
  const closePage = new ResponsavelCloseOfferPage(page);
  await closePage.goto(offerId);
  await closePage.close('Oferta sem alunos inscritos.');
  await page.waitForURL('/professor/responsavel');
  await closePage.logout();

  await loginAs('secretario');
  await details.goto(offerId);
  await expect(details.offerSummary).toContainText('Aguardando encerramento do secretário');
  const confirmation = await details.closeOffer();

  expect(confirmation).toContain('os créditos serão atribuídos aos alunos');
  await expect(details.successMessage).toHaveText('Oferta encerrada com sucesso.');
  await expect(details.offerSummary).toContainText('Concluída');
  await expect(details.closeOfferButton).toBeHidden();
});
