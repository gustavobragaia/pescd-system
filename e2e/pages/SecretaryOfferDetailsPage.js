import { BasePage } from './BasePage.js';

export class SecretaryOfferDetailsPage extends BasePage {
  constructor(page) {
    super(page);
    this.title = page.getByRole('heading', { level: 1 });
    this.offerSummary = page.locator('.card').first();
    this.noStudentsMessage = page.getByText('Nenhum aluno inscrito ainda.');
    this.closeOfferButton = page.getByRole('button', { name: 'Encerrar oferta' });

    this.fullNameInput = page.getByLabel('Nome completo');
    this.emailInput = page.getByLabel('E-mail', { exact: true });
    this.raInput = page.getByLabel('RA', { exact: true });
    this.addStudentButton = page.getByRole('button', { name: 'Adicionar' });

    this.csvInput = page.getByLabel('Arquivo CSV');
    this.importButton = page.getByRole('button', { name: 'Importar' });
  }

  async goto(offerId) {
    await this.page.goto(`/secretaria/ofertas/${offerId}`);
  }

  async closeOffer() {
    let confirmationMessage = '';
    let resolveDialogs;
    const dialogsDone = new Promise((resolve) => { resolveDialogs = resolve; });

    this.page.once('dialog', async (firstDialog) => {
      await firstDialog.accept();

      this.page.once('dialog', async (secondDialog) => {
        confirmationMessage = secondDialog.message();
        await secondDialog.accept();
        resolveDialogs();
      });
    });

    await this.closeOfferButton.click({ force: true, noWaitAfter: true });
    await dialogsDone;
    return confirmationMessage;
  }

  studentRow(email) {
    return this.page.getByRole('row').filter({ hasText: email });
  }

  async addStudent(student) {
    await this.fullNameInput.fill(student.fullName);
    await this.emailInput.fill(student.email);
    await this.raInput.fill(student.ra);
    await this.addStudentButton.click();
  }

  async importCsv(content) {
    await this.csvInput.setInputFiles({
      name: 'alunos.csv',
      mimeType: 'text/csv',
      buffer: Buffer.from(content),
    });
    await this.importButton.click();
  }

  async openStudentDetails(email) {
    await this.studentRow(email).getByRole('link', { name: 'Ver detalhes' }).click();
  }
}
