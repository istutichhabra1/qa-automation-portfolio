package com.istuti.qa.tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.istuti.qa.base.BaseTest;
import com.istuti.qa.pages.InventoryPage;
import com.istuti.qa.pages.LoginPage;

/** Automates the login cases TC-L01 to TC-L12 from docs/test-plan.md. */
public class LoginTest extends BaseTest {

    private static final String NO_MATCH =
            "Epic sadface: Username and password do not match any user in this service";

    @Test(description = "TC-L01: valid standard user lands on Products with 6 items", groups = "smoke")
    public void validLoginOpensProductsPage() {
        InventoryPage products = new LoginPage(getDriver()).loginAs("standard_user", PASSWORD);

        Assert.assertTrue(products.isLoaded(), "Products page should open");
        Assert.assertTrue(products.currentUrl().endsWith("/inventory.html"));
        Assert.assertEquals(products.productCount(), 6);
    }

    @Test(description = "TC-L02: performance_glitch_user logs in, only slower")
    public void performanceGlitchUserCanLogIn() {
        InventoryPage products = new LoginPage(getDriver()).loginAs("performance_glitch_user", PASSWORD);

        Assert.assertTrue(products.isLoaded(), "Products page should open after the delay");
    }

    /** Each row: test case ID, username, password, expected error. */
    @DataProvider(name = "invalidLogins")
    public Object[][] invalidLogins() {
        return new Object[][] {
            {"TC-L03 empty username", "", PASSWORD, "Epic sadface: Username is required"},
            {"TC-L04 empty password", "standard_user", "", "Epic sadface: Password is required"},
            {"TC-L05 both empty", "", "", "Epic sadface: Username is required"},
            {"TC-L06 wrong password", "standard_user", "wrong123", NO_MATCH},
            {"TC-L07 locked-out user", "locked_out_user", PASSWORD, "Epic sadface: Sorry, this user has been locked out."},
            {"TC-L08 username case sensitive", "Standard_User", PASSWORD, NO_MATCH},
            {"TC-L09 leading space", " standard_user", PASSWORD, NO_MATCH},
            {"TC-L09 trailing space", "standard_user ", PASSWORD, NO_MATCH},
            {"TC-L10 250-character username", "a".repeat(250), PASSWORD, NO_MATCH},
        };
    }

    @Test(dataProvider = "invalidLogins", description = "TC-L03 to TC-L10: invalid logins show the right error")
    public void invalidLoginShowsError(String caseId, String user, String pass, String expectedError) {
        LoginPage login = new LoginPage(getDriver()).attemptLogin(user, pass);

        Assert.assertEquals(login.getErrorMessage(), expectedError, caseId);
        Assert.assertFalse(login.currentUrl().contains("inventory"), caseId + ": must stay on the login page");
    }

    @Test(description = "TC-L11: the X button closes the error banner")
    public void errorBannerCanBeClosed() {
        LoginPage login = new LoginPage(getDriver()).attemptLogin("", "");
        Assert.assertTrue(login.isErrorShown());

        login.closeError();

        Assert.assertFalse(login.isErrorShown(), "Error banner should disappear");
    }

    @Test(description = "TC-L12: Products page cannot be opened without logging in")
    public void productsPageIsBlockedWhenLoggedOut() {
        getDriver().get(BASE_URL + "/inventory.html");
        LoginPage login = new LoginPage(getDriver());

        Assert.assertEquals(login.getErrorMessage(),
                "Epic sadface: You can only access '/inventory.html' when you are logged in.");
    }
}
