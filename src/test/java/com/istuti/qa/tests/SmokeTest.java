package com.istuti.qa.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.istuti.qa.base.BaseTest;

public class SmokeTest extends BaseTest {

    @Test(description = "Saucedemo home page loads with the Swag Labs title", groups = "smoke")
    public void homePageTitleIsSwagLabs() {
        Assert.assertEquals(getDriver().getTitle(), "Swag Labs");
    }
}
