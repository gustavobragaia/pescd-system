import { BasePage } from './BasePage.js';

// Base dos formulários de envio do aluno. Os rótulos das telas não estão
// ligados aos campos (sem htmlFor), então o campo é achado pelo grupo do rótulo.
export class StudentFormPage extends BasePage {
  field(label) {
    return this.page.locator('.form-group').filter({ hasText: label }).locator('input, select');
  }

  async attach(path) {
    await this.field('Arquivo (PDF)').setInputFiles(path);
  }
}
