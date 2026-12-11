import { test, expect } from '../fixtures/test.js';

test('AD.01 - administrador gerencia o cadastro de usuários', async ({ page, loginAs, loginPage, usersPage }) => {
  await loginAs('admin');

  await expect(page).toHaveURL('/admin/usuarios');
  await expect(usersPage.heading).toBeVisible();

  const unique = Date.now();
  const username = `teste_e2e_${unique}`;
  const email = `${username}@pescd.test`;

  await usersPage.createUser({
    fullName: 'Usuário E2E',
    email,
    username,
    password: 'senha123',
    role: 'PROFESSOR',
  });

  await expect(page.getByText('Usuário criado.', { exact: true })).toBeVisible();
  await expect(usersPage.rowFor(username)).toBeVisible();

  await usersPage.editRow(username, 'Usuário E2E Atualizado');
  await expect(page.getByText('Usuário atualizado.', { exact: true })).toBeVisible();
  await expect(usersPage.rowFor(username)).toContainText('Usuário E2E Atualizado');

  await usersPage.blockRow(username);
  await expect(page.getByText('Usuário bloqueado.', { exact: true })).toBeVisible();
  await expect(usersPage.rowFor(username)).toContainText('Bloqueado');

  await usersPage.logout();
  await expect(page).toHaveURL(/\/login/);
  await loginPage.login(username, 'senha123');
  await expect(loginPage.errorMessage).toContainText('Usuário bloqueado. Procure o administrador.');
  await expect(page).toHaveURL(/\/login/);

  await loginAs('admin');

  await usersPage.unblockRow(username);
  await expect(page.getByText('Usuário desbloqueado.', { exact: true })).toBeVisible();
  await expect(usersPage.rowFor(username)).toContainText('Ativo');

  await usersPage.removeRow(username);
  await expect(page.getByText('Usuário removido.', { exact: true })).toBeVisible();
  await expect(usersPage.rowFor(username)).toHaveCount(0);
});
