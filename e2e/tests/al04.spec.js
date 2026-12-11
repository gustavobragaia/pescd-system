import { test, expect } from '../fixtures/test.js';
import { PDF, approveWorkPlan } from '../fixtures/api.js';
import { StudentEnrollmentsPage } from '../pages/StudentEnrollmentsPage.js';
import { StudentEnrollmentPage } from '../pages/StudentEnrollmentPage.js';
import { ReportFormPage } from '../pages/ReportFormPage.js';

test('AL.04 - aluno com plano aprovado envia o relatório final', async ({ page, enrolledStudent }) => {
  await approveWorkPlan(enrolledStudent);
  const enrollments = new StudentEnrollmentsPage(page);
  const details = new StudentEnrollmentPage(page);
  const form = new ReportFormPage(page);

  await enrollments.goto();
  await enrollments.open(enrolledStudent.offerName);
  await expect(details.status).toHaveText('Plano aprovado');
  await details.sendReportLink.click();
  await expect(form.approvedPlanCard).toBeVisible();

  await form.submit({ frequency: 85, file: PDF });

  await expect(details.status).toHaveText('Relatório enviado');
  await expect(details.fileCard('Relatório final').getByRole('button', { name: 'Abrir PDF' })).toBeVisible();
});
