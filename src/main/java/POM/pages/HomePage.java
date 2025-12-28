package POM.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import utils.*;

public class HomePage {

    private By welcomeHeader = By.xpath("//h1[@class='welcome-title']");
    private By languageButton = By.xpath("//button[@class='language-btn']");
    private By getStartedButton = By.xpath("//button[@class='get-started-btn']");

    @Step("Navigate to Home Page with base URL [baseUrl={baseUrl}]")
    public HomePage navigateToHomePage(String baseUrl) {
        BrowserUtils.navigateToUrl(baseUrl);
        return this;
    }

    @Step("Click on 'Get Started' button")
    public HomePage clickOnGetStared() {
        ElementActions.clickElement(getStartedButton);
        return this;
    }

    @Step
    public HomePage languageSelect(String language) {
        if (language.equalsIgnoreCase("AR")) {
            switchApplicationLanguage();
        }
        return this;
    }

    @Step("Switch application language")
    public HomePage switchApplicationLanguage() {
        ElementActions.clickElement(languageButton);
        return this;
    }

    @Step("Assert on the Page Header [text={text}]")
    public HomePage assertOnPageHeader(String text) {
        Validations.assertTextEquals(welcomeHeader, text);
        return this;
    }
}
