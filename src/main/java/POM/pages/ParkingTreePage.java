package POM.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.testng.Assert;
import utils.ElementActions;
import utils.Validations;

public class ParkingTreePage {

    private By parkingTreePageHeader = By.xpath("//div[@class='header-left']/h1");
    private By addMainSiteButton = By.xpath("//button[@class='add-site-btn']");
    private By languageButton = By.xpath("//button[@class='language-btn']");
    private By addChildSiteButton = By.xpath("(//button[@class='add-child-btn'])[1]");
    private By addedParentsite = By.xpath("(//span[@class='site-name'])[1]");
    public ParkingTreePage clickOnAddMainSiteButton() {
        ElementActions.clickElement(addMainSiteButton);
        return this;
    }

    public ParkingTreePage clickOnAddParentSiteButton() {
        ElementActions.hoverOverElement(addedParentsite);
        ElementActions.hoverAndClick(addChildSiteButton);
        return this;
    }

    public ParkingTreePage assertOnMainParkingHeader(String text) {
        Validations.assertTextEquals(parkingTreePageHeader, text);
        return this;
    }

}
