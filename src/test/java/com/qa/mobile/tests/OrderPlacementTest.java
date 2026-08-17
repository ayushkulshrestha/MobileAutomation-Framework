package com.qa.mobile.tests;

import com.aventstack.extentreports.Status;
import com.qa.mobile.base.BaseTest;
import com.qa.mobile.config.ConfigManager;
import com.qa.mobile.reporting.ExtentManager;
import com.qa.mobile.screens.CartScreen;
import com.qa.mobile.screens.HomeScreen;
import com.qa.mobile.screens.LocationScreen;
import com.qa.mobile.screens.LoginScreen;
import com.qa.mobile.screens.OtpScreen;
import com.qa.mobile.screens.SplashScreen;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * End-to-end Dominos flow driven by the live app UI:
 * Login (mobile) → OTP → Allow permission → Change location → Confirm →
 * Menu → Add item → View Cart.
 */
public class OrderPlacementTest extends BaseTest {

    private final ConfigManager config = ConfigManager.getInstance();

    @Test(description = "Login with mobile OTP, set delivery location, add a menu item, and open cart")
    public void shouldLoginSetLocationAddItemAndViewCart() {

        // Step 1: Launch → dismiss overlays (Play UPDATE / Google phone picker) → login
        SplashScreen splash = launchApp()
                .acceptLocationPermissionIfPresent()
                .dismissPlayServicesUpdateIfPresent();
        Assert.assertTrue(splash.isLoginEntryPointDisplayed(), "Login screen was not shown on launch");
        ExtentManager.getTest().log(Status.PASS, "Step 1: App launched; system overlays handled if present");

        // Step 2: Dismiss "Choose a phone number" if shown → enter mobile → Send OTP
        LoginScreen login = splash.goToLogin().dismissGooglePhoneNumberPickerIfPresent();
        OtpScreen otpScreen = login.requestOtp(config.testUserPhoneOrEmail());
        Assert.assertTrue(otpScreen.isDisplayedOnScreen(), "OTP Verification screen was not displayed");
        ExtentManager.getTest().log(Status.PASS,
                "Step 2: Google phone picker dismissed if shown; mobile "
                        + config.testUserPhoneOrEmail() + " entered, OTP requested");

        // Step 3: Enter OTP digit-by-digit, then login (handles Always allow after submit)
        LocationScreen location = otpScreen.verifyOtpAndContinue(config.testUserOtp());
        Assert.assertTrue(location.isDisplayedOnScreen(), "Location screen was not displayed after login");
        ExtentManager.getTest().log(Status.PASS,
                "Step 3: OTP entered; landed on location screen (Login skipped if auto-advanced)");

        // Step 4: Change location → search → confirm
        HomeScreen home = location.setDeliveryLocation(config.deliveryLocation());
        home.dismissTutorialIfPresent();
        Assert.assertTrue(home.isHomeScreenDisplayed(), "Home screen was not displayed after confirming location");
        ExtentManager.getTest().log(Status.PASS,
                "Step 4: Delivery location set to '" + config.deliveryLocation() + "'");

        // Step 5: Menu → Add + → confirm customization (when shown)
        home.openMenu().scrollAndAddItem();
        ExtentManager.getTest().log(Status.PASS,
                "Step 5: Added menu item; customization confirmed when required");

        // Step 6: View Cart
        CartScreen cart = home.viewCart();
        Assert.assertTrue(cart.isCartDisplayed() || cart.hasItems(),
                "Cart was not displayed after tapping View Cart");
        ExtentManager.getTest().log(Status.PASS, "Step 6: View Cart opened successfully");
    }
}
