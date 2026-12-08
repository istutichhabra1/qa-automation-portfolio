package com.istuti.qa.pages;

import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** The Your Cart page (/cart.html). */
public class CartPage extends BasePage {

    private final By pageTitle = By.cssSelector("[data-test='title']");
    private final By cartItems = By.cssSelector("[data-test='inventory-item']");
    private final By itemName = By.cssSelector("[data-test='inventory-item-name']");
    private final By itemPrice = By.cssSelector("[data-test='inventory-item-price']");
    private final By itemQuantity = By.cssSelector("[data-test='item-quantity']");
    private final By continueShopping = By.id("continue-shopping");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        return visible(pageTitle).getText().equals("Your Cart");
    }

    public List<String> itemNames() {
        return driver.findElements(itemName).stream().map(WebElement::getText).collect(Collectors.toList());
    }

    public String priceOf(String productName) {
        return rowFor(productName).findElement(itemPrice).getText();
    }

    public String quantityOf(String productName) {
        return rowFor(productName).findElement(itemQuantity).getText();
    }

    public int itemCount() {
        return driver.findElements(cartItems).size();
    }

    public CartPage remove(String productName) {
        click(By.id("remove-" + slug(productName)));
        return this;
    }

    public InventoryPage continueShopping() {
        click(continueShopping);
        return new InventoryPage(driver);
    }

    private WebElement rowFor(String productName) {
        return driver.findElements(cartItems).stream()
                .filter(row -> row.findElement(itemName).getText().equals(productName))
                .findFirst()
                .orElseThrow(() -> new AssertionError(productName + " is not in the cart"));
    }
}
