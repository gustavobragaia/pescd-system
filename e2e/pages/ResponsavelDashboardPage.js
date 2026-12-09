import { BasePage } from './BasePage.js';

export class ResponsavelDashboardPage extends BasePage {
  constructor(page) {
    super(page);
    this.heading = page.getByRole('heading', { name: 'Professor responsável', exact: true });
  }

  async goto() {
    await this.page.goto('/professor/responsavel');
  }

  rowFor(studentName) {
    return this.page.getByRole('row').filter({ hasText: studentName });
  }

  async openStudentAction(studentName, actionName) {
    await this.rowFor(studentName).getByRole('link', { name: actionName }).click();
  }

  async openOfferDetails(offerName) {
    const card = this.page.locator('.card').filter({ hasText: offerName });
    await card.getByRole('link', { name: 'Ver oferta' }).click();
  }

  async openCloseOffer(offerName) {
    const card = this.page.locator('.card').filter({ hasText: offerName });
    await card.getByRole('link', { name: 'Encerrar oferta' }).click();
  }
}
