import { defineConfig, devices } from '@playwright/test';

export default defineConfig({
  testDir: './tests',

  // Tests do not depend on each other, so they can run at the same time.
  fullyParallel: true,

  // On CI: fail if someone left test.only in the code, and retry a failed test once.
  forbidOnly: !!process.env.CI,
  retries: process.env.CI ? 1 : 0,

  // "list" prints results in the terminal, "html" creates a report (npm run report).
  reporter: [['list'], ['html', { open: 'never' }]],

  use: {
    // Lets tests write page.goto('/') instead of the full address.
    baseURL: 'https://www.saucedemo.com',

    // saucedemo marks elements with data-test, not Playwright's default data-testid.
    testIdAttribute: 'data-test',

    // Evidence for bug reports, kept only when a test fails.
    screenshot: 'only-on-failure',
    trace: 'retain-on-failure',
  },

  projects: [
    { name: 'chromium', use: { ...devices['Desktop Chrome'] } },
  ],
});
