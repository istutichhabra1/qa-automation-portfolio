# QA Automation Portfolio

[![UI tests](https://github.com/istutichhabra1/qa-automation-portfolio/actions/workflows/ci.yml/badge.svg)](https://github.com/istutichhabra1/qa-automation-portfolio/actions/workflows/ci.yml)

Selenium + Java + TestNG framework, built in public. Tests run against [saucedemo.com](https://www.saucedemo.com).

## Tech stack
Java 17 · Selenium 4 · TestNG · Maven · GitHub Actions

## How to run
```bash
mvn clean test                  # opens Chrome
mvn clean test -Dheadless=true  # runs without a visible browser
```
Requires Java 17+, Maven and Chrome. Selenium Manager downloads the browser driver automatically.

Every push to `main` also runs the suite in headless Chrome on GitHub Actions (see the **Actions** tab). The TestNG report and any failure screenshots are uploaded as a build artifact.

## Project structure
```
src/test/java/com/istuti/qa/
├── base/BaseTest.java            # starts and quits Chrome for every test
├── pages/                        # Page Object Model
│   ├── BasePage.java             # explicit waits and shared helpers
│   ├── LoginPage.java
│   ├── InventoryPage.java        # Products page
│   └── CartPage.java
├── tests/
│   ├── SmokeTest.java
│   ├── LoginTest.java            # TC-L01 to TC-L12, data-driven negative cases
│   └── CartTest.java             # TC-C01 to TC-C08
└── utils/ScreenshotListener.java # saves a screenshot when a test fails
```
Test case IDs match [docs/test-plan.md](docs/test-plan.md).

## Playwright login tests (TypeScript)
[playwright](playwright) has 5 login tests for the same demo site: valid login, wrong password and three empty-field cases. The negative cases are rows in one list, and a loop creates one test per row. On failure, Playwright saves a screenshot and a trace. The case IDs match the Selenium tests, so you can compare the two tools.
```bash
cd playwright
npm install
npx playwright install chromium
npm test
```

## API tests with Postman
[api-tests/postman](api-tests/postman) has a Postman collection for the public demo API JSONPlaceholder: 10 requests covering GET, POST, PUT, PATCH, DELETE and two negative cases. It uses variables, request chaining and a JSON schema check. Import it into Postman, or run it from the terminal with Newman:
```bash
npx newman run api-tests/postman/jsonplaceholder.postman_collection.json
```

## SQL data checks
[sql/data-checks.sql](sql/data-checks.sql) creates a small sample shop database with mistakes planted in it, then finds them with 9 checks: duplicate emails, missing fields, orders without a customer, wrong statuses, bad quantities, totals that do not add up, missing payments and wrong dates. Each check returns only the bad rows, so no rows means it passed. The last query shows all 9 as a PASS/FAIL table. Every query has a comment with the expected result. Run on SQLite:
```bash
sqlite3 -header -column :memory: ".read sql/data-checks.sql"
```

## Bug report template
[docs/bug-report-template.md](docs/bug-report-template.md) has a bug report template to copy, and the same template filled in for BUG-01, a deliberate defect in the demo site's cart. It also explains severity and priority with examples, compares weak and better titles, and ends with a checklist to use before you submit.

## SDET interview questions
[docs/sdet-interview-questions.md](docs/sdet-interview-questions.md) has 40 questions with short model answers: Java, Selenium, TestNG, Playwright, API testing, SQL, Git and CI, framework design, testing fundamentals and scenarios. Answers are collapsed, so you can try each question before you check it. Some answers link to the code in this repo.

## Known issue
`CartTest.problemUserCanAddEveryProduct` (TC-C08) checks BUG-01, a deliberate defect in the demo site: `problem_user` cannot add 3 of the 6 products. It is expected to fail, so it sits in the `known-bugs` group and is excluded from the default run. To see it fail on purpose, remove the `<exclude name="known-bugs"/>` line from `testng.xml`.

## Roadmap
- [x] Maven + Selenium + TestNG setup, smoke test
- [x] Test plan and test cases (login, cart): [docs/test-plan.md](docs/test-plan.md)
- [x] Page Object Model + login/cart tests
- [x] Data-driven tests, screenshots on failure, TestNG report
- [x] GitHub Actions CI (headless Chrome)
- [x] Postman collection for a public API: [api-tests/postman](api-tests/postman)
- [x] Bug report template with a filled example: [docs/bug-report-template.md](docs/bug-report-template.md)
- [x] Playwright login tests in TypeScript: [playwright](playwright)
- [ ] REST Assured API tests
- [x] SQL data checks on a sample database: [sql/data-checks.sql](sql/data-checks.sql)
- [ ] JMeter load test, axe accessibility scan
