# 25 QA Questions That Look Easy (But Trip People Up)

A self-test for manual testers, automation engineers and SDETs. Try each question first, then open the answer.

Covers: testing basics · test design · bugs · API · SQL · Playwright · CI · AI testing.

---

## Testing basics

<details><summary><b>Q1. A bug crashes a rarely used admin report. High severity or high priority?</b></summary>

High **severity** (it crashes), usually **low priority** (few users, can be scheduled later). Severity = impact on the system; priority = how urgently the business needs it fixed.
</details>

<details><summary><b>Q2. Retesting vs regression testing?</b></summary>

**Retesting** checks that the specific fixed bug is really fixed. **Regression** checks that the fix (or any change) didn't break anything that was already working.
</details>

<details><summary><b>Q3. Smoke vs sanity testing, in one line each?</b></summary>

**Smoke:** broad and shallow. Do the critical flows work on this new build? **Sanity:** narrow and focused. Does this specific change or fix work?
</details>

<details><summary><b>Q4. Verification vs validation?</b></summary>

**Verification:** are we building the product right (does it match the spec)? **Validation:** are we building the right product (does it meet the user's real need)?
</details>

<details><summary><b>Q5. Can testing prove software has no bugs?</b></summary>

No. Testing shows that defects are present, not that they are absent. Exhaustive testing is impossible, so we test by risk.
</details>

## Test design

<details><summary><b>Q6. An age field accepts 18 to 60. Which values do you test with boundary value analysis?</b></summary>

17, 18, 19, 59, 60, 61: just below, on, and just above each edge.
</details>

<details><summary><b>Q7. What is equivalence partitioning? Give an example.</b></summary>

Split inputs into groups that behave the same and test one value from each. For 18 to 60: one valid (35), one below (10), one above (70), and one invalid type ("abc").
</details>

<details><summary><b>Q8. Name 5 test cases for a "Forgot password" link that people usually miss.</b></summary>

1. The reset link expires after the set time.
2. An old link stops working once a new one is requested.
3. A used link can't be used twice.
4. The message doesn't reveal whether the email is registered.
5. Requests are rate-limited (no email flooding).
</details>

<details><summary><b>Q9. A user double-clicks "Pay". What should you check?</b></summary>

Only one order and one charge are created, the button is disabled after the first click, and the backend treats the request as idempotent.
</details>

## Bugs and process

<details><summary><b>Q10. What should never go into a bug report?</b></summary>

Passwords, tokens, API keys or real customer personal data. Use test accounts and mask anything sensitive in screenshots and logs.
</details>

<details><summary><b>Q11. A developer says "it works on my machine". What do you do?</b></summary>

Share exact steps, environment (browser, build, OS), test data, and a video or logs. Compare environments and configs. Reproduce it together if needed. Focus on evidence, not blame.
</details>

<details><summary><b>Q12. The bug can't be reproduced. Close it?</b></summary>

Not straight away. Gather more details (steps, data, time, logs, device), try the user's exact conditions, and mark it "Cannot reproduce" with notes so it can be reopened if it appears again.
</details>

## API testing

<details><summary><b>Q13. The API returns 200 OK but the data is wrong. Pass or fail?</b></summary>

**Fail.** The status code alone proves nothing. Always check the response body, the business values and the data in the database.
</details>

<details><summary><b>Q14. 401 vs 403?</b></summary>

**401 Unauthorized:** not logged in, or the token is missing, invalid or expired. **403 Forbidden:** logged in, but not allowed to do this action.
</details>

<details><summary><b>Q15. Which HTTP methods are idempotent, and why does it matter for testing?</b></summary>

GET, PUT and DELETE are idempotent (calling them many times has the same effect as once). POST is not, which is why duplicate submissions (double payments, duplicate orders) are a classic bug to test.
</details>

## SQL

<details><summary><b>Q16. WHERE vs HAVING?</b></summary>

**WHERE** filters rows before grouping. **HAVING** filters groups after aggregation (for example `HAVING COUNT(*) > 1`).
</details>

<details><summary><b>Q17. Write a query to find duplicate emails.</b></summary>

```sql
SELECT email, COUNT(*) AS total
FROM users
GROUP BY email
HAVING COUNT(*) > 1;
```
</details>

<details><summary><b>Q18. Why does <code>WHERE id NOT IN (subquery)</code> sometimes return zero rows?</b></summary>

If the subquery returns even one NULL, `NOT IN` returns no rows. Use `NOT EXISTS` (or filter out NULLs) instead.
</details>

## Automation (Playwright and CI)

<details><summary><b>Q19. Why is <code>waitForTimeout(5000)</code> a bad idea in Playwright?</b></summary>

It makes tests slow and still flaky: sometimes 5 seconds is too short, often it's too long. Use Playwright's auto-waiting and web-first assertions such as `await expect(locator).toBeVisible()`.
</details>

<details><summary><b>Q20. Which locator should you prefer in Playwright?</b></summary>

User-facing ones: `getByRole`, `getByLabel`, `getByText`, or `getByTestId` when the team adds test IDs. Long CSS or XPath paths break when the layout changes.
</details>

<details><summary><b>Q21. A test passes locally but fails in CI. Name 3 things to check first.</b></summary>

1. Test data and environment or config differences (URLs, secrets, feature flags).
2. Timing: headless CI machines are faster or slower, so look for missing waits.
3. Tests that depend on each other or on leftover data from earlier runs.
</details>

<details><summary><b>Q22. What is Page Object Model in one line?</b></summary>

Each page gets a class that holds its locators and actions, so tests stay readable and a UI change is fixed in one place.
</details>

## AI testing

<details><summary><b>Q23. An AI chatbot gives a different answer to the same question each time. Is that a bug?</b></summary>

Not automatically. AI output can vary. Check that the **facts, format and rules** stay correct across several runs, not the exact wording.
</details>

<details><summary><b>Q24. How do you test an AI feature for hallucinations?</b></summary>

Check every fact, number and link against trusted sources. Ask about things that don't exist and confirm it says it doesn't know instead of inventing an answer.
</details>

<details><summary><b>Q25. How do you check an AI feature for bias?</b></summary>

Send the same prompt and change only one detail (name, gender, city, language). If the quality, tone or decision changes because of that detail, it's a bias issue.
</details>

---

### How did you score?

- **20 to 25:** Interview ready.
- **12 to 19:** Strong base. Revise the ones you missed.
- **Below 12:** Great list to study this week.

Found a better answer or want to add a question? Open an issue or a pull request.

*Prepared by [Istuti Chhabra](https://www.linkedin.com/in/istuti-chhabra/), QA Engineer · Part of my [QA automation portfolio](../README.md).*
