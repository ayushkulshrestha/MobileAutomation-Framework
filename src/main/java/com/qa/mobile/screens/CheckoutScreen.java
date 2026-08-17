package com.qa.mobile.screens;

import org.openqa.selenium.By;

/**
 * Checkout screen - address/delivery selection, payment mode, and final order
 * placement. Payment is expected to be exercised via a sandbox/test payment
 * mode (e.g. "Cash on Delivery" or a test card) - never real payment details.
 */
public class CheckoutScreen extends BaseScreen {

    // TODO: Replace with actual locator captured via Appium Inspector for the Dominos app.
    private final By deliveryAddressSummary = byResourceId("com.dominos.app:id/tv_delivery_address");
    // TODO: Replace with actual locator captured via Appium Inspector for the Dominos app.
    private final By cashOnDeliveryOption = byResourceId("com.dominos.app:id/rb_cash_on_delivery");
    // TODO: Replace with actual locator captured via Appium Inspector for the Dominos app.
    private final By placeOrderButton = byResourceId("com.dominos.app:id/btn_place_order");

    public CheckoutScreen() {
        super();
    }

    public boolean isDeliveryAddressDisplayed() {
        return isDisplayed(deliveryAddressSummary);
    }

    public CheckoutScreen selectCashOnDelivery() {
        click(cashOnDeliveryOption);
        LOGGER.info("Selected Cash on Delivery as payment mode (sandbox-safe option)");
        return this;
    }

    public OrderConfirmationScreen placeOrder() {
        click(placeOrderButton);
        LOGGER.info("Order placed");
        return new OrderConfirmationScreen();
    }
}
