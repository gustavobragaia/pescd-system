import { BasePage } from './BasePage.js';

// AL.01 - lista "Minhas ofertas" do aluno.
export class StudentEnrollmentsPage extends BasePage {
  constructor(page) {
    super(page);
    this.heading = page.getByRole('heading', { name: 'Minhas ofertas' });
  }

  async goto() {
    await this.page.goto('/aluno/ofertas');
  }

  row(offerName) {
    return this.page.getByRole('row').filter({ hasText: offerName });
  }

  async open(offerName) {
    await this.row(offerName).getByRole('link', { name: 'Abrir' }).click();
  }
}
