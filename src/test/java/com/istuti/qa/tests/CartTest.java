package com.istuti.qa.tests;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.istuti.qa.base.BaseTest;
import com.istuti.qa.pages.CartPage;
import com.istuti.qa.pages.InventoryPage;
import com.istuti.qa.pages.LoginPage;

/** Automates the cart cases TC-C01 to TC-C08 from docs/test-plan.md. */
public class CartTest extends BaseTest {

    private static final String BACKPACK = "Sauce Labs Backpack";
    private static final String BOLT_TSHIRT = "Sauce Labs Bolt T-Shirt";
    private static final String BIKE_LIGHT = "Sauce Labs Bike Light";

    private static final List<String> ALL_PRODUCTS = List.of(
            "Sauce Labs Backpack", "Sauce Labs Bike Light", "Sauce Labs Bolt T-Shirt",
            "Sauce Labs Fleece Jacket", "Sauce Labs Onesie", "Test.allTheThings() T-Shirt (Red)");

    private InventoryPage loginAsStandardUser() {
        InventoryPage products = new LoginPage(getDriver()).loginAs("standard_user", PASSWORD);
        Assert.assertTrue(products.isLoaded());
        return products;
    }

    @Test(description = "TC-C01: adding one item updates the badge and the button", groups = "smoke")
    public void addOneItemUpdatesBadge() {
        InventoryPage products = loginAsStandardUser().addToCart(BACKPACK);

        Assert.assertEquals(products.cartBadgeCount(), 1);
        Assert.assertEquals(products.buttonTextFor(BACKPACK), "Remove");
    }

    @Test(description = "TC-C02 + TC-C03: add three items, then remove one from the Products page")
    public void addSeveralThenRemoveOne() {
        InventoryPage products = loginAsStandardUser()
                .addToCart(BACKPACK).addToCart(BOLT_TSHIRT).addToCart(BIKE_LIGHT);
        Assert.assertEquals(products.cartBadgeCount(), 3);

        products.removeFromCart(BIKE_LIGHT);

        Assert.assertEquals(products.cartBadgeCount(), 2);
        Assert.assertEquals(products.buttonTextFor(BIKE_LIGHT), "Add to cart");
    }

    @Test(description = "TC-C04: the Cart page lists the right items, prices and quantities")
    public void cartPageShowsCorrectItems() {
        CartPage cart = loginAsStandardUser().addToCart(BACKPACK).addToCart(BOLT_TSHIRT).openCart();

        Assert.assertTrue(cart.isLoaded());
        Assert.assertTrue(cart.currentUrl().endsWith("/cart.html"));
        Assert.assertEquals(cart.itemNames(), List.of(BACKPACK, BOLT_TSHIRT));
        Assert.assertEquals(cart.priceOf(BACKPACK), "$29.99");
        Assert.assertEquals(cart.priceOf(BOLT_TSHIRT), "$15.99");
        Assert.assertEquals(cart.quantityOf(BACKPACK), "1");
    }

    @Test(description = "TC-C05 + TC-C06: remove on the Cart page, then Continue Shopping keeps the cart")
    public void removeOnCartPageThenContinueShopping() {
        CartPage cart = loginAsStandardUser().addToCart(BACKPACK).addToCart(BOLT_TSHIRT).openCart();

        cart.remove(BACKPACK);
        Assert.assertEquals(cart.itemNames(), List.of(BOLT_TSHIRT));

        InventoryPage products = cart.continueShopping();
        Assert.assertTrue(products.isLoaded());
        Assert.assertEquals(products.cartBadgeCount(), 1);
    }

    @Test(description = "TC-C07: the cart is kept after logout and login")
    public void cartPersistsAfterLogoutAndLogin() {
        InventoryPage products = loginAsStandardUser().addToCart(BACKPACK);

        LoginPage login = products.logout();
        Assert.assertTrue(login.isLoaded());
        products = login.loginAs("standard_user", PASSWORD);

        Assert.assertTrue(products.isLoaded());
        Assert.assertEquals(products.cartBadgeCount(), 1);
    }

    /**
     * TC-C08 checks the known defect BUG-01: problem_user cannot add 3 of the 6 products.
     * This test is expected to FAIL until the bug is fixed, so it is kept out of the default
     * suite (see testng.xml) and documented as a known issue in the README.
     */
    @Test(description = "TC-C08: problem_user can add every product (fails: BUG-01)", groups = "known-bugs")
    public void problemUserCanAddEveryProduct() {
        InventoryPage products = new LoginPage(getDriver()).loginAs("problem_user", PASSWORD);
        Assert.assertTrue(products.isLoaded());

        for (String product : ALL_PRODUCTS) {
            products.addToCart(product);
        }

        Assert.assertEquals(products.cartBadgeCount(), 6, "BUG-01: badge stops at 3");
    }
}
