package com.qa.mobile.base;

import com.qa.mobile.driver.AppiumDriverManager;
import com.qa.mobile.reporting.ExtentManager;
import com.qa.mobile.screens.SplashScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Every test class extends this. Starts a fresh app session before each
 * test method and closes it after - keeping tests independent of each
 * other (no shared app state leaking between tests), and always releases
 * the driver even if a test fails, via @AfterMethod.
 */
public abstract class BaseTest {

    protected static final Logger LOGGER = LogManager.getLogger(BaseTest.class);

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        AppiumDriverManager.initDriver();
        LOGGER.info("Driver initialized, app launched");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        AppiumDriverManager.quitDriver();
        ExtentManager.unload();
        LOGGER.info("Driver session closed");
    }

    /** Convenience starting point for tests that begin from the splash screen. */
    protected SplashScreen launchApp() {
        return new SplashScreen();
    }
}
