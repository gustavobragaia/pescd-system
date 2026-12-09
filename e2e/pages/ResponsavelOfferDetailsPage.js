import { BasePage } from './BasePage.js';

export class ResponsavelOfferDetailsPage extends BasePage {
  constructor(page) {
    super(page);
  }

  async searchStudent(name) {
    await this.page.getByPlaceholder('Buscar aluno pelo nome').fill(name);
    await this.page.getByRole('button', { name: 'Buscar' }).click();
  }
}
