import { test, expect } from '../fixtures/test.js';
import { SecretaryOffersPage } from '../pages/SecretaryOffersPage.js';
import { OfferCreatePage } from '../pages/OfferCreatePage.js';
import { SecretaryOfferDetailsPage } from '../pages/SecretaryOfferDetailsPage.js';
import { SecretaryStudentDetailsPage } from '../pages/SecretaryStudentDetailsPage.js';
import { newOffer, newStudent } from '../fixtures/offers.js';

test.beforeEach(async ({ loginAs }) => {
  await loginAs('secretario');
});

test('S.03 - secretário vê as ofertas e os alunos inscritos com o status', async ({ page }) => {
  const list = new SecretaryOffersPage(page);
  await list.goto();
  await expect(list.offerStatus('Algoritmo e Estrutura de Dados I')).not.toBeEmpty();

  await list.openDetails('Algoritmo e Estrutura de Dados I');

  const details = new SecretaryOfferDetailsPage(page);
  await expect(details.title).toHaveText('Algoritmo e Estrutura de Dados I');
  await expect(details.studentRow('marina.souza@estudante.ufscar.br')).toContainText('Marina Souza');
});

test('S.03 - oferta sem alunos mostra mensagem', async ({ page }) => {
  const createPage = new OfferCreatePage(page);
  await createPage.goto();

  await createPage.create(newOffer());

  await expect(new SecretaryOfferDetailsPage(page).noStudentsMessage).toBeVisible();
});

test('S.03 - ver detalhes mostra os dados do aluno e o histórico de status', async ({ page }) => {
  const student = newStudent();
  const createPage = new OfferCreatePage(page);
  await createPage.goto();
  await createPage.create(newOffer());
  const details = new SecretaryOfferDetailsPage(page);
  await details.addStudent(student);

  await details.openStudentDetails(student.email);

  const studentDetails = new SecretaryStudentDetailsPage(page);
  await expect(studentDetails.studentInfo).toContainText(student.fullName);
  await expect(studentDetails.studentInfo).toContainText('Não enviado');
  await expect(studentDetails.historyHeading).toBeVisible();
});
