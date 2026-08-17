package com.qa.mobile.screens;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * OTP Verification screen: types each OTP digit into its own box.
 * Dominos auto-navigates to the location screen after a valid OTP — Login
 * is tapped only if that button is still visible.
 */
public class OtpScreen extends BaseScreen {

    private final By otpHeadline = byText("OTP Verification");
    private final By loginButton = byExactText("Login");
    private final By otpEditTexts = byClassName("android.widget.EditText");
    private final By locationMarkers = By.xpath(
            "//*[contains(@text,'Confirm Location') or contains(@text,'Your Location') "
                    + "or contains(@text,'Change') or contains(@text,'Setting your location')]");

    public OtpScreen() {
        super();
    }

    public boolean isDisplayedOnScreen() {
        return isDisplayed(otpHeadline);
    }

    /**
     * Enters the OTP one digit per box (6 separate fields on Dominos).
     * Skips clear() to keep entry fast on a slow emulator.
     */
    public OtpScreen enterOtp(String otp) {
        waitForVisible(otpHeadline);
        List<WebElement> boxes = resolveOtpBoxes(otp.length());

        if (boxes.size() < otp.length()) {
            throw new IllegalStateException(
                    "Expected at least " + otp.length() + " OTP boxes but found " + boxes.size());
        }

        for (int i = 0; i < otp.length(); i++) {
            String digit = String.valueOf(otp.charAt(i));
            WebElement box = boxes.get(i);
            box.click();
            box.sendKeys(digit);
            LOGGER.info("Entered OTP digit '{}' into box {}", digit, i + 1);
        }
        return this;
    }

    private List<WebElement> resolveOtpBoxes(int expectedCount) {
        List<WebElement> fields = driver.findElements(otpEditTexts);
        if (fields.size() >= expectedCount) {
            return fields;
        }
        fields = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().className(\"android.widget.EditText\")"));
        if (fields.size() >= expectedCount) {
            return fields;
        }
        return findAll(By.xpath(
                "//*[contains(@text,'OTP Verification')]/following::android.widget.EditText"));
    }

    /**
     * Continues after OTP. If the app already moved to location, skip Login.
     * Otherwise tap Login when it is still on screen.
     */
    public LocationScreen continueAfterOtp() {
        hideKeyboard();

        if (isPresent(locationMarkers)) {
            LOGGER.info("Already on location screen after OTP — skipping Login");
        } else if (clickIfPresent(loginButton)) {
            LOGGER.info("Tapped Login after OTP");
        } else {
            LOGGER.info("Login button not shown; waiting for location screen");
            waitForVisible(locationMarkers);
        }

        new PermissionDialog().allowWhileUsingAppIfPresent();
        return new LocationScreen();
    }

    public LocationScreen verifyOtpAndContinue(String otp) {
        enterOtp(otp);
        return continueAfterOtp();
    }
}
