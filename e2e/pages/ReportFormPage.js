import { StudentFormPage } from './StudentFormPage.js';

// AL.04 - envio do relatório final.
export class ReportFormPage extends StudentFormPage {
  constructor(page) {
    super(page);
    this.heading = page.getByRole('heading', { name: 'Enviar relatório final' });
    this.approvedPlanCard = page.getByRole('heading', { name: 'Plano de trabalho aprovado' });
    this.submitButton = page.getByRole('button', { name: 'Enviar relatório' });
  }

  async submit({ frequency, file }) {
    await this.field('Frequência').fill(String(frequency));
    await this.attach(file);
    await this.submitButton.click();
  }
}
