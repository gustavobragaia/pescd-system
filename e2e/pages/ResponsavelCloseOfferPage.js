import { BasePage } from './BasePage.js';

export class ResponsavelCloseOfferPage extends BasePage {
  constructor(page) {
    super(page);
    this.lessonsLearnedInput = this.page.getByRole('textbox');
    this.closeButton = this.page.getByRole('button', { name: 'Encerrar oferta' });
  }

  async closeOffer(lessonsLearned) {
    await this.lessonsLearnedInput.fill(lessonsLearned);
    await this.closeButton.click();
  }

  async goto(offerId) {
    await this.page.goto(`/professor/responsavel/ofertas/${offerId}/encerrar`);
  }

  async close(lessonsLearned) {
    await this.lessonsLearnedInput.fill(lessonsLearned);
    await this.closeButton.click();
  }
}
