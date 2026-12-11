import { test, expect } from '../fixtures/test.js';
import { PublicOffersPage } from '../pages/PublicOffersPage.js';

test('V.01 - visitante vê a lista de ofertas sem fazer login', async ({ page }) => {
  const offers = new PublicOffersPage(page);

  await offers.goto();

  await expect(offers.heading).toBeVisible();
  await expect(offers.columnHeaders).toHaveText(['Oferta', 'Semestre', 'Período', 'Responsável', 'Inscritos']);
  await expect(offers.offerRow('Algoritmo e Estrutura de Dados I')).toContainText('2026/1');
  await expect(offers.offerRow('Algoritmo e Estrutura de Dados I')).toContainText('Alexandre Levada');
});

test('V.01 - ofertas ordenadas pelo semestre de forma decrescente', async ({ page }) => {
  const offers = new PublicOffersPage(page);

  await offers.goto();
  await expect(offers.offerRow('Desenvolvimento Web I')).toBeVisible();

  const semesters = await offers.semesterCells.allTextContents();
  expect(semesters).toEqual([...semesters].sort().reverse());
});
