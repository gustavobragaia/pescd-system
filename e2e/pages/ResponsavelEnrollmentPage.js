import { BasePage } from './BasePage.js';

export class ResponsavelEnrollmentPage extends BasePage {
  constructor(page) {
    super(page);
  }

  async concludeReport({ parecer, frequencia, nota }) {
    const card = this.page.locator('.card').filter({ hasText: 'Parecer do responsável (PR.01' });
    await card.locator('textarea').fill(parecer);
    await card.locator('input[type="number"]').fill(String(frequencia));
    await card.locator('select').selectOption(nota);
    await card.getByRole('button', { name: '✓ Concluir relatório' }).click();
  }

  async analyzeDocumentation({ parecer, frequencia, nota }) {
    const card = this.page.locator('.card').filter({ hasText: 'Parecer do responsável (PR.02' });
    await card.locator('textarea').fill(parecer);
    await card.locator('input[type="number"]').fill(String(frequencia));
    await card.locator('select').selectOption(nota);
    await card.getByRole('button', { name: '✓ Concluir análise' }).click();
  }
}
