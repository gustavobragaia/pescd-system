import { test, expect } from '../fixtures/test.js';
import { OfferCreatePage } from '../pages/OfferCreatePage.js';
import { SecretaryOfferDetailsPage } from '../pages/SecretaryOfferDetailsPage.js';
import { newOffer, newStudent } from '../fixtures/offers.js';

test.beforeEach(async ({ page, loginAs }) => {
  await loginAs('secretario');
  const createPage = new OfferCreatePage(page);
  await createPage.goto();
  await createPage.create(newOffer());
});

test('S.02 - secretário adiciona um aluno à oferta', async ({ page }) => {
  const details = new SecretaryOfferDetailsPage(page);
  const student = newStudent();

  await details.addStudent(student);

  await expect(details.successMessage).toHaveText('Aluno adicionado à oferta.');
  await expect(details.studentRow(student.email)).toContainText(student.fullName);
  await expect(details.studentRow(student.email)).toContainText('Não enviado');
});

test('S.02 - aluno já inscrito não é adicionado de novo', async ({ page }) => {
  const details = new SecretaryOfferDetailsPage(page);
  const student = newStudent();
  await details.addStudent(student);
  await expect(details.successMessage).toBeVisible();

  await details.addStudent(student);

  await expect(details.errorMessage).toHaveText('Este aluno já está inscrito nesta oferta.');
});

test('S.02 - secretário importa alunos por CSV', async ({ page }) => {
  const details = new SecretaryOfferDetailsPage(page);
  const student = newStudent();
  const csv = 'RA,NOME_COMPLETO,EMAIL\n'
    + `${student.ra},${student.fullName},${student.email}\n`
    + '800001,Marina Souza,marina.souza@estudante.ufscar.br\n';

  await details.importCsv(csv);

  await expect(details.successMessage).toHaveText('2 aluno(s) importado(s) do CSV.');
  await expect(details.studentRow(student.email)).toBeVisible();
  await expect(details.studentRow('marina.souza@estudante.ufscar.br')).toBeVisible();
});
