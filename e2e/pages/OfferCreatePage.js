import { BasePage } from './BasePage.js';

export class OfferCreatePage extends BasePage {
  constructor(page) {
    super(page);
    this.nameInput = page.getByLabel('Nome (opcional)');
    this.semesterInput = page.getByLabel('Semestre *');
    this.startDateInput = page.getByLabel('Início *');
    this.endDateInput = page.getByLabel('Fim *');
    this.professorSelect = page.getByLabel('Professor responsável *');
    this.submitButton = page.getByRole('button', { name: 'Criar oferta' });
  }

  async goto() {
    await this.page.goto('/secretaria/ofertas/nova');
  }

  async create(offer) {
    await this.nameInput.fill(offer.name);
    await this.semesterInput.fill(offer.semester);
    await this.startDateInput.fill(offer.startDate);
    await this.endDateInput.fill(offer.endDate);
    await this.professorSelect.selectOption({ label: offer.professor });
    await this.submitButton.click();
  }
}
