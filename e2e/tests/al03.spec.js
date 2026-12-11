import { test, expect } from '../fixtures/test.js';
import { PDF } from '../fixtures/api.js';
import { StudentEnrollmentsPage } from '../pages/StudentEnrollmentsPage.js';
import { StudentEnrollmentPage } from '../pages/StudentEnrollmentPage.js';
import { DocumentationFormPage } from '../pages/DocumentationFormPage.js';

test('AL.03 - aluno envia a documentação e o status vira "Documentação enviada"', async ({ page, enrolledStudent }) => {
  const details = new StudentEnrollmentPage(page);
  const form = new DocumentationFormPage(page);
  await new StudentEnrollmentsPage(page).open(enrolledStudent.offerName);
  await details.sendDocumentationLink.click();

  await form.submit({
    institution: 'Universidade Federal de São Carlos',
    name: 'Cálculo 1',
    course: 'Engenharia Civil',
    hours: 60,
    file: PDF,
  });

  await expect(details.status).toHaveText('Documentação enviada');
  await expect(details.sendDocumentationLink).toBeHidden();
  await expect(details.sendWorkPlanLink).toBeHidden();
});
