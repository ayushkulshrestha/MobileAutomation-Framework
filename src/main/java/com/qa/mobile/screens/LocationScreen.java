package com.qa.mobile.screens;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.Map;

/**
 * Delivery location map / picker:
 * Change → search address → tap suggested result → Confirm Location.
 */
public class LocationScreen extends BaseScreen {

    private final By changeButton = byExactText("Change");
    private final By confirmLocationButton = byText("Confirm Location");
    private final By yourLocationLabel = byText("Your Location");
    private final By searchField = By.xpath(
            "//android.widget.EditText | "
                    + "//*[contains(@hint,'Search') or contains(@text,'Search') "
                    + "or contains(@hint,'location') or contains(@hint,'Locality')"
                    + " or contains(@hint,'area')]");

    public LocationScreen() {
        super();
    }

    public boolean isDisplayedOnScreen() {
        return isDisplayed(confirmLocationButton)
                || isDisplayed(yourLocationLabel)
                || isDisplayed(changeButton)
                || isDisplayed(byText("Setting your location"));
    }

    public LocationScreen tapChange() {
        click(changeButton);
        LOGGER.info("Tapped Change on location screen");
        return this;
    }

    public LocationScreen searchAndSelectLocation(String address) {
        waitForVisible(searchField);
        sendKeys(searchField, address);
        hideKeyboard();

        // Do not use textContains here: it also matches the search EditText.
        // The suggestion label itself is not clickable, so tap its centre
        // directly; Android dispatches that tap to the containing result row.
        By suggestion = By.xpath(
                "//*[not(self::android.widget.EditText) and "
                        + "(contains(@text,'Gram panchayat pond') or contains(@text,'Bijalpur'))]");
        WebElement suggestionLabel = waitForVisible(suggestion);
        Map<String, Object> tap = Map.of(
                "x", suggestionLabel.getRect().getX() + suggestionLabel.getRect().getWidth() / 2,
                "y", suggestionLabel.getRect().getY() + suggestionLabel.getRect().getHeight() / 2
        );
        driver.executeScript("mobile: clickGesture", tap);
        LOGGER.info("Clicked suggested location for '{}'", address);
        return this;
    }

    public HomeScreen confirmLocation() {
        hideKeyboard();
        waitForVisible(confirmLocationButton);
        click(confirmLocationButton);
        LOGGER.info("Clicked Confirm Location");
        return new HomeScreen();
    }

    /** Change → search → tap suggestion → Confirm Location. */
    public HomeScreen setDeliveryLocation(String address) {
        new PermissionDialog().allowWhileUsingAppIfPresent();
        tapChange();
        searchAndSelectLocation(address);
        return confirmLocation();
    }
}
