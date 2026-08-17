package com.qa.mobile.driver;

import com.qa.mobile.config.ConfigManager;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

/**
 * Creates and tears down the AndroidDriver session.
 * <p>
 * Boots / waits for the emulator ourselves (absolute SDK paths) before asking
 * Appium for a session. We deliberately do <b>not</b> pass {@code appium:avd}
 * — Appium's AVD auto-launch races with {@code -delay-adb} and fails with a
 * hard-coded 10s {@code wait-for-device} timeout.
 */
public final class AppiumDriverManager {

    private static final Logger LOGGER = LogManager.getLogger(AppiumDriverManager.class);
    private static final ThreadLocal<AndroidDriver> DRIVER = new ThreadLocal<>();

    private AppiumDriverManager() {
    }

    public static AndroidDriver getDriver() {
        AndroidDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("Driver not initialized for this thread. Call initDriver() first.");
        }
        return driver;
    }

    public static void initDriver() {
        ConfigManager config = ConfigManager.getInstance();

        // 1) Make sure a responsive emulator exists BEFORE talking to Appium
        String udidOverride = firstNonBlank(System.getProperty("udid"), config.get("udid"));
        String udid = udidOverride != null && !udidOverride.isBlank()
                ? udidOverride
                : EmulatorBootstrap.ensureReady(config.avd());

        // Fresh install every TestNG run: uninstall existing Dominos build,
        // install apps/dominos.apk, then launch the configured activity.
        String apkPath = resolveAppPath(config.appPath());
        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName(config.platformName())
                .setPlatformVersion(config.platformVersion())
                .setDeviceName(config.deviceName())
                .setUdid(udid)
                .setAutomationName(config.automationName())
                .setApp(apkPath)
                .setNoReset(config.noReset())
                .setFullReset(config.fullReset())
                .setEnforceAppInstall(true)
                .setNewCommandTimeout(Duration.ofSeconds(config.newCommandTimeout()))
                .setAdbExecTimeout(Duration.ofMillis(config.adbExecTimeoutMs()))
                .amend("appium:adbExecTimeout", config.adbExecTimeoutMs())
                .amend("appium:disableWindowAnimation", true)
                .amend("appium:skipLogcatCapture", true)
                .amend("appium:ignoreHiddenApiPolicyError", true)
                .amend("appium:autoLaunch", true)
                .setAutoGrantPermissions(true);

        if (config.appPackage() != null && !config.appPackage().isBlank()) {
            options.setAppPackage(config.appPackage());
            options.setAppActivity(config.appActivity());
            options.setAppWaitActivity("*");
            options.setAppWaitDuration(Duration.ofSeconds(60));
        }

        try {
            LOGGER.info(
                    "Creating Appium session (fresh install={}) udid='{}' apk='{}' package='{}' activity='{}'",
                    config.fullReset(), udid, apkPath, config.appPackage(), config.appActivity());
            AndroidDriver driver = new AndroidDriver(new URL(config.appiumServerUrl()), options);
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
            DRIVER.set(driver);
            LOGGER.info("Appium session started; Dominos launched from fresh APK install");
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid Appium server URL: " + config.appiumServerUrl(), e);
        }
    }

    private static String resolveAppPath(String configuredPath) {
        File app = new File(configuredPath);
        if (!app.exists()) {
            throw new IllegalStateException(
                    "APK not found at '" + app.getAbsolutePath() + "'. " +
                    "Place the Dominos .apk under /apps or override with -DappPath=<path>.");
        }
        return app.getAbsolutePath();
    }

    private static String firstNonBlank(String a, String b) {
        if (a != null && !a.isBlank()) {
            return a;
        }
        if (b != null && !b.isBlank()) {
            return b;
        }
        return null;
    }

    public static void quitDriver() {
        AndroidDriver driver = DRIVER.get();
        if (driver != null) {
            driver.quit();
            DRIVER.remove();
            LOGGER.info("Appium session closed");
        }
    }
}
