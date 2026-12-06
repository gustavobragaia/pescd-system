import { BasePage } from './BasePage.js';

export class SecretaryOffersPage extends BasePage {
  async goto() {
    await this.page.goto('/secretaria/ofertas');
  }

  offerRow(name) {
    return this.page.getByRole('row').filter({ hasText: name });
  }

  offerStatus(name) {
    return this.offerRow(name).getByRole('cell').nth(3);
  }

  async openDetails(name) {
    await this.offerRow(name).getByRole('link', { name: 'Detalhes' }).click();
  }
}
