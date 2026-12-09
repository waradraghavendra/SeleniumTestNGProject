package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {
    private static final By CATEGORIES_HEADING = By.xpath("//h2[normalize-space()='Categories']");
    private static final By DROPDOWN_LINK = By.linkText("Dropdown");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public String getCategoriesHeading() {
        return readText(CATEGORIES_HEADING);
    }

    public DropdownPage openDropdownCategory() {
        click(DROPDOWN_LINK);
        return new DropdownPage(driver);
    }
}
