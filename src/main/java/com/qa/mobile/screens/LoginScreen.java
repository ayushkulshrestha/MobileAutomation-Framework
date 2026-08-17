package com.qa.mobile.screens;

import org.openqa.selenium.By;

/**
 * Dominos login screen: dismiss system overlays (Play Services update,
 * Google phone-number hint), enter mobile number, then tap Send OTP.
 */
public class LoginScreen extends BaseScreen {

    private final By updatePlayServicesButton = byExactText("UPDATE");
    private final By updatePlayServicesTitle = byText("Update Google Play services");

    // Google Phone Number Hint sheet ("Choose a phone number") after fresh install
    private final By choosePhoneNumberTitle = byText("Choose a phone number");
    private final By closeHintByDesc = byAccessibilityId("Close");
    private final By closeHintByDescCancel = byAccessibilityId("Cancel");
    private final By closeHintImageButton = By.xpath(
            "//*[contains(@text,'Choose a phone number')]/ancestor::*[1]"
                    + "//android.widget.ImageButton"
                    + " | //*[contains(@content-desc,'Close') or contains(@content-desc,'close')"
                    + " or contains(@content-desc,'Cancel')]");

    private final By mobileNumberField = By.xpath(
            "//android.widget.EditText[contains(@text,'+91') or contains(@hint,'Mobile') "
                    + "or contains(@text,'Mobile Number')]");
    private final By mobileNumberFallback = byClassName("android.widget.EditText");
    private final By sendOtpButton = byText("Send OTP");
    private final By loginHeadline = byText("Login to unlock");

    public LoginScreen() {
        super();
    }

    public boolean isDisplayedOnScreen() {
        return isDisplayed(loginHeadline)
                || isDisplayed(sendOtpButton)
                || isPresent(choosePhoneNumberTitle);
    }

    /** Clicks UPDATE on the Play services dialog before using the mobile field. */
    public LoginScreen dismissPlayServicesUpdateIfPresent() {
        if (isPresent(updatePlayServicesTitle) || isPresent(updatePlayServicesButton)) {
            click(updatePlayServicesButton);
            LOGGER.info("Tapped UPDATE before entering mobile number");
        }
        return this;
    }

    /**
     * Dismisses the Google "Choose a phone number" bottom sheet so we can type
     * the test mobile number ourselves (does not pick the emulator hint number).
     */
    public LoginScreen dismissGooglePhoneNumberPickerIfPresent() {
        if (!isPresent(choosePhoneNumberTitle)) {
            return this;
        }
        LOGGER.info("Google 'Choose a phone number' sheet detected — dismissing");
        if (clickIfPresent(closeHintByDesc)
                || clickIfPresent(closeHintByDescCancel)
                || clickIfPresent(closeHintImageButton)) {
            LOGGER.info("Dismissed phone number picker via Close");
        } else {
            pressBack();
            LOGGER.info("Dismissed phone number picker via Back");
        }
        return this;
    }

    /** Clears any blocking overlays on the login screen. */
    public LoginScreen dismissBlockingDialogs() {
        dismissPlayServicesUpdateIfPresent();
        dismissGooglePhoneNumberPickerIfPresent();
        return this;
    }

    public LoginScreen enterMobileNumber(String mobileNumber) {
        dismissBlockingDialogs();
        By field = isPresent(mobileNumberField) ? mobileNumberField : mobileNumberFallback;
        typeInto(field, mobileNumber);
        return this;
    }

    public OtpScreen tapSendOtp() {
        hideKeyboard();
        click(sendOtpButton);
        LOGGER.info("Tapped Send OTP");
        return new OtpScreen();
    }

    /** Dismiss overlays → Mobile → Send OTP. */
    public OtpScreen requestOtp(String mobileNumber) {
        enterMobileNumber(mobileNumber);
        return tapSendOtp();
    }
}
