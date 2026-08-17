package com.qa.mobile.screens;

import org.openqa.selenium.By;

/**
 * First screen shown on app launch. Dominos often lands directly on the
 * mobile-number login screen; this class handles optional OS permission
 * prompts and the Google Play services update dialog before login.
 */
public class SplashScreen extends BaseScreen {

    private final By whileUsingTheApp = byText("While using the app");
    private final By allowButton = byExactText("Allow");
    private final By updatePlayServicesButton = byExactText("UPDATE");
    private final By updatePlayServicesTitle = byText("Update Google Play services");
    private final By loginHeadline = byText("Login to unlock");

    public SplashScreen() {
        super();
    }

    /** Dismisses the OS location-permission dialog if it appears; safe no-op otherwise. */
    public SplashScreen acceptLocationPermissionIfPresent() {
        if (clickIfPresent(whileUsingTheApp) || clickIfPresent(allowButton)) {
            LOGGER.info("Location permission dialog accepted");
        } else {
            LOGGER.info("Location permission dialog not shown, continuing");
        }
        return this;
    }

    /**
     * Taps UPDATE on the "Update Google Play services" system dialog that
     * blocks the login screen. Must run before interacting with the mobile field.
     */
    public SplashScreen dismissPlayServicesUpdateIfPresent() {
        if (isPresent(updatePlayServicesTitle) || isPresent(updatePlayServicesButton)) {
            click(updatePlayServicesButton);
            LOGGER.info("Tapped UPDATE on Google Play services dialog");
        } else {
            LOGGER.info("Google Play services update dialog not shown");
        }
        return this;
    }

    public boolean isLoginEntryPointDisplayed() {
        return isPresent(loginHeadline)
                || isPresent(byText("Mobile Number"))
                || isPresent(updatePlayServicesTitle)
                || isPresent(byText("Choose a phone number"));
    }

    public LoginScreen goToLogin() {
        dismissPlayServicesUpdateIfPresent();
        return new LoginScreen().dismissGooglePhoneNumberPickerIfPresent();
    }
}