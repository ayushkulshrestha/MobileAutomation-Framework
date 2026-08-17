package com.qa.mobile.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.qa.mobile.config.ConfigManager;

import java.io.File;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Wraps ExtentReports so the whole framework shares ONE report instance
 * (thread-safe singleton).
 * <p>
 * Test nodes are keyed by method name in {@code TEST_NODES} rather than
 * created fresh every time: when {@link com.qa.mobile.listeners.RetryAnalyzer}
 * triggers a retry, TestNG re-invokes the test method (and therefore
 * {@code onTestStart} again). Reusing the same node means every attempt for
 * that test is logged into ONE section of the report - showing full retry
 * history - instead of the report showing the same test multiple times.
 */
public final class ExtentManager {

    private static ExtentReports extentReports;
    private static final Map<String, ExtentTest> TEST_NODES = new ConcurrentHashMap<>();
    private static final ThreadLocal<String> CURRENT_TEST_KEY = new ThreadLocal<>();

    private ExtentManager() {
    }

    public static synchronized ExtentReports getInstance() {
        if (extentReports == null) {
            String reportPath = ConfigManager.getInstance().extentReportPath();
            new File(reportPath).getParentFile().mkdirs();

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
            sparkReporter.config().setTheme(Theme.STANDARD);
            sparkReporter.config().setDocumentTitle("Dominos Mobile Automation Report");
            sparkReporter.config().setReportName("Order Placement - Regression Run");

            extentReports = new ExtentReports();
            extentReports.attachReporter(sparkReporter);
            extentReports.setSystemInfo("Platform", "Android");
            extentReports.setSystemInfo("Automation Tool", "Appium");
            extentReports.setSystemInfo("Framework", "Java + TestNG + Maven");
            extentReports.setSystemInfo("Application", "Dominos");
            extentReports.setSystemInfo("Max Retries on Failure",
                    String.valueOf(ConfigManager.getInstance().maxRetryCount()));
        }
        return extentReports;
    }

    public static void startTest(String testName, String description) {
        TEST_NODES.computeIfAbsent(testName, name -> getInstance().createTest(name, description));
        CURRENT_TEST_KEY.set(testName);
    }

    public static ExtentTest getTest() {
        return TEST_NODES.get(CURRENT_TEST_KEY.get());
    }

    public static void flush() {
        if (extentReports != null) {
            extentReports.flush();
        }
    }

    public static void unload() {
        CURRENT_TEST_KEY.remove();
    }
}

