import { BasePage } from './BasePage.js';

// Detalhes de uma inscrição do aluno, com as ações de envio (AL.02 a AL.04).
export class StudentEnrollmentPage extends BasePage {
  constructor(page) {
    super(page);
    this.status = page.locator('.badge').first();
    this.sendWorkPlanLink = page.getByRole('link', { name: 'Enviar plano (AL.02)' });
    this.sendDocumentationLink = page.getByRole('link', { name: 'Enviar documentação (AL.03)' });
    this.sendReportLink = page.getByRole('link', { name: 'Enviar relatório (AL.04)' });
  }

  heading(offerName) {
    return this.page.getByRole('heading', { name: offerName, level: 1 });
  }

  fileCard(title) {
    return this.page.locator('.card').filter({ has: this.page.getByRole('heading', { name: title, exact: true }) });
  }

  statusHistory() {
    return this.page.locator('.card').filter({ hasText: 'Histórico de status' }).getByRole('row');
  }
}
