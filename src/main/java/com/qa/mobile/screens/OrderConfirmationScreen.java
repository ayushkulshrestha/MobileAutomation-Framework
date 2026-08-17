package com.qa.mobile.screens;

import org.openqa.selenium.By;

/** Final screen after placing an order - used to assert the order actually succeeded. */
public class OrderConfirmationScreen extends BaseScreen {

    // TODO: Replace with actual locator captured via Appium Inspector for the Dominos app.
    private final By orderSuccessMessage = byResourceId("com.dominos.app:id/tv_order_success");
    // TODO: Replace with actual locator captured via Appium Inspector for the Dominos app.
    private final By orderIdLabel = byResourceId("com.dominos.app:id/tv_order_id");

    public OrderConfirmationScreen() {
        super();
    }

    public boolean isOrderSuccessful() {
        return isDisplayed(orderSuccessMessage);
    }

    public String getOrderId() {
        return getText(orderIdLabel);
    }
}
