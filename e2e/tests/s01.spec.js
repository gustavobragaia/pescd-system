import { test, expect } from '../fixtures/test.js';
import { SecretaryOffersPage } from '../pages/SecretaryOffersPage.js';
import { OfferCreatePage } from '../pages/OfferCreatePage.js';
import { SecretaryOfferDetailsPage } from '../pages/SecretaryOfferDetailsPage.js';
import { newOffer } from '../fixtures/offers.js';

test.beforeEach(async ({ loginAs }) => {
  await loginAs('secretario');
});

test('S.01 - secretário cria uma oferta', async ({ page }) => {
  const offer = newOffer();
  const createPage = new OfferCreatePage(page);
  await createPage.goto();

  await createPage.create(offer);

  const details = new SecretaryOfferDetailsPage(page);
  await expect(details.title).toHaveText(offer.name);
  await expect(details.offerSummary).toContainText('Em andamento');
  await expect(details.offerSummary).toContainText('César Comin');

  const list = new SecretaryOffersPage(page);
  await list.goto();
  await expect(list.offerRow(offer.name)).toBeVisible();
});

test('S.01 - oferta sem nome recebe o nome a partir do semestre', async ({ page }) => {
  const offer = newOffer();
  offer.name = '';
  offer.semester = '2031/1';
  const createPage = new OfferCreatePage(page);
  await createPage.goto();

  await createPage.create(offer);

  await expect(new SecretaryOfferDetailsPage(page).title).toHaveText('Oferta PESCD 2031/1');
});

test('S.01 - data de fim antes da data de início é recusada', async ({ page }) => {
  const offer = newOffer();
  offer.startDate = '2026-08-10';
  offer.endDate = '2026-08-09';
  const createPage = new OfferCreatePage(page);
  await createPage.goto();

  await createPage.create(offer);

  await expect(createPage.errorMessage).toHaveText('A data de fim deve ser depois da data de início.');
  await expect(page).toHaveURL('/secretaria/ofertas/nova');
});
