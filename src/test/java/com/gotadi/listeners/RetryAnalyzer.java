package com.gotadi.listeners;

import com.microsoft.playwright.TimeoutError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Chính sách retry: tối đa 1 lần, chỉ retry TimeoutError, tuyệt đối không retry AssertionError.
 */
public class RetryAnalyzer implements IRetryAnalyzer {
    private static final Logger log = LoggerFactory.getLogger(RetryAnalyzer.class);
    public static final int MAX_RETRY_COUNT = 1;

    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount >= MAX_RETRY_COUNT) {
            return false;
        }
        Throwable cause = result.getThrowable();
        if (shouldRetry(cause)) {
            retryCount++;
            log.warn("Retry lần {} cho test '{}' do TimeoutError", retryCount, result.getName());
            return true;
        }
        return false;
    }

    public static boolean shouldRetry(Throwable throwable) {
        if (throwable == null || throwable instanceof AssertionError) {
            return false;
        }
        return throwable instanceof TimeoutError;
    }
}
