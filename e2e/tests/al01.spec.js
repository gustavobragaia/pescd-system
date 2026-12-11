import { test, expect } from '../fixtures/test.js';
import { StudentEnrollmentsPage } from '../pages/StudentEnrollmentsPage.js';
import { StudentEnrollmentPage } from '../pages/StudentEnrollmentPage.js';

test('AL.01 - aluno vê a oferta em que está inscrito e abre os detalhes', async ({ page, enrolledStudent }) => {
  const enrollments = new StudentEnrollmentsPage(page);
  const details = new StudentEnrollmentPage(page);

  await expect(enrollments.heading).toBeVisible();
  const row = enrollments.row(enrolledStudent.offerName);
  await expect(row).toContainText(enrolledStudent.semester);
  await expect(row).toContainText('Não enviado');

  await enrollments.open(enrolledStudent.offerName);

  await expect(details.heading(enrolledStudent.offerName)).toBeVisible();
  await expect(details.status).toHaveText('Não enviado');
  await expect(details.sendWorkPlanLink).toBeVisible();
  await expect(details.sendDocumentationLink).toBeVisible();
});
