package com.istuti.qa.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** The Products page shown after a successful login (/inventory.html). */
public class InventoryPage extends BasePage {

    private final By pageTitle = By.cssSelector("[data-test='title']");
    private final By productCards = By.cssSelector("[data-test='inventory-item']");
    private final By cartBadge = By.cssSelector("[data-test='shopping-cart-badge']");
    private final By cartLink = By.cssSelector("[data-test='shopping-cart-link']");
    private final By menuButton = By.id("react-burger-menu-btn");
    private final By logoutLink = By.id("logout_sidebar_link");

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    /** Waits for the Products title. The longer timeout covers performance_glitch_user's slow login. */
    public boolean isLoaded() {
        new WebDriverWait(driver, Duration.ofSeconds(20))
                .until(ExpectedConditions.visibilityOfElementLocated(pageTitle));
        return driver.findElement(pageTitle).getText().equals("Products");
    }

    public int productCount() {
        return driver.findElements(productCards).size();
    }

    public InventoryPage addToCart(String productName) {
        click(By.id("add-to-cart-" + slug(productName)));
        return this;
    }

    public InventoryPage removeFromCart(String productName) {
        click(By.id("remove-" + slug(productName)));
        return this;
    }

    /** Text on the product's button: "Add to cart" or "Remove". */
    public String buttonTextFor(String productName) {
        By add = By.id("add-to-cart-" + slug(productName));
        By remove = By.id("remove-" + slug(productName));
        return isPresent(remove) ? visible(remove).getText() : visible(add).getText();
    }

    /** Number on the cart icon; 0 when the badge is hidden (empty cart). */
    public int cartBadgeCount() {
        return isPresent(cartBadge) ? Integer.parseInt(driver.findElement(cartBadge).getText()) : 0;
    }

    public CartPage openCart() {
        click(cartLink);
        return new CartPage(driver);
    }

    public LoginPage logout() {
        click(menuButton);
        click(logoutLink);
        return new LoginPage(driver);
    }
}
