package com.qa.mobile.screens;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Dominos home / menu landing after location is set.
 * Handles the first-run tutorial, opens Menu, adds an item, opens cart.
 */
public class HomeScreen extends BaseScreen {

    private final By okGotIt = byText("Ok, Got It");
    private final By deliveryAt = byText("Delivery at");
    private final By menuButton = byExactText("Menu");
    private final By menuTab = byText("Menu");
    private final By addButton = byText("Add");
    private final By viewCartButton = byText("View Cart");
    private final By searchInMenu = byText("Search in menu");
    private final By customiseSheet = By.xpath(
            "//*[contains(@text,'Change Size') or contains(@text,'Change Crust')]");

    public HomeScreen() {
        super();
    }

    public boolean isHomeScreenDisplayed() {
        return isDisplayed(deliveryAt) || isDisplayed(menuButton) || isDisplayed(searchInMenu) || isDisplayed(menuTab);
    }

    public HomeScreen dismissTutorialIfPresent() {
        if (clickIfPresent(okGotIt)) {
            LOGGER.info("Dismissed 'Ok, Got It' tutorial");
        }
        return this;
    }

    public HomeScreen openMenu() {
        dismissTutorialIfPresent();
        if (!clickIfPresent(menuButton)) {
            click(menuTab);
        }
        LOGGER.info("Opened Menu from home");
        return this;
    }

    /**
     * Taps Add on a menu item. If the product opens the customization sheet,
     * it also taps the bottom red "₹… | Add +" confirmation button.
     */
    public HomeScreen scrollAndAddItem() {
        swipeUntilVisible(addButton, 6);
        click(addButton);
        LOGGER.info("Tapped Add + on a menu item");
        confirmCustomisedItemIfPresent();
        return this;
    }

    private void confirmCustomisedItemIfPresent() {
        try {
            WebDriverWait customiseWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            customiseWait.until(d -> !d.findElements(customiseSheet).isEmpty());
        } catch (Exception e) {
            LOGGER.info("Customization sheet not shown; item was added directly");
            return;
        }

        List<WebElement> addCandidates = driver.findElements(byText("Add"));
        WebElement bottomAdd = addCandidates.stream()
                .filter(WebElement::isDisplayed)
                .max(Comparator.comparingInt(element -> element.getRect().getY()))
                .orElseThrow(() -> new IllegalStateException(
                        "Customization sheet opened but its bottom Add button was not found"));

        Map<String, Object> tap = Map.of(
                "x", bottomAdd.getRect().getX() + bottomAdd.getRect().getWidth() / 2,
                "y", bottomAdd.getRect().getY() + bottomAdd.getRect().getHeight() / 2
        );
        driver.executeScript("mobile: clickGesture", tap);
        LOGGER.info("Confirmed customized item with the bottom Add button");
    }

    public CartScreen viewCart() {
        waitForVisible(viewCartButton);
        click(viewCartButton);
        LOGGER.info("Tapped View Cart");
        return new CartScreen();
    }
}
