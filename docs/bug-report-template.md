# Bug Report Template

A good bug report lets a developer see the problem without asking you anything. Copy the template, fill it in, and delete any line you do not need.

Jump to: [Template](#template) · [Filled example](#filled-example) · [Severity and priority](#severity-and-priority) · [Check before you submit](#check-before-you-submit)

## Template

```markdown
**Title:** [Where] What goes wrong, and when

**Environment:** URL / build, browser and version, OS or device
**Test data:** user, role or record used (never a real customer's password)
**Severity:** Critical / Major / Minor / Trivial
**Priority:** High / Medium / Low
**How often:** for example 3 out of 3 tries

**Preconditions:**
What must be true before step 1

**Steps to reproduce:**
1.
2.
3.

**Expected result:**

**Actual result:**

**What still works:** (helps to narrow down the cause)

**Evidence:** screenshot, video, console error, failed request and response

**Related:** test case ID, story, similar bugs
```

## Filled example

This is BUG-01 from the [test plan](test-plan.md). It is a deliberate bug in the demo site [saucedemo.com](https://www.saucedemo.com), so it is safe to practise on.

**Title:** [Products page] "Add to cart" does nothing for 3 of 6 products when logged in as `problem_user`

**Environment:** https://www.saucedemo.com, Chrome 158, macOS  
**Test data:** `problem_user` / `secret_sauce` (public demo login, shown on the site's login page)  
**Severity:** Major  
**Priority:** High  
**How often:** Repeatable. Automated test TC-C08 checks for it.

**Preconditions:** Logged in as `problem_user`, cart is empty.

**Steps to reproduce:**
1. Open the Products page.
2. Click "Add to cart" on each of the 6 products.
3. Look at each button and at the number on the cart icon.

**Expected result:** All 6 buttons change to "Remove" and the cart icon shows 6.

**Actual result:** The cart icon stops at 3. The button stays on "Add to cart" for these products, and no error message is shown:
- Sauce Labs Bolt T-Shirt
- Sauce Labs Fleece Jacket
- Test.allTheThings() T-Shirt (Red)

**What still works:** The other 3 products are added correctly.

**Evidence:** On a real project, attach a screenshot of the Products page with the cart number visible, plus any error from the browser Console.

**Related:** TC-C08 in the [test plan](test-plan.md); automated in [CartTest.java](../src/test/java/com/istuti/qa/tests/CartTest.java) as `problemUserCanAddEveryProduct`.

### Why Major and High?
Adding to the cart is a main feature, and half of the products cannot be added. It is not Critical, because the site still opens and the other products can be added. Priority is High because a customer who cannot add a product cannot buy it. On a real team, the product owner may set a different priority.

## Severity and priority

**Severity** is how badly the bug affects the product. The tester usually suggests it.  
**Priority** is how soon it should be fixed. The product owner or lead usually decides it.

| Severity | Meaning | Example |
|---|---|---|
| Critical | The product or a main flow cannot be used, or data is lost | Nobody can log in |
| Major | An important feature is broken, but the rest works | Half of the products cannot be added to the cart |
| Minor | A small problem, or there is an easy way around it | Sorting by price does not work |
| Trivial | Cosmetic only | A label is not lined up |

They do not always match:
- **Low severity, high priority:** the company name is spelled wrong on the home page.
- **High severity, low priority:** a crash in an old report that is being removed next week.

Teams use different names and levels, so follow your own team's list.

## Weak and better titles

| Weak | Better |
|---|---|
| Cart not working | [Products page] "Add to cart" does nothing for 3 of 6 products for `problem_user` |
| Sorting issue | [Products page] "Price (low to high)" leaves prices in random order for `problem_user` |
| Images wrong | [Products page] All 6 products show the same image for `problem_user` |

## Check before you submit

- [ ] I followed my own steps again from the start, and the bug appeared.
- [ ] I searched for the same bug, so this is not a duplicate.
- [ ] The title says where, what and when.
- [ ] There is one bug in this report, not two.
- [ ] Expected and actual results are both written, with exact values or messages.
- [ ] Environment and test data are included.
- [ ] The evidence shows the problem and hides passwords, tokens and personal data.
- [ ] I wrote facts, not guesses or blame.
