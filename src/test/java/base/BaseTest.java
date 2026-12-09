package base;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import utils.ConfigReader;
import utils.DriverManager;

public abstract class BaseTest {
    protected final Logger logger = LoggerFactory.getLogger(getClass());

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        WebDriver driver = DriverManager.createDriver();
        if (ConfigReader.getBoolean("headless")) {
            driver.manage().window().setSize(new Dimension(1920, 1080));
        } else {
            driver.manage().window().maximize();
        }
        logger.info("Started {} WebDriver on thread {}",
                ConfigReader.getProperty("browser"), Thread.currentThread().getId());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
        logger.info("Closed WebDriver on thread {}", Thread.currentThread().getId());
    }

    protected WebDriver getDriver() {
        return DriverManager.getDriver();
    }
}
