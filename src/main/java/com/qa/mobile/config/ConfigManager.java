package com.qa.mobile.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Single source of truth for all runtime configuration.
 * <p>
 * Loads defaults from {@code config.properties} on the classpath, then lets
 * any value be overridden via a {@code -D} system property (e.g. from the
 * Maven Surefire config in pom.xml, or directly on the mvn command line).
 * This is the same "environment / brand / country as parameters" pattern
 * used in our existing API framework, generalised to any config key.
 */
public final class ConfigManager {

    private static final Properties PROPERTIES = new Properties();
    private static ConfigManager instance;

    private ConfigManager() {
        try (InputStream in = ConfigManager.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties not found on classpath");
            }
            PROPERTIES.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    public static synchronized ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }

    /** Returns a config value; a matching -D system property always wins. */
    public String get(String key) {
        String override = System.getProperty(key);
        return (override != null && !override.isBlank()) ? override : PROPERTIES.getProperty(key);
    }

    public int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    // Convenience typed accessors for the values used across the framework
    public String appiumServerUrl()   { return get("appiumServerUrl"); }
    public String platformName()      { return get("platformName"); }
    public String platformVersion()   { return get("platformVersion"); }
    public String deviceName()        { return get("deviceName"); }
    public String avd()               { return get("avd"); }
    public String automationName()    { return get("automationName"); }
    public String appPath()           { return get("appPath"); }
    public String appPackage()        { return get("appPackage"); }
    public String appActivity()       { return get("appActivity"); }
    public boolean noReset()          { return getBoolean("noReset"); }
    public boolean fullReset()        { return getBoolean("fullReset"); }
    public int newCommandTimeout()    { return getInt("newCommandTimeout"); }
    public int explicitWaitSeconds()  { return getInt("explicitWaitSeconds"); }
    public int adbExecTimeoutMs()     { return getInt("adbExecTimeoutMs"); }
    public int avdReadyTimeoutMs()    { return getInt("avdReadyTimeoutMs"); }
    public String testUserPhoneOrEmail() { return get("testUserPhoneOrEmail"); }
    public String testUserOtp()       { return get("testUserOtp"); }
    public String deliveryLocation()  { return get("deliveryLocation"); }
    public String extentReportPath()  { return get("extentReportPath"); }
    public String screenshotOnFailurePath() { return get("screenshotOnFailurePath"); }

    /**
     * Number of retries for a failed test, as a QA-controlled parameter.
     * Defaults to the value in config.properties ("retryCount"), but QA can
     * override it per run without touching code, e.g.:
     *   mvn clean test -DretryCount=2
     * A value of 0 disables retries entirely.
     */
    public int maxRetryCount() {
        return getInt("retryCount");
    }
}
