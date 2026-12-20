# Playwright login tests (TypeScript)

Five login tests for the demo shop [saucedemo.com](https://www.saucedemo.com), written with Playwright Test. Test case IDs match [docs/test-plan.md](../docs/test-plan.md). The Selenium + Java tests in this repo cover the same cases, so you can compare the two tools.

## What is tested
| ID | Case | Expected result |
| --- | --- | --- |
| TC-L01 | Valid login | Products page opens with 6 items |
| TC-L03 | Empty username | "Epic sadface: Username is required" |
| TC-L04 | Empty password | "Epic sadface: Password is required" |
| TC-L05 | Both fields empty | "Epic sadface: Username is required" (username is checked first) |
| TC-L06 | Wrong password | "Epic sadface: Username and password do not match any user in this service" |

The four negative tests also check that the user stays on the login page.

## How to run
Needs Node.js 20 or newer.
```bash
cd playwright
npm install
npx playwright install chromium   # downloads the browser, first time only
npm test                          # runs without a visible browser
npm run test:headed               # shows the browser
npm run report                    # opens the HTML report
```

## How it works
- **`playwright.config.ts`** holds the settings shared by all tests: the site address (`baseURL`), the browser, the reports, and a screenshot and trace for failed tests.
- **`testIdAttribute: 'data-test'`** makes `getByTestId('error')` find `data-test="error"`, because saucedemo uses `data-test` instead of Playwright's default `data-testid`.
- **`beforeEach`** opens the login page before every test. Each test also gets a fresh browser context, so a login in one test cannot affect another.
- **Data-driven tests:** the four negative cases share the same steps, so they are rows in one list and a loop creates one test per row. To add a case, add a row.
- **No fixed waits:** `await expect(...)` keeps checking until the condition is true or the 5-second default timeout ends.
- **The password is in the code** only because it is a public demo password printed on the login page. In a real project it would come from an environment variable or a CI secret.
