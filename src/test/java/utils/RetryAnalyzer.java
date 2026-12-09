package utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class RetryAnalyzer implements IRetryAnalyzer {
    private static final Logger LOGGER = LoggerFactory.getLogger(RetryAnalyzer.class);
    private int retryAttempts;

    @Override
    public synchronized boolean retry(ITestResult result) {
        int maxRetries = ConfigReader.getInt("retryCount");
        if (retryAttempts >= maxRetries) {
            return false;
        }
        retryAttempts++;
        LOGGER.warn("Retrying {} (attempt {} of {})",
                result.getName(), retryAttempts, maxRetries);
        return true;
    }
}
