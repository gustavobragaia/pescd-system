import { test as base, expect } from '@playwright/test';
import { LoginPage } from '../pages/LoginPage.js';
import { UsersPage } from '../pages/UsersPage.js';
import { ResponsavelDashboardPage } from '../pages/ResponsavelDashboardPage.js';
import { ResponsavelEnrollmentPage } from '../pages/ResponsavelEnrollmentPage.js';
import { ResponsavelCloseOfferPage } from '../pages/ResponsavelCloseOfferPage.js';
import { ResponsavelOfferDetailsPage } from '../pages/ResponsavelOfferDetailsPage.js';
import { USERS } from './users.js';
import { createOfferWithNewStudent } from './api.js';

export const test = base.extend({
  loginPage: async ({ page }, use) => {
    await use(new LoginPage(page));
  },

  usersPage: async ({ page }, use) => {
    await use(new UsersPage(page));
  },

  responsavelDashboardPage: async ({ page }, use) => {
    await use(new ResponsavelDashboardPage(page));
  },

  responsavelEnrollmentPage: async ({ page }, use) => {
    await use(new ResponsavelEnrollmentPage(page));
  },

  responsavelCloseOfferPage: async ({ page }, use) => {
    await use(new ResponsavelCloseOfferPage(page));
  },

  responsavelOfferDetailsPage: async ({ page }, use) => {
    await use(new ResponsavelOfferDetailsPage(page));
  },

  loginAs: async ({ page, loginPage }, use) => {
    await use(async (username) => {
      const user = USERS[username];
      if (!user) {
        throw new Error(`Usuário ${username} não está em fixtures/users.js`);
      }
      await loginPage.goto();
      await loginPage.login(username, user.password);
      await page.waitForURL(user.home);
    });
  },

  // Aluno novo inscrito numa oferta em andamento, já logado na tela dele.
  enrolledStudent: async ({ page, loginPage }, use) => {
    const data = await createOfferWithNewStudent();
    await loginPage.goto();
    await loginPage.login(data.username, data.password);
    await page.waitForURL('/aluno/ofertas');
    await use(data);
  },
});

export { expect };
