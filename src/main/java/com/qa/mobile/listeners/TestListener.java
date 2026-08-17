package com.qa.mobile.listeners;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.qa.mobile.reporting.ExtentManager;
import com.qa.mobile.utils.ScreenshotUtils;
import org.testng.IRetryAnalyzer;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Registered via testng.xml &lt;listeners&gt;. Keeps all Extent/report
 * plumbing out of the test classes themselves, so OrderPlacementTest only
 * contains business flow steps - not reporting boilerplate.
 * <p>
 * Also makes retry attempts (see {@link RetryAnalyzer}) visible in the
 * report instead of silently hiding them - a test that only passes on the
 * 2nd attempt still shows both attempts, per the flaky-test strategy
 * ("retry outcome is recorded, not silently hidden").
 */
public class TestListener implements ITestListener {

    @Override
    public void onTestStart(ITestResult result) {
        ExtentManager.startTest(result.getMethod().getMethodName(), result.getMethod().getDescription());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        int attempt = attemptNumber(result);
        if (attempt > 1) {
            ExtentManager.getTest().log(Status.PASS,
                    "Test passed on retry attempt " + attempt + " (previous attempt(s) had failed)");
        } else {
            ExtentManager.getTest().log(Status.PASS, "Test completed successfully");
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        RetryAnalyzer retryAnalyzer = getRetryAnalyzer(result);
        int attempt = attemptNumber(result);
        boolean willRetry = retryAnalyzer != null
                && retryAnalyzer.getAttemptsSoFar() < retryAnalyzer.getMaxRetryCount();

        String label = willRetry
                ? "Attempt " + attempt + " failed - will retry"
                : "Attempt " + attempt + " failed - retries exhausted, marking as FAILED";

        ExtentManager.getTest().log(Status.WARNING, label);

        String screenshotPath = ScreenshotUtils.capture(
                result.getMethod().getMethodName() + "_attempt" + attempt);
        if (screenshotPath != null) {
            try {
                ExtentManager.getTest().fail(result.getThrowable(),
                        MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
            } catch (Exception e) {
                ExtentManager.getTest().fail(result.getThrowable());
            }
        } else {
            ExtentManager.getTest().fail(result.getThrowable());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentManager.getTest().log(Status.SKIP, "Test skipped: " +
                (result.getThrowable() != null ? result.getThrowable().getMessage() : "no reason given"));
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.flush();
    }

    private RetryAnalyzer getRetryAnalyzer(ITestResult result) {
        IRetryAnalyzer analyzer = result.getMethod().getRetryAnalyzer(result);
        return (analyzer instanceof RetryAnalyzer) ? (RetryAnalyzer) analyzer : null;
    }

    /** 1-based attempt number: attemptsSoFar (already-used retries) + 1 for the current try. */
    private int attemptNumber(ITestResult result) {
        RetryAnalyzer analyzer = getRetryAnalyzer(result);
        return analyzer != null ? analyzer.getAttemptsSoFar() + 1 : 1;
    }
}

