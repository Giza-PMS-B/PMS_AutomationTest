package POM.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import utils.*;
import org.testng.Assert;

public class HomePage {

    private By welcomeHeader = By.xpath("//h1[@class='welcome-title']");
    private By languageButton = By.xpath("//button[@class='language-btn']");
    private By getStartedButton = By.xpath("//button[@class='get-started-btn']");

    public HomePage navigateToHomePage(String baseUrl) {
        BrowserUtils.navigateToUrl(baseUrl);
        return this;
    }

    public HomePage clickOnGetStared() {
        ElementActions.clickElement(getStartedButton);
        return this;
    }

    public HomePage switchApplicationLanguage() {
        ElementActions.clickElement(languageButton);
        return this;
    }

    public HomePage assertOnPageHeader(String text) {
        Validations.assertTextEquals(welcomeHeader,text);
        return this;
    }


}
