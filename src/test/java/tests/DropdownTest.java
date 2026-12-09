package tests;

import base.BaseTest;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.DropdownPage;
import pages.HomePage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.RetryAnalyzer;

public class DropdownTest extends BaseTest {
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void shouldSelectVueFromSingleSelectDropdown() {
        JsonNode dropdownData = ConfigReader.readJson("testdata/dropdown.json");
        String option = ConfigReader.getJsonString(dropdownData, "singleSelectOption");
        DropdownPage dropdownPage = openDropdownAfterLogin();

        dropdownPage.selectSingleOption(option);

        Assert.assertTrue(dropdownPage.getSelectedValue().contains(option),
                "The single-select dropdown should show " + option);
    }

    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void shouldConfirmGermanyAndIndiaFromMultiSelectDropdown() {
        JsonNode dropdownData = ConfigReader.readJson("testdata/dropdown.json");
        List<String> countries = ConfigReader.getJsonStringList(dropdownData, "multiSelectOptions");
        DropdownPage dropdownPage = openDropdownAfterLogin();

        dropdownPage.selectAndConfirmCountries(countries);

        String confirmedCountries = dropdownPage.getConfirmedCountries();
        for (String country : countries) {
            Assert.assertTrue(confirmedCountries.contains(country),
                    "Confirmed countries should include " + country);
        }
    }

    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void shouldSearchAndSelectBananaFromAutocomplete() {
        JsonNode dropdownData = ConfigReader.readJson("testdata/dropdown.json");
        String query = ConfigReader.getJsonString(dropdownData, "autocompleteQuery");
        String fruit = ConfigReader.getJsonString(dropdownData, "autocompleteOption");
        DropdownPage dropdownPage = openDropdownAfterLogin();

        dropdownPage.searchAndSelectFruit(query, fruit);
        dropdownPage.waitForSelectedFruit(fruit);

        Assert.assertTrue(dropdownPage.getSelectedFruit().contains(fruit),
                "The selected fruit should be " + fruit);

                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
    }

    private DropdownPage openDropdownAfterLogin() {
        JsonNode appConfig = ConfigReader.readJson("config.json");
        JsonNode loginData = ConfigReader.readJson("testdata/login.json");
        HomePage homePage = new LoginPage(getDriver())
                .open(ConfigReader.getJsonString(appConfig, "baseUrl"))
                .signIn(
                        ConfigReader.getJsonString(loginData, "username"),
                        ConfigReader.getJsonString(loginData, "password"));

        Assert.assertEquals(homePage.getCategoriesHeading(), "Categories",
                "Categories should be visible after sign-in.");
        return homePage.openDropdownCategory();
    }
}
