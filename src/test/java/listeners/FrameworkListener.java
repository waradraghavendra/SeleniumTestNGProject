package listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.HasCapabilities;
import org.testng.IAnnotationTransformer;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.annotations.ITestAnnotation;
import utils.ConfigReader;
import utils.DriverManager;
import utils.RetryAnalyzer;
import utils.ScreenshotUtil;

public class FrameworkListener implements ITestListener, IAnnotationTransformer {
    private static final Logger LOGGER = LoggerFactory.getLogger(FrameworkListener.class);
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();
    private static volatile ExtentReports extent;
    private static volatile boolean browserVersionRecorded;

    @Override
    public void transform(ITestAnnotation annotation, Class testClass,
                          Constructor testConstructor, Method testMethod) {
        if (annotation.getRetryAnalyzerClass() == null) {
            annotation.setRetryAnalyzer(RetryAnalyzer.class);
        }
    }

    @Override
    public void onStart(ITestContext context) {
        if (extent == null) {
            synchronized (FrameworkListener.class) {
                if (extent == null) {
                    Path reportPath = Path.of("target", "extent-reports", "extent-report.html").toAbsolutePath();
                    try {
                        Files.createDirectories(reportPath.getParent());
                    } catch (IOException e) {
                        throw new IllegalStateException("Could not create Extent report directory.", e);
                    }
                    ExtentSparkReporter reporter = new ExtentSparkReporter(reportPath.toString());
                    reporter.config().setDocumentTitle("Selenium Automation Results");
                    reporter.config().setReportName("Scripted QA Login Suite");
                    extent = new ExtentReports();
                    extent.attachReporter(reporter);
                    extent.setSystemInfo("OS", System.getProperty("os.name"));
                    extent.setSystemInfo("Architecture", System.getProperty("os.arch"));
                    extent.setSystemInfo("User", System.getProperty("user.name"));
                    extent.setSystemInfo("Java Version", System.getProperty("java.version"));
                    extent.setSystemInfo("Browser", ConfigReader.getProperty("browser"));
                    extent.setSystemInfo("App URL",
                            ConfigReader.getJsonString(ConfigReader.readJson("config.json"), "baseUrl"));
                    extent.setSystemInfo("Environment", ConfigReader.getProperty("environment"));
                }
            }
        }
    }

    @Override
    public void onTestStart(ITestResult result) {
        recordBrowserVersion();
        ExtentTest test = extent.createTest(result.getMethod().getMethodName());
        test.assignCategory(result.getTestContext().getSuite().getName());
        CURRENT_TEST.set(test);
        LOGGER.info("Starting test {}", result.getName());
    }

    private static void recordBrowserVersion() {
        if (browserVersionRecorded) {
            return;
        }
        synchronized (FrameworkListener.class) {
            if (!browserVersionRecorded) {
                Capabilities capabilities = ((HasCapabilities) DriverManager.getDriver()).getCapabilities();
                String browserVersion = capabilities.getBrowserVersion();
                if (browserVersion == null || browserVersion.isBlank()) {
                    throw new IllegalStateException("The WebDriver did not provide a browser version.");
                }
                extent.setSystemInfo("Browser Version", browserVersion);
                browserVersionRecorded = true;
            }
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        currentTest().pass("Test passed");
        CURRENT_TEST.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = currentTest();
        Throwable failure = result.getThrowable();
        if (failure == null) {
            test.fail("Test failed");
        } else {
            test.fail(failure);
        }
        try {
            Path screenshot = ScreenshotUtil.capture(DriverManager.getDriver(), result.getName());
            test.addScreenCaptureFromPath(screenshot.toString(), "Failure screenshot");
            LOGGER.info("Saved failure screenshot to {}", screenshot);
        } catch (IOException | IllegalStateException | org.openqa.selenium.WebDriverException e) {
            LOGGER.error("Could not capture screenshot for {}", result.getName(), e);
            test.info("Screenshot capture failed: " + e.getMessage());
        }
        CURRENT_TEST.remove();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        Throwable failure = result.getThrowable();
        if (failure == null) {
            currentTest().skip("Test skipped");
        } else {
            currentTest().skip(failure);
        }
        CURRENT_TEST.remove();
    }

    @Override
    public void onFinish(ITestContext context) {
        extent.flush();
    }

    private static ExtentTest currentTest() {
        ExtentTest test = CURRENT_TEST.get();
        if (test == null) {
            throw new IllegalStateException("No Extent test is bound to the current thread.");
        }
        return test;
    }
}
