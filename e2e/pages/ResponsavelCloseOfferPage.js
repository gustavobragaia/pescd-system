import { BasePage } from './BasePage.js';

export class ResponsavelCloseOfferPage extends BasePage {
  constructor(page) {
    super(page);
    this.lessonsLearnedInput = page.getByRole('textbox');
    this.closeButton = page.getByRole('button', { name: 'Encerrar oferta' });
  }

  async goto(offerId) {
    await this.page.goto(`/professor/responsavel/ofertas/${offerId}/encerrar`);
  }

  async close(lessonsLearned) {
    await this.lessonsLearnedInput.fill(lessonsLearned);
    await this.closeButton.click();
  }
}
