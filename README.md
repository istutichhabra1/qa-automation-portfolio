# QA Automation Portfolio

Selenium + Java + TestNG framework, built in public. Tests run against [saucedemo.com](https://www.saucedemo.com).

## Tech stack
Java 17 · Selenium 4 · TestNG · Maven

## How to run
```bash
mvn clean test
```
Requires Java 17+, Maven and Chrome. Selenium Manager downloads the browser driver automatically.

## Roadmap
- [x] Maven + Selenium + TestNG setup, smoke test
- [x] Test plan and test cases (login, cart): [docs/test-plan.md](docs/test-plan.md)
- [ ] Page Object Model + login/cart tests
- [ ] Data-driven tests, screenshots on failure, HTML report
- [ ] REST Assured API tests + Postman collection
- [ ] SQL validation tests
- [ ] GitHub Actions CI
- [ ] JMeter load test, axe accessibility scan
