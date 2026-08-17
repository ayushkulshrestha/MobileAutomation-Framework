package com.qa.mobile.screens;

import org.openqa.selenium.By;

/**
 * Handles Android runtime permission dialogs after OTP / login.
 * Dominos shows: "Allow Domino's to access this device's location?"
 * with "Allow only while using the app" / "Deny".
 */
public class PermissionDialog extends BaseScreen {

    // Exact label from the Android 10 location dialog on the emulator screenshot
    private final By allowOnlyWhileUsingApp = byExactText("Allow only while using the app");
    private final By whileUsingTheApp = byText("While using the app");
    private final By alwaysAllow = byText("Always allow");
    private final By allowAllTheTime = byText("Allow all the time");
    private final By allow = byExactText("Allow");

    public PermissionDialog() {
        super();
    }

    /**
     * Taps "Allow only while using the app" (preferred), with fallbacks for
     * other Android versions. Safe no-op if no dialog is shown.
     */
    public void allowWhileUsingAppIfPresent() {
        if (clickIfPresent(allowOnlyWhileUsingApp)
                || clickIfPresent(whileUsingTheApp)
                || clickIfPresent(alwaysAllow)
                || clickIfPresent(allowAllTheTime)
                || clickIfPresent(allow)) {
            LOGGER.info("Tapped location permission: Allow while using the app");
        } else {
            LOGGER.info("Location permission dialog not shown");
        }
    }

    /** @deprecated use {@link #allowWhileUsingAppIfPresent()} */
    public void allowAlwaysIfPresent() {
        allowWhileUsingAppIfPresent();
    }
}
