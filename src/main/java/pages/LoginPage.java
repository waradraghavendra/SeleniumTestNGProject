package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    private static final By USERNAME = By.cssSelector("input[placeholder='Username']");
    private static final By PASSWORD = By.cssSelector("input[placeholder='Password']");
    private static final By SIGN_IN = By.xpath("//button[normalize-space()='Sign In']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open(String baseUrl) {
        driver.get(baseUrl);
        return this;
    }

    public HomePage signIn(String username, String password) {
        enterText(USERNAME, username);
        enterText(PASSWORD, password);
        click(SIGN_IN);
        return new HomePage(driver);
    }
}
