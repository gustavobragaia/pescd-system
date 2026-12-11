import { BasePage } from './BasePage.js';

export class PublicOffersPage extends BasePage {
  constructor(page) {
    super(page);
    this.heading = page.getByRole('heading', { name: 'Ofertas públicas' });
    this.columnHeaders = page.getByRole('columnheader');
    this.semesterCells = page.locator('tbody tr td:nth-child(2)');
  }

  async goto() {
    await this.page.goto('/ofertas');
  }

  offerRow(name) {
    return this.page.getByRole('row').filter({ hasText: name });
  }
}
