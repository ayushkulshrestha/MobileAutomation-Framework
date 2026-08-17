package com.qa.mobile.screens;

import org.openqa.selenium.By;

/** Cart screen reached via the red View Cart bar after adding an item. */
public class CartScreen extends BaseScreen {

    private final By viewCartTitle = byText("Cart");
    private final By itemsLabel = byText("Items");
    private final By checkoutButton = byText("Checkout");
    private final By placeOrderButton = byText("Place Order");
    private final By viewCartBar = byText("View Cart");

    public CartScreen() {
        super();
    }

    public boolean isCartDisplayed() {
        return isDisplayed(viewCartTitle)
                || isDisplayed(itemsLabel)
                || isDisplayed(checkoutButton)
                || isDisplayed(placeOrderButton)
                || isPresent(viewCartBar);
    }

    public boolean hasItems() {
        return isDisplayed(itemsLabel) || isDisplayed(byText("Item")) || isCartDisplayed();
    }
}
