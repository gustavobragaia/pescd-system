import { StudentFormPage } from './StudentFormPage.js';

// AL.03 - envio da documentação de aulas ministradas.
export class DocumentationFormPage extends StudentFormPage {
  constructor(page) {
    super(page);
    this.heading = page.getByRole('heading', { name: 'Enviar documentação' });
    this.submitButton = page.getByRole('button', { name: 'Enviar documentação' });
  }

  async submit({ institution, name, course, hours, file }) {
    await this.field('Instituição').fill(institution);
    await this.field('Nome da disciplina').fill(name);
    await this.field('Curso da disciplina').fill(course);
    await this.field('Carga horária').fill(String(hours));
    await this.attach(file);
    await this.submitButton.click();
  }
}
