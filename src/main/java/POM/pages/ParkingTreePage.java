package POM.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import utils.ElementActions;
<<<<<<< HEAD
import utils.Validations;

public class ParkingTreePage {

    private By parkingTreePageHeader = By.xpath("//div[@class='header-left']/h1");
    private By addMainSiteButton = By.xpath("//button[@class='add-site-btn']");
    private By languageButton = By.xpath("//button[@class='language-btn']");
    private By addChildSiteButton = By.xpath("(//button[@class='add-child-btn'])[1]");
    private By addedParentsite = By.xpath("(//span[@class='site-name'])[1]");

    @Step("Click on Add Main Site Button")
    public ParkingTreePage clickOnAddMainSiteButton() {
        ElementActions.clickElement(addMainSiteButton);
        return this;
    }

    @Step("Click on Add Parent Site Button")
    public ParkingTreePage clickOnAddParentSiteButton() {
=======

public class ParkingTreePage {
    private By addChildSiteButton = By.xpath("(//div[@class='site-node']/div[@class='site-item']/button)[1]");
    private By addedParentsite = By.xpath("(//span[@class='site-name'])[1]");
    @Step("Click On Add Child Site Button")
    public ParkingTreePage clickOnAddChildSiteButton() {
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
        ElementActions.hoverOverElement(addedParentsite);
        ElementActions.hoverAndClick(addChildSiteButton);
        return this;
    }
<<<<<<< HEAD

    @Step("Switch application language")
    public ParkingTreePage switchApplicationLanguage() {
        ElementActions.clickElement(languageButton);
        return this;
    }

    @Step
    public ParkingTreePage assertAddSiteButtonEnabled() {
        Validations.assertButtonIsEnabled(addMainSiteButton);
        return this;
    }

    @Step("Assert on Main Parking Header [text={text}]")
    public ParkingTreePage assertOnMainParkingHeader(String text) {
        Validations.assertTextEquals(parkingTreePageHeader, text);
        return this;
    }
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
}
