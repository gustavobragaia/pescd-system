import { BasePage } from './BasePage.js';

export class SecretaryStudentDetailsPage extends BasePage {
  constructor(page) {
    super(page);
    this.studentInfo = page.locator('dl');
    this.historyHeading = page.getByRole('heading', { name: 'Histórico de status' });
  }
}
