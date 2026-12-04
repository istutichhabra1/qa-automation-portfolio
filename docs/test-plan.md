# Test Plan: Saucedemo Login and Cart

## 1. Scope

**In scope:** Login page (valid, invalid and edge-case credentials, error messages, access control), adding and removing products from the cart on the Products page, the Cart page, and cart state across logout/login.

**Out of scope:** Checkout and payment, product detail pages, performance and load, accessibility, mobile and cross-browser coverage, and the API layer.

**Test data:**
- Valid users: `standard_user`, `performance_glitch_user`, `problem_user`, `error_user`, `visual_user` (password `secret_sauce`)
- Locked user: `locked_out_user`
- Invalid data: wrong password `wrong123`, mixed case `Standard_User`, username with a leading or trailing space, a 250-character username, empty fields

**Environment:** https://www.saucedemo.com, Chrome 158 on macOS. Manual execution on 4 Dec 2026; automated later with Selenium 4 + TestNG (Java 17).

## 2. Test design approach

- **Equivalence partitioning:** each user type is its own class (valid, locked out, slow, buggy), and invalid input splits into separate classes: empty username, empty password, unknown user, wrong password.
- **Boundary values:** saucedemo has no length rules on either field, so the boundaries tested are empty, a 1-character value, a very long value (250 characters) and extra whitespace around a valid username.
- **Priority:** P1 blocks a release (core login, adding to cart, access control). P2 is important behaviour. P3 is minor or cosmetic.

## 3. Test cases

| ID | Title | Preconditions | Steps | Expected | Type | Priority |
|---|---|---|---|---|---|---|
| TC-L01 | Login with valid standard user | On login page | 1. Enter `standard_user`<br>2. Enter `secret_sauce`<br>3. Click Login | Products page opens; URL ends with `/inventory.html`; 6 products listed | Positive | P1 |
| TC-L02 | Login with performance glitch user | On login page | 1. Enter `performance_glitch_user`<br>2. Enter `secret_sauce`<br>3. Click Login | Products page opens after a noticeable delay (several seconds); no error shown | Positive | P2 |
| TC-L03 | Login with empty username | On login page | 1. Leave username empty<br>2. Enter `secret_sauce`<br>3. Click Login | Error: "Epic sadface: Username is required" | Negative | P1 |
| TC-L04 | Login with empty password | On login page | 1. Enter `standard_user`<br>2. Leave password empty<br>3. Click Login | Error: "Epic sadface: Password is required" | Negative | P1 |
| TC-L05 | Login with both fields empty | On login page | 1. Leave both fields empty<br>2. Click Login | Error: "Epic sadface: Username is required" (username is validated first) | Negative | P2 |
| TC-L06 | Login with wrong password | On login page | 1. Enter `standard_user`<br>2. Enter `wrong123`<br>3. Click Login | Error: "Epic sadface: Username and password do not match any user in this service" | Negative | P1 |
| TC-L07 | Login with locked-out user | On login page | 1. Enter `locked_out_user`<br>2. Enter `secret_sauce`<br>3. Click Login | Error: "Epic sadface: Sorry, this user has been locked out." | Negative | P1 |
| TC-L08 | Username is case sensitive | On login page | 1. Enter `Standard_User`<br>2. Enter `secret_sauce`<br>3. Click Login | Login fails: "Epic sadface: Username and password do not match any user in this service" | Boundary | P2 |
| TC-L09 | Username with leading or trailing space | On login page | 1. Enter ` standard_user` (space first), then `standard_user ` (space after)<br>2. Enter `secret_sauce`<br>3. Click Login each time | Login fails with the "do not match" error both times (input is not trimmed) | Boundary | P3 |
| TC-L10 | Very long username | On login page | 1. Enter a 250-character username<br>2. Enter `secret_sauce`<br>3. Click Login | "Do not match" error shown; page layout does not break | Boundary | P3 |
| TC-L11 | Close the error message | TC-L05 error is showing | 1. Click the X on the red error banner | Error banner disappears; red error icons on both fields disappear | UI | P3 |
| TC-L12 | Products page blocked when logged out | Logged out | 1. Open `https://www.saucedemo.com/inventory.html` directly | Redirected to login page with error: "Epic sadface: You can only access '/inventory.html' when you are logged in." | Negative | P1 |
| TC-C01 | Add one item updates cart badge | Logged in as `standard_user`, cart empty | 1. Click "Add to cart" on Sauce Labs Backpack | Cart badge shows 1; button text changes to "Remove" | Positive | P1 |
| TC-C02 | Add several items | Logged in as `standard_user`, cart empty | 1. Click "Add to cart" on 3 different products | Cart badge shows 3 | Positive | P1 |
| TC-C03 | Remove item from Products page | TC-C02 done (3 items) | 1. Click "Remove" on one of the added products | Badge shows 2; that button changes back to "Add to cart" | Positive | P2 |
| TC-C04 | Cart page lists the correct items | Backpack and Bolt T-Shirt in cart | 1. Click the cart icon | URL ends with `/cart.html`; shows Sauce Labs Backpack $29.99 and Sauce Labs Bolt T-Shirt $15.99, each with quantity 1 | Positive | P1 |
| TC-C05 | Remove item on Cart page | On Cart page with 2 items | 1. Click "Remove" on Sauce Labs Backpack | Backpack disappears from the list; badge shows 1 | Positive | P2 |
| TC-C06 | Continue Shopping keeps the cart | On Cart page with 1 item | 1. Click "Continue Shopping" | Products page opens; badge still shows 1 | Positive | P2 |
| TC-C07 | Cart persists after logout and login | Logged in as `standard_user`, 1 item in cart | 1. Open menu (☰) → Logout<br>2. Log in again as `standard_user` | Badge still shows 1 (cart is kept for the user) | Positive | P2 |
| TC-C08 | Problem user can add every product | Logged in as `problem_user`, cart empty | 1. Click "Add to cart" on all 6 products | All 6 buttons change to "Remove"; badge shows 6 | Negative (known defect) | P2 |

## 4. Defects found during exploration

These were seen with `problem_user` and are deliberate bugs in the demo site. They are logged here as an example of reporting what I found.

| ID | Summary | Steps | Actual | Expected |
|---|---|---|---|---|
| BUG-01 | Add to cart does nothing for 3 products | TC-C08 | Bolt T-Shirt, Fleece Jacket and Test.allTheThings() T-Shirt (Red) stay on "Add to cart"; badge stops at 3 | All 6 added; badge shows 6 |
| BUG-02 | All product images are the same | Log in as `problem_user` | All 6 products show the same image | Each product shows its own image |
| BUG-03 | Price (low to high) sort does not sort | Log in as `problem_user`, choose "Price (low to high)" | Prices stay in random order ($29.99, $9.99, $15.99, …) | $7.99 first, $49.99 last (as it works for `standard_user`) |
