package com.istuti.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private final By username = By.id("user-name");
    private final By password = By.id("password");
    private final By loginButton = By.id("login-button");
    private final By errorMessage = By.cssSelector("[data-test='error']");
    private final By closeErrorButton = By.cssSelector("[data-test='error-button']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    /** Fills both fields and clicks Login. Use when you expect the login to fail. */
    public LoginPage attemptLogin(String user, String pass) {
        type(username, user);
        type(password, pass);
        click(loginButton);
        return this;
    }

    /** Logs in and returns the Products page. Use when you expect the login to succeed. */
    public InventoryPage loginAs(String user, String pass) {
        attemptLogin(user, pass);
        return new InventoryPage(driver);
    }

    public String getErrorMessage() {
        return visible(errorMessage).getText();
    }

    public boolean isErrorShown() {
        return isPresent(errorMessage);
    }

    public LoginPage closeError() {
        click(closeErrorButton);
        return this;
    }

    /** Waits up to 10 seconds for the Login button, e.g. right after logging out. */
    public boolean isLoaded() {
        try {
            return visible(loginButton).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }
}
