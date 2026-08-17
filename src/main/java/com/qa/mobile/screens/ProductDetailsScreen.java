package com.qa.mobile.screens;

import org.openqa.selenium.By;

/** Product detail page - shows the selected product, and lets the user add it to cart. */
public class ProductDetailsScreen extends BaseScreen {

    // TODO: Replace with actual locator captured via Appium Inspector for the Dominos app.
    private final By productTitle = byResourceId("com.dominos.app:id/tv_product_title");
    // TODO: Replace with actual locator captured via Appium Inspector for the Dominos app.
    private final By addToCartButton = byResourceId("com.dominos.app:id/btn_add_to_cart");
    // TODO: Replace with actual locator captured via Appium Inspector for the Dominos app.
    private final By addedToCartConfirmationToast = byResourceId("com.dominos.app:id/tv_added_to_cart");

    public ProductDetailsScreen() {
        super();
    }

    public String getProductTitle() {
        return getText(productTitle);
    }

    public ProductDetailsScreen addToCart() {
        click(addToCartButton);
        LOGGER.info("Clicked 'Add to Cart'");
        return this;
    }

    public boolean isAddedToCartConfirmed() {
        return isDisplayed(addedToCartConfirmationToast);
    }
}
