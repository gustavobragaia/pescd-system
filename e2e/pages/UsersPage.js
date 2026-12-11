import { BasePage } from './BasePage.js';

export class UsersPage extends BasePage {
  constructor(page) {
    super(page);
    this.heading = page.getByRole('heading', { name: 'Usuários', exact: true });
    this.formCard = page.locator('.form-row > .card').nth(1);
  }

  async goto() {
    await this.page.goto('/admin/usuarios');
  }

  async createUser({ fullName, email, username, password, role }) {
    const inputs = this.formCard.locator('input');
    await inputs.nth(0).fill(fullName);
    await inputs.nth(1).fill(email);
    await inputs.nth(2).fill(username);
    await inputs.nth(3).fill(password);
    await this.formCard.locator('select').selectOption(role);
    await this.formCard.getByRole('button', { name: 'Criar' }).click();
  }

  rowFor(username) {
    return this.page.getByRole('row').filter({ hasText: username });
  }

  async editRow(username, fullName) {
    const row = this.rowFor(username);
    await row.getByRole('button', { name: 'Editar' }).click();
    await this.rowFor(username).getByRole('button', { name: 'Editar' }).click();
    await this.formCard.locator('input').nth(0).fill(fullName);
    await this.formCard.getByRole('button', { name: 'Salvar' }).click();
  }

  async blockRow(username) {
    await this.rowFor(username).getByRole('button', { name: 'Bloquear' }).click();
  }

  async unblockRow(username) {
    await this.rowFor(username).getByRole('button', { name: 'Desbloquear' }).click();
  }

  async removeRow(username) {
    this.page.once('dialog', (dialog) => dialog.accept());
    await this.rowFor(username).getByRole('button', { name: 'Remover' }).click();
  }
}
