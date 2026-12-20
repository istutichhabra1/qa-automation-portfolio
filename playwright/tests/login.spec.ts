import { test, expect, type Page } from '@playwright/test';

// Public demo password, printed on the saucedemo login page. Never commit a real one.
const PASSWORD = 'secret_sauce';

async function login(page: Page, username: string, password: string) {
  await page.getByPlaceholder('Username').fill(username);
  await page.getByPlaceholder('Password').fill(password);
  await page.getByRole('button', { name: 'Login' }).click();
}

// Test case IDs match docs/test-plan.md.
test.describe('Login', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('/');
  });

  test('TC-L01: valid user lands on the Products page', async ({ page }) => {
    await login(page, 'standard_user', PASSWORD);

    await expect(page).toHaveURL(/\/inventory\.html$/);
    await expect(page.getByTestId('title')).toHaveText('Products');
    await expect(page.getByTestId('inventory-item')).toHaveCount(6);
  });

  // Same steps, different data: one test is created for each row.
  const invalidLogins = [
    {
      name: 'TC-L03: empty username',
      username: '',
      password: PASSWORD,
      error: 'Epic sadface: Username is required',
    },
    {
      name: 'TC-L04: empty password',
      username: 'standard_user',
      password: '',
      error: 'Epic sadface: Password is required',
    },
    {
      name: 'TC-L05: both fields empty',
      username: '',
      password: '',
      error: 'Epic sadface: Username is required',
    },
    {
      name: 'TC-L06: wrong password',
      username: 'standard_user',
      password: 'wrong123',
      error: 'Epic sadface: Username and password do not match any user in this service',
    },
  ];

  for (const { name, username, password, error } of invalidLogins) {
    test(`${name} shows an error`, async ({ page }) => {
      await login(page, username, password);

      await expect(page.getByTestId('error')).toHaveText(error);
      // The user must still be on the login page.
      await expect(page).not.toHaveURL(/inventory/);
      await expect(page.getByRole('button', { name: 'Login' })).toBeVisible();
    });
  }
});
