package com.qa.mobile.screens;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/** Handles searching for a product/pizza and selecting the first matching result. */
public class SearchScreen extends BaseScreen {

    // TODO: Replace with actual locator captured via Appium Inspector for the Dominos app.
    private final By searchInputField = byResourceId("com.dominos.app:id/et_search");
    // TODO: Replace with actual locator captured via Appium Inspector for the Dominos app.
    private final By searchResultItems = byResourceId("com.dominos.app:id/rv_search_results_item");
    // TODO: Replace with actual locator captured via Appium Inspector for the Dominos app.
    private final By noResultsMessage = byResourceId("com.dominos.app:id/tv_no_results");

    public SearchScreen() {
        super();
    }

    public SearchScreen searchFor(String keyword) {
        sendKeys(searchInputField, keyword);
        driver.pressKey(new io.appium.java_client.android.nativekey.KeyEvent(
                io.appium.java_client.android.nativekey.AndroidKey.ENTER));
        LOGGER.info("Searched for product: {}", keyword);
        return this;
    }

    public boolean hasResults() {
        return !isDisplayed(noResultsMessage) && !findAll(searchResultItems).isEmpty();
    }

    /** Opens the first product in the results list and returns its details screen. */
    public ProductDetailsScreen openFirstResult() {
        List<WebElement> results = findAll(searchResultItems);
        if (results.isEmpty()) {
            throw new IllegalStateException("No search results found to open.");
        }
        results.get(0).click();
        LOGGER.info("Opened first search result");
        return new ProductDetailsScreen();
    }
}
