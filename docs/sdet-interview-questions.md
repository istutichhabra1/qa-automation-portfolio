# SDET Interview Questions

40 questions with short model answers, for people preparing for junior SDET and QA automation roles.

**How to use:** answer out loud first, then click the question to check yourself. If you cannot explain an answer with your own example, mark it and come back.

## Contents

- [1. Java and OOP](#1-java-and-oop)
- [2. Selenium WebDriver](#2-selenium-webdriver)
- [3. TestNG](#3-testng)
- [4. Playwright](#4-playwright)
- [5. API testing](#5-api-testing)
- [6. SQL](#6-sql)
- [7. Git and CI/CD](#7-git-and-cicd)
- [8. Framework design](#8-framework-design)
- [9. Testing fundamentals](#9-testing-fundamentals)
- [10. Scenario questions](#10-scenario-questions)

## 1. Java and OOP

<details>
<summary><b>Q1. What are the four OOP concepts, and where do they appear in a test framework?</b></summary>

- **Encapsulation:** a page class keeps its locators private and exposes actions such as `loginAs()`.
- **Inheritance:** test classes extend `BaseTest` to reuse browser setup.
- **Abstraction:** a test calls `addToCart()` without knowing the clicks and waits behind it.
- **Polymorphism:** `WebDriver driver = new ChromeDriver()` can also hold a `FirefoxDriver`.
</details>

<details>
<summary><b>Q2. What is the difference between <code>==</code> and <code>equals()</code>?</b></summary>

For objects, `==` checks whether both variables point to the same object. `equals()` checks whether the content is equal, if the class defines it that way, as `String` does.

```java
String a = new String("test");
String b = new String("test");
System.out.println(a == b);      // false
System.out.println(a.equals(b)); // true
```

In tests, always compare text with `equals()` or `Assert.assertEquals()`.
</details>

<details>
<summary><b>Q3. Interface or abstract class: what is the difference?</b></summary>

- A class can implement many **interfaces** but extend only one class.
- An **abstract class** can have constructors and normal fields. Interface fields are always constants.
- Interfaces can also have method bodies through `default` and `static` methods (Java 8 onwards).

`WebDriver` is an interface, implemented by each browser driver. A `BasePage` that holds a driver and shared waits fits an abstract class.
</details>

<details>
<summary><b>Q4. When would you use a List, a Set and a Map in testing?</b></summary>

- **List:** keeps order and allows duplicates. Example: checking that product prices are sorted.
- **Set:** no duplicates. Example: checking that all order IDs are unique.
- **Map:** key and value pairs. Example: column name and expected value for one table row.

A quick duplicate check: if `new HashSet<>(list).size()` is smaller than `list.size()`, there are duplicates.
</details>

<details>
<summary><b>Q5. Write a program to count how often each character appears in a string.</b></summary>

```java
static Map<Character, Integer> countChars(String text) {
    Map<Character, Integer> counts = new LinkedHashMap<>();
    for (char c : text.toCharArray()) {
        counts.merge(c, 1, Integer::sum);
    }
    return counts;
}
```

`"hello"` gives `{h=1, e=1, l=2, o=1}`. It reads the string once, so time is O(n).

Test it with an empty string, one character, repeated characters, spaces, and upper and lower case. Ask whether `A` and `a` should count as the same.
</details>

## 2. Selenium WebDriver

<details>
<summary><b>Q6. What is the difference between implicit, explicit and fluent waits?</b></summary>

- **Implicit:** one global setting. The driver keeps looking for an element for up to that time.
- **Explicit:** `WebDriverWait` waits for one condition, such as an element being clickable.
- **Fluent:** an explicit wait where you also set the polling interval and ignored exceptions.

Prefer explicit waits. Do not mix implicit and explicit waits, because the total wait time becomes unpredictable. Avoid `Thread.sleep()`: it always waits the full time, and may still be too short.
</details>

<details>
<summary><b>Q7. How do you choose a locator?</b></summary>

1. A unique, stable `id` or a test attribute such as `data-test`.
2. `name`, or a short CSS selector.
3. XPath when you need to search by text or move from a child to a parent.

Avoid absolute XPath such as `/html/body/div[2]/div[1]`, because any layout change breaks it. If nothing stable exists, ask the developer to add a test attribute.
</details>

<details>
<summary><b>Q8. What causes StaleElementReferenceException, and how do you fix it?</b></summary>

You found an element, then the page refreshed or re-rendered that part, so your reference points to something that no longer exists.

Fix it by finding the element again after the page updates. Storing `By` locators instead of `WebElement` objects helps, because each action does a fresh lookup. You can also wait with `ExpectedConditions.refreshed(...)`.
</details>

<details>
<summary><b>Q9. What is the difference between <code>findElement</code> and <code>findElements</code>?</b></summary>

- `findElement` returns the first match, or throws `NoSuchElementException`.
- `findElements` returns a list of all matches, or an **empty list** if there are none.

To check that something is absent, use `findElements(locator).isEmpty()`. With an implicit wait set, this check waits the full time first.
</details>

<details>
<summary><b>Q10. How do you handle dropdowns, alerts, frames and new windows?</b></summary>

- **Dropdown:** use the `Select` class if it is a real `<select>` tag. Otherwise click it and choose the option like any other element.
- **Alert:** `driver.switchTo().alert()`, then `accept()` or `dismiss()`.
- **Frame:** `driver.switchTo().frame(...)`, and `defaultContent()` to come back.
- **New window:** save the current handle, wait for the second one, then `driver.switchTo().window(handle)`.
</details>

<details>
<summary><b>Q11. What is the difference between <code>driver.close()</code> and <code>driver.quit()</code>?</b></summary>

`close()` closes the current window only. `quit()` closes every window and ends the driver session.

Use `quit()` in the teardown method with `alwaysRun = true`. Otherwise failed setups can leave browser and driver processes running on the machine.
</details>

## 3. TestNG

<details>
<summary><b>Q12. In what order do the main TestNG annotations run?</b></summary>

`@BeforeSuite` → `@BeforeTest` → `@BeforeClass` → `@BeforeMethod` → `@Test` → `@AfterMethod` → `@AfterClass` → `@AfterTest` → `@AfterSuite`

The common trap: `@BeforeTest` runs once before a `<test>` tag in `testng.xml`, not before every test method. For that, use `@BeforeMethod`.
</details>

<details>
<summary><b>Q13. What is a DataProvider?</b></summary>

It runs the same test with different data. Each row becomes a separate result in the report.

```java
@DataProvider(name = "badLogins")
public Object[][] badLogins() {
    return new Object[][] {
        {"standard_user", "wrong_password"},
        {"", "secret_sauce"}
    };
}

@Test(dataProvider = "badLogins")
public void loginIsRejected(String user, String password) {
    // log in and check the error message
}
```

This repo uses one in [LoginTest](../src/test/java/com/istuti/qa/tests/LoginTest.java) for the negative login cases.
</details>

<details>
<summary><b>Q14. Hard assert or soft assert?</b></summary>

- **Hard assert** (`Assert`) stops the test at the first failure.
- **Soft assert** (`SoftAssert`) records failures and continues. They are reported only when you call `assertAll()`.

Use a hard assert when the next steps make no sense after a failure, such as a failed login. Use soft asserts for several independent checks on one page. Forgetting `assertAll()` makes a broken test pass.
</details>

<details>
<summary><b>Q15. How do you run TestNG tests in parallel, and what can go wrong?</b></summary>

Set `parallel="methods"` (or `classes`, `tests`) and `thread-count` in `testng.xml`.

The usual problem is a shared driver: two tests control the same browser. Give each thread its own driver with `ThreadLocal<WebDriver>`, and call `remove()` after quitting. Tests must also not share accounts or data, or depend on order.
</details>

## 4. Playwright

<details>
<summary><b>Q16. How is Playwright different from Selenium?</b></summary>

| | Playwright | Selenium |
|---|---|---|
| Waiting | Waits automatically before actions | You add waits yourself |
| Languages | TypeScript/JavaScript, Python, Java, .NET | Java, Python, C#, Ruby, JavaScript |
| Browsers | Chromium, Firefox and WebKit builds | Real browsers through their drivers |
| Test runner | Built in for TypeScript/JavaScript | Bring your own, such as TestNG |

Selenium has a longer history and is common in existing Java projects. Playwright is quicker to set up and has strong debugging tools. The right choice depends on the team's language, browsers and existing tests.
</details>

<details>
<summary><b>Q17. What is auto-waiting in Playwright?</b></summary>

Before an action such as `click()`, Playwright checks that the element is visible, stable, enabled and not covered by another element. It retries until that is true or the time runs out.

Assertions such as `await expect(locator).toBeVisible()` also retry. A plain `expect(await locator.isVisible()).toBe(true)` checks only once, so it can be flaky.
</details>

<details>
<summary><b>Q18. Which locators should you prefer in Playwright?</b></summary>

Start with what the user sees:

```ts
await page.getByLabel('Email').fill('user@example.com');
await page.getByRole('button', { name: 'Sign in' }).click();
```

Use `getByTestId()` when there is no clear role or label. Keep CSS and XPath for last, because they depend on page structure. If a locator matches more than one element, an action on it throws an error instead of guessing.
</details>

<details>
<summary><b>Q19. A Playwright test failed in CI. How do you find out why?</b></summary>

Open the **trace**. It shows every action with page snapshots, network calls and console messages.

```ts
// playwright.config.ts
import { defineConfig } from '@playwright/test';

export default defineConfig({
  retries: 1,
  use: { trace: 'on-first-retry', screenshot: 'only-on-failure' },
});
```

View it with `npx playwright show-trace trace.zip`. Then compare with local: screen size, slower machine, test data, environment URL.
</details>

## 5. API testing

<details>
<summary><b>Q20. What do you check in an API response?</b></summary>

1. Status code
2. Body: values, data types, required fields
3. Headers, such as `Content-Type`
4. Response time
5. The effect: after a `POST`, does a `GET` return the new record?

Then the negative cases: missing field, wrong type, invalid ID, no token, another user's token.
</details>

<details>
<summary><b>Q21. What is the difference between PUT, PATCH and POST?</b></summary>

- **POST** usually creates something. Sending it twice may create two records.
- **PUT** replaces the whole resource. Sending the same request twice leaves the same result, so it is idempotent.
- **PATCH** updates only the fields you send. It is not guaranteed to be idempotent.

A good test for `PATCH`: update one field and check that the others did not change.
</details>

<details>
<summary><b>Q22. Explain 200, 201, 204, 400, 401, 403, 404, 409 and 500.</b></summary>

| Code | Meaning |
|---|---|
| 200 | Success |
| 201 | Created |
| 204 | Success, no body |
| 400 | Bad request |
| 401 | Not authenticated: missing or invalid login |
| 403 | Logged in, but not allowed |
| 404 | Not found |
| 409 | Conflict, such as a duplicate |
| 500 | Server error |

A 500 for bad user input is usually a bug: the server should reject it with a 4xx code.
</details>

<details>
<summary><b>Q23. How do you write a test in Postman?</b></summary>

In the request's scripts tab, as a post-response script:

```js
pm.test("status is 200", () => {
  pm.response.to.have.status(200);
});

pm.test("user has an email", () => {
  const body = pm.response.json();
  pm.expect(body.email).to.be.a("string").and.include("@");
});
```

To chain requests, save a value with `pm.environment.set("token", body.token)` and use `{{token}}` in the next request.
</details>

<details>
<summary><b>Q24. Write a simple REST Assured test.</b></summary>

```java
@Test
public void getPostReturnsCorrectId() {
    given()
        .baseUri("https://jsonplaceholder.typicode.com")
        .pathParam("id", 1)
    .when()
        .get("/posts/{id}")
    .then()
        .statusCode(200)
        .body("id", equalTo(1))
        .body("title", not(emptyOrNullString()));
}
```

`given()` sets up the request, `when()` sends it, `then()` checks the response. It needs static imports from `io.restassured.RestAssured` and `org.hamcrest.Matchers`.
</details>

## 6. SQL

The examples use two tables: `users(id, name, email)` and `orders(id, user_id, amount, created_at)`.

<details>
<summary><b>Q25. How do you find duplicate emails?</b></summary>

```sql
SELECT email, COUNT(*) AS total
FROM users
GROUP BY email
HAVING COUNT(*) > 1;
```

`WHERE` filters rows before grouping. `HAVING` filters groups after it.
</details>

<details>
<summary><b>Q26. What is the difference between INNER JOIN and LEFT JOIN?</b></summary>

`INNER JOIN` returns only rows that match in both tables. `LEFT JOIN` returns every row from the left table, with `NULL` where there is no match.

Find users who never placed an order:

```sql
SELECT u.id, u.name
FROM users u
LEFT JOIN orders o ON o.user_id = u.id
WHERE o.id IS NULL;
```
</details>

<details>
<summary><b>Q27. How do you find the second highest order amount?</b></summary>

```sql
SELECT MAX(amount) AS second_highest
FROM orders
WHERE amount < (SELECT MAX(amount) FROM orders);
```

This handles ties for first place, and returns `NULL` if there is no second value. `DENSE_RANK()` is the better choice for "the Nth highest".
</details>

<details>
<summary><b>Q28. Why does <code>WHERE email = NULL</code> return nothing?</b></summary>

`NULL` means unknown, so comparing anything with it using `=` is never true. Use `IS NULL` or `IS NOT NULL`.

```sql
SELECT id, name FROM users WHERE email IS NULL;
```

Also remember that `COUNT(*)` counts all rows, while `COUNT(email)` skips the `NULL` ones. An empty string is usually different from `NULL`, so test both.
</details>

## 7. Git and CI/CD

<details>
<summary><b>Q29. What is the difference between <code>git fetch</code> and <code>git pull</code>?</b></summary>

`git fetch` downloads new commits but does not change your files. `git pull` fetches and then integrates them into your current branch, by merge or rebase.

Use `fetch` when you want to look at the changes first.
</details>

<details>
<summary><b>Q30. How do you resolve a merge conflict?</b></summary>

1. Run `git status` to see the conflicted files.
2. Open each file and find the `<<<<<<<`, `=======` and `>>>>>>>` markers.
3. Keep the right code, which may be parts of both. Ask the other author if you are unsure.
4. Remove the markers and run the tests.
5. `git add` the files and commit.

Small pull requests and pulling often make conflicts rarer.
</details>

<details>
<summary><b>Q31. Where do automated tests fit in a CI/CD pipeline?</b></summary>

- **On each pull request:** build, unit tests, fast API and smoke tests.
- **After merge or deploy to a test environment:** wider regression.
- **After production deploy:** a small, safe smoke test.

Fast tests go first, so people get feedback quickly. This repo runs its UI tests in headless Chrome on every push to `main` with [GitHub Actions](../.github/workflows/ci.yml).
</details>

## 8. Framework design

<details>
<summary><b>Q32. What is the Page Object Model, and why use it?</b></summary>

Each page or component gets a class that holds its locators and actions. Tests call those actions and do the checking.

When a locator changes, you fix it in one place instead of in every test. Tests also read like user steps.

Common mistakes: one huge class for a complex page, and putting test assertions inside page classes. See [LoginPage](../src/test/java/com/istuti/qa/pages/LoginPage.java) for an example.
</details>

<details>
<summary><b>Q33. What would you include in a UI automation framework?</b></summary>

- Driver setup and teardown
- Page objects
- Tests, kept short
- Test data, separate from test code
- Configuration for browser, URL and headless mode
- Reports, plus screenshots on failure
- A CI pipeline

Start small and add parts when there is a need. Be ready to explain why each part exists.
</details>

<details>
<summary><b>Q34. How do you decide what to automate?</b></summary>

**Automate:** tests you repeat often, critical flows such as login and payment, checks with many data sets, stable features.

**Keep manual:** exploratory testing, look and feel, features that change every week, one-time checks.

Ask: how often will it run, how costly is a missed bug, and how much work is it to maintain? Where possible, automate at API level before UI level, because it is faster and more stable.
</details>

## 9. Testing fundamentals

<details>
<summary><b>Q35. What is the difference between severity and priority?</b></summary>

**Severity** is how badly the bug affects the product. **Priority** is how soon it should be fixed.

- High severity, low priority: a crash in a rarely used old report.
- Low severity, high priority: the company name misspelled on the home page.
</details>

<details>
<summary><b>Q36. Smoke, sanity and regression testing: what is the difference?</b></summary>

- **Smoke:** a quick, wide check that the build is worth testing.
- **Sanity:** a narrow check that one fix or change works.
- **Regression:** a check that existing features still work after a change.

Teams use "smoke" and "sanity" differently, so confirm what your team means.
</details>

<details>
<summary><b>Q37. An age field accepts 18 to 60. Which values do you test?</b></summary>

- **Boundary values:** 17, 18, 19 and 59, 60, 61.
- **Equivalence classes:** one value below (10), one inside (35), one above (75).
- **Invalid input:** empty, letters, decimal, negative, spaces, very long number.

Boundaries matter because mistakes such as `>` instead of `>=` happen there.
</details>

## 10. Scenario questions

<details>
<summary><b>Q38. A test passes on your machine but fails in CI. What do you do?</b></summary>

1. Read the error, screenshot and logs before rerunning.
2. Compare environments: browser version, headless mode, screen size, time zone, base URL.
3. Check timing, because CI machines are often slower. Look for fixed sleeps and missing waits.
4. Check data and order: does it depend on another test or a shared account?
5. Run it locally in the same mode, such as headless, several times.

Fix the cause. Adding a retry without understanding the failure can hide a real bug.
</details>

<details>
<summary><b>Q39. A developer says your bug is "not reproducible". What do you do?</b></summary>

- Retry it yourself on the same build and note exactly what you did.
- Share evidence: steps, test data, user role, browser, build, video, network or console error.
- Reproduce it together on a call if needed, and compare environments.
- If it happens only sometimes, say how often, such as 3 out of 10 tries.

If you cannot reproduce it either, say so, record what you know and keep watching for it.
</details>

<details>
<summary><b>Q40. The release is in two hours and you cannot finish regression. What do you do?</b></summary>

1. Tell the team early, not at the last minute.
2. Prioritise by risk: what changed, what it touches, and flows such as login and payment.
3. Run the automated suite and split the rest if someone can help.
4. Report clearly what was tested, what was not, and the known risks.
5. Let the release owner decide with that information, and agree a rollback plan.

Do not say "tested" for something you did not test.
</details>

---

Found a mistake or have a better answer? Open an issue or a pull request.

⬅️ [Back to the project README](../README.md)
