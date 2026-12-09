import { BasePage } from './BasePage.js';

export class ResponsavelCloseOfferPage extends BasePage {
  constructor(page) {
    super(page);
  }

  async closeOffer(lessonsLearned) {
    await this.page.locator('textarea').fill(lessonsLearned);
    await this.page.getByRole('button', { name: 'Encerrar oferta' }).click();
  }
}
