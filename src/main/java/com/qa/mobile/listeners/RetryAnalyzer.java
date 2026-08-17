package com.qa.mobile.listeners;

import com.qa.mobile.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retries a failed test up to {@code retryCount} times (config.properties,
 * overridable via {@code -DretryCount=N}) before it's reported as a final
 * failure.
 * <p>
 * TestNG creates ONE instance of this class per test method and reuses it
 * across that method's retry attempts, so {@code attemptsSoFar} correctly
 * tracks retries per-method rather than leaking across different tests.
 * <p>
 * This does not decide WHY a test failed (product bug vs. environment
 * hiccup vs. flaky test design, per the Part 1 flaky-test strategy) - it
 * only decides whether to give it another attempt. Every attempt, pass or
 * fail, is still logged to the Extent report (see {@link TestListener}), so
 * a test that only passes on retry is visible, not silently green.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger LOGGER = LogManager.getLogger(RetryAnalyzer.class);

    private int attemptsSoFar = 0;
    private final int maxRetryCount = ConfigManager.getInstance().maxRetryCount();

    @Override
    public boolean retry(ITestResult result) {
        if (attemptsSoFar < maxRetryCount) {
            attemptsSoFar++;
            LOGGER.warn("Test '{}' failed - retrying (attempt {} of {} retries allowed)",
                    result.getMethod().getMethodName(), attemptsSoFar, maxRetryCount);
            return true;
        }
        return false;
    }

    public int getAttemptsSoFar() {
        return attemptsSoFar;
    }

    public int getMaxRetryCount() {
        return maxRetryCount;
    }
}
