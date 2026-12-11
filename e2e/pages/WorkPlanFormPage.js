import { StudentFormPage } from './StudentFormPage.js';

// AL.02 - envio do plano de trabalho.
export class WorkPlanFormPage extends StudentFormPage {
  constructor(page) {
    super(page);
    this.heading = page.getByRole('heading', { name: 'Enviar plano de trabalho' });
    this.submitButton = page.getByRole('button', { name: 'Enviar plano' });
  }

  async fill({ code, name, course, supervisor, file }) {
    await this.field('Código da disciplina').fill(code);
    await this.field('Nome da disciplina').fill(name);
    await this.field('Curso da disciplina').fill(course);
    await this.field('Professor supervisor').selectOption({ label: supervisor });
    await this.attach(file);
  }

  async submit(data) {
    await this.fill(data);
    await this.submitButton.click();
  }
}
