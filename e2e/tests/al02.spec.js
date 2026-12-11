import { test, expect } from '../fixtures/test.js';
import { PDF, NOT_PDF } from '../fixtures/api.js';
import { StudentEnrollmentsPage } from '../pages/StudentEnrollmentsPage.js';
import { StudentEnrollmentPage } from '../pages/StudentEnrollmentPage.js';
import { WorkPlanFormPage } from '../pages/WorkPlanFormPage.js';

const plan = {
  code: '1001',
  name: 'Algoritmos e Estruturas de Dados',
  course: 'Ciência da Computação',
  supervisor: 'Alexandre Levada',
};

test.beforeEach(async ({ page, enrolledStudent }) => {
  await new StudentEnrollmentsPage(page).open(enrolledStudent.offerName);
  await new StudentEnrollmentPage(page).sendWorkPlanLink.click();
});

test('AL.02 - aluno envia o plano de trabalho e o status vira "Plano enviado"', async ({ page }) => {
  const form = new WorkPlanFormPage(page);
  const details = new StudentEnrollmentPage(page);

  await form.submit({ ...plan, file: PDF });

  await expect(details.status).toHaveText('Plano enviado');
  await expect(details.fileCard('Plano de trabalho').getByRole('button', { name: 'Abrir PDF' })).toBeVisible();
  await expect(details.sendWorkPlanLink).toBeHidden();
  await expect(details.statusHistory().filter({ hasText: 'Plano de trabalho enviado' })).toHaveCount(1);
});

test('AL.02 - plano com arquivo que não é PDF é recusado', async ({ page }) => {
  const form = new WorkPlanFormPage(page);

  await form.submit({ ...plan, file: NOT_PDF });

  await expect(form.errorMessage).toHaveText('O arquivo deve estar no formato PDF.');
  await expect(form.heading).toBeVisible();
});
