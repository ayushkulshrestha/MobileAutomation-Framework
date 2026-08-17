package com.qa.mobile.screens;

import com.qa.mobile.config.ConfigManager;
import com.qa.mobile.driver.AppiumDriverManager;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Common, reusable actions shared by every screen object - the mobile
 * equivalent of the click()/sendKeys() helpers already used in the
 * Selenium base utils. Every *Screen class extends this instead of
 * repeating waits/click/sendKeys logic.
 */
public abstract class BaseScreen {

    protected static final Logger LOGGER = LogManager.getLogger(BaseScreen.class);
    protected final AndroidDriver driver;
    protected final WebDriverWait wait;

    protected BaseScreen() {
        this.driver = AppiumDriverManager.getDriver();
        this.wait = new WebDriverWait(driver,
                Duration.ofSeconds(ConfigManager.getInstance().explicitWaitSeconds()));
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void click(By locator) {
        waitForClickable(locator).click();
        LOGGER.info("Clicked element: {}", locator);
    }

    protected void sendKeys(By locator, String text) {
        WebElement element = waitForVisible(locator);
        element.click();
        element.clear();
        element.sendKeys(text);
        LOGGER.info("Entered '{}' into element: {}", text, locator);
    }

    /** Types without clearing first — useful when the field already has a country code like +91. */
    protected void typeInto(By locator, String text) {
        WebElement element = waitForVisible(locator);
        element.click();
        element.sendKeys(text);
        LOGGER.info("Typed '{}' into element: {}", text, locator);
    }

    protected String getText(By locator) {
        return waitForVisible(locator).getText();
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waitForVisible(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected List<WebElement> findAll(By locator) {
        wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        return driver.findElements(locator);
    }

    /**
     * Swipes up on screen - used for scrolling through search results / menus.
     * Uses the UiAutomator2 "mobile: swipeGesture" extension.
     */
    protected void swipeUp() {
        Dimension size = driver.manage().window().getSize();
        Map<String, Object> params = Map.of(
                "left", (int) (size.width * 0.2),
                "top", (int) (size.height * 0.25),
                "width", (int) (size.width * 0.6),
                "height", (int) (size.height * 0.5),
                "direction", "up",
                "percent", 0.75
        );
        driver.executeScript("mobile: swipeGesture", params);
    }

    protected boolean isPresent(By locator) {
        try {
            return !driver.findElements(locator).isEmpty()
                    && driver.findElement(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /** Clicks the element if it is visible within a short timeout; otherwise no-ops. */
    protected boolean clickIfPresent(By locator) {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(2));
            shortWait.until(ExpectedConditions.elementToBeClickable(locator)).click();
            LOGGER.info("Clicked optional element: {}", locator);
            return true;
        } catch (Exception e) {
            LOGGER.info("Optional element not present, skipping: {}", locator);
            return false;
        }
    }

    protected void hideKeyboard() {
        try {
            driver.hideKeyboard();
        } catch (Exception e) {
            LOGGER.debug("Keyboard already hidden or not dismissible");
        }
    }

    /**
     * Scrolls until an element containing the given text is visible, then returns its locator.
     * Uses UiScrollable (works across RecyclerView / ScrollView).
     */
    protected By scrollToText(String text) {
        return AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView("
                        + "new UiSelector().textContains(\"" + text + "\"))");
    }

    protected void swipeUntilVisible(By locator, int maxSwipes) {
        for (int i = 0; i < maxSwipes; i++) {
            if (isPresent(locator)) {
                return;
            }
            swipeUp();
        }
        waitForVisible(locator);
    }

    /** Presses the Android hardware/soft back key - useful for closing dialogs, keyboards. */
    protected void pressBack() {
        driver.pressKey(new KeyEvent(AndroidKey.BACK));
    }

    /** Convenience wrapper so screens can build accessibility-id locators consistently. */
    protected By byAccessibilityId(String id) {
        return AppiumBy.accessibilityId(id);
    }

    protected By byResourceId(String id) {
        return AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"" + id + "\")");
    }

    protected By byText(String text) {
        return AppiumBy.androidUIAutomator("new UiSelector().textContains(\"" + text + "\")");
    }

    protected By byExactText(String text) {
        return AppiumBy.androidUIAutomator("new UiSelector().text(\"" + text + "\")");
    }

    protected By byClassName(String className) {
        return AppiumBy.className(className);
    }
}
