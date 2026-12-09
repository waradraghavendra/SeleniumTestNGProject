package pages;

import base.BasePage;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class DropdownPage extends BasePage {
    private static final By SINGLE_SELECT_TRIGGER =
            By.xpath("//label[normalize-space()='Single Select Dropdown']/following-sibling::div//button");
    private static final By MULTI_SELECT_TRIGGER =
            By.xpath("//label[normalize-space()='Multi Select Dropdown']/following-sibling::div//button");
    private static final By CONFIRM_SELECTION =
            By.xpath("//button[normalize-space()='Confirm Selection']");
    private static final By CONFIRMED_COUNTRIES =
            By.xpath("//p[normalize-space()='Confirmed Countries:']/following-sibling::div");
    private static final By AUTOCOMPLETE_INPUT = By.cssSelector("input[placeholder='Type to search...']");
    private static final By SELECTED_FRUIT =
            By.xpath("//p[contains(normalize-space(), 'Selected Fruit:')]");

    public DropdownPage(WebDriver driver) {
        super(driver);
    }

    public void selectSingleOption(String option) {
        click(SINGLE_SELECT_TRIGGER);
        click(optionLocator(option));
    }

    public void selectAndConfirmCountries(List<String> countries) {
        click(MULTI_SELECT_TRIGGER);
        for (String country : countries) {
            click(By.xpath("//li[.//span[normalize-space()=" + xpathLiteral(country) + "]]"));
        }
        click(CONFIRM_SELECTION);
    }

    public void searchAndSelectFruit(String query, String fruit) {
        enterText(AUTOCOMPLETE_INPUT, query);
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        click(optionLocator(fruit));
    }

    public String getSelectedValue() {
        return readText(By.xpath("//label[normalize-space()='Single Select Dropdown']/following-sibling::div//button"));
    }

    public String getConfirmedCountries() {
        return readText(CONFIRMED_COUNTRIES);
    }

    public String getSelectedFruit() {
        waitForText(SELECTED_FRUIT, "Selected Fruit:");
        return readText(SELECTED_FRUIT);
    }

    public void waitForSelectedFruit(String fruit) {
        waitForText(SELECTED_FRUIT, fruit);
    }

    private static By optionLocator(String option) {
        return By.xpath("//li[normalize-space()=" + xpathLiteral(option) + "]");
    }

    private static String xpathLiteral(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }
        String[] parts = value.split("'", -1);
        StringBuilder literal = new StringBuilder("concat(");
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                literal.append(", \"'\", ");
            }
            literal.append("'").append(parts[i]).append("'");
        }
        return literal.append(")").toString();
    }
}
