package tests;

import base.BaseTest;
import com.fasterxml.jackson.databind.JsonNode;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.RetryAnalyzer;

public class LoginTest extends BaseTest {
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void shouldSignInAndDisplayCategories() {
        JsonNode appConfig = ConfigReader.readJson("config.json");
        JsonNode loginData = ConfigReader.readJson("testdata/login.json");
        String baseUrl = ConfigReader.getJsonString(appConfig, "baseUrl");
        String username = ConfigReader.getJsonString(loginData, "username");
        String password = ConfigReader.getJsonString(loginData, "password");

        HomePage homePage = new LoginPage(getDriver())
                .open(baseUrl)
                .signIn(username, password);

        Assert.assertEquals(homePage.getCategoriesHeading(), "Categories",
                "The Categories heading should be visible after sign-in.");
        logger.info("Verified Categories heading after successful sign-in");
    }
}
