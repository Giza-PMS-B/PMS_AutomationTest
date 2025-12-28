package POM.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.testng.Assert;
import utils.*;

public class AddPolygonPage {
    private By polygonNameField = By.id("polygonName");
    private By latitudeField_1 = By.xpath("(//input[@formcontrolname='latitude'])[1]");
    private By latitudeField_2 = By.xpath("(//input[@formcontrolname='latitude'])[2]");
    private By latitudeField_3 = By.xpath("(//input[@formcontrolname='latitude'])[3]");
    private By longitudeField_1 = By.xpath("(//input[@formcontrolname='longitude'])[1]");
    private By longitudeField_2 = By.xpath("(//input[@formcontrolname='longitude'])[2]");
    private By longitudeField_3 = By.xpath("(//input[@formcontrolname='longitude'])[3]");
    private By savePolygonButton = By.xpath("//button[@type='submit']");
    private By duplicatePointsText = By.xpath("//div[@class='validation-message error']");
    private By latitudeRangeText = By.xpath("//div[@class='coordinate-input-group']/input[@formcontrolname='latitude']/following-sibling::div[@class='coordinate-error']/div");
    private By longitudeRangeText = By.xpath("//div[@class='coordinate-input-group']/input[@formcontrolname='longitude']/following-sibling::div[@class='coordinate-error']/div");
    private By polygonNameRange_ErrorText = By.xpath("//div[@class='error-message']/div");
    private By SuccessMessageLocator = By.xpath("//div[@class='success-message']");

    @Step("Fill Polygon Form")
    public AddPolygonPage fillPolygonForm(String polygonName, String latitude_1, String latitude_2, String latitude_3, String longitude_1, String longitude_2, String longitude_3) {
        enterPolygonName(polygonName);
        addCoordinates(latitude_1, latitude_2, latitude_3, longitude_1, longitude_2, longitude_3);
        return this;
    }

    @Step("Enter Polygon Name")
    public AddPolygonPage enterPolygonName(String polygonName) {
        ElementActions.clearAndTypeText(polygonNameField, polygonName);
        return this;
    }

    @Step("Add Coordinates: Latitude 1, Latitude 2, Latitude 3, Longitude 1, Longitude 2, Longitude 3")
    public AddPolygonPage addCoordinates(String latitude_1, String latitude_2, String latitude_3, String longitude_1, String longitude_2, String longitude_3) {
        ElementActions.typeText(latitudeField_1, latitude_1);
        ElementActions.typeText(latitudeField_2, latitude_2);
        ElementActions.typeText(latitudeField_3, latitude_3);
        ElementActions.typeText(longitudeField_1, longitude_1);
        ElementActions.typeText(longitudeField_2, longitude_2);
        ElementActions.typeText(longitudeField_3, longitude_3);
        return this;
    }

    @Step("Click On Save Polygon Button")
    public AddPolygonPage clickOnSavePolygonButton() {
        ElementActions.clickElement(savePolygonButton);
        return this;
    }

    @Step("Check That Save Polygon Button Is Not Enabled ")
    public AddPolygonPage checkBookTicketButtonIsNotEnabled() {
        Assert.assertFalse(ElementActions.getElement(savePolygonButton).isEnabled(), "Button should be disabled");
        return this;
    }

    @Step("Assert On Duplicate Points Error Message ")
    public AddPolygonPage assertOnDuplicatePointsAreNotAllowedInThePolygonText(String text) {
        Assert.assertEquals(ElementActions.getText(duplicatePointsText), text);
        return this;
    }

    @Step("Assert on Latitude Range Error Message")
    public AddPolygonPage assertOnLatitudeRangeText(String text) {
        Assert.assertEquals(ElementActions.getText(latitudeRangeText), text);
        return this;
    }

    @Step("Assert on Longitude Range Error Message")
    public AddPolygonPage assertOnLongitudeRangeText(String text) {
        Assert.assertEquals(ElementActions.getText(longitudeRangeText), text);
        return this;
    }

    @Step("Assert on Polygon Name Range Error Message")
    public AddPolygonPage assertOnPolygonNameRangeErrorText(String text) {
        Assert.assertEquals(ElementActions.getText(polygonNameRange_ErrorText), text);
        return this;
    }

    @Step("Assert on Latitude Range Error Message")
    public AddPolygonPage assertOnLatitudeRangeText(String text) {
        Assert.assertEquals(ElementActions.getText(latitudeRangeText), text);
        return this;
    }

    @Step("Assert on Longitude Range Error Message")
    public AddPolygonPage assertOnLongitudeRangeText(String text) {
        Assert.assertEquals(ElementActions.getText(longitudeRangeText), text);
        return this;
    }

    @Step("Assert on Polygon Name Range Error Message")
    public AddPolygonPage assertOnPolygonNameRangeErrorText(String text) {
        Assert.assertEquals(ElementActions.getText(polygonNameRange_ErrorText), text);
        return this;
    }


    @Step("Adding Polygon Success Message [message={message}]")
    public AddPolygonPage assertOnAddPolygonSuccessMessage(String message)
    {
        Validations.assertTextEquals(SuccessMessageLocator, message);
        return this;
    }

}
