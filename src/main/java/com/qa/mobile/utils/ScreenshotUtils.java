package com.qa.mobile.utils;

import com.qa.mobile.config.ConfigManager;
import com.qa.mobile.driver.AppiumDriverManager;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Captures a screenshot and returns its path, used mainly on test failure. */
public final class ScreenshotUtils {

    private ScreenshotUtils() {
    }

    public static String capture(String testName) {
        try {
            TakesScreenshot ts = AppiumDriverManager.getDriver();
            File source = ts.getScreenshotAs(OutputType.FILE);

            String folder = ConfigManager.getInstance().screenshotOnFailurePath();
            new File(folder).mkdirs();

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = testName + "_" + timestamp + ".png";
            File destination = new File(folder + fileName);

            FileUtils.copyFile(source, destination);
            return destination.getPath();
        } catch (IOException e) {
            // A failed screenshot should never mask the original test failure.
            return null;
        }
    }
}
