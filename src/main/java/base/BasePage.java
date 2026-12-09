package base;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.WaitUtil;

public abstract class BasePage {
    protected final WebDriver driver;
    private final WaitUtil wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtil(driver);
    }

    protected void enterText(By locator, String text) {
        WebElement element = wait.untilVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected void click(By locator) {
        wait.untilClickable(locator).click();
    }

    protected String readText(By locator) {
        return wait.untilVisible(locator).getText();
    }

    protected void waitForText(By locator, String text) {
        wait.untilTextPresent(locator, text);
    }
}
