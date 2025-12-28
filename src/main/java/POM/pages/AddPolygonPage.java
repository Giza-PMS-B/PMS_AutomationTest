package POM.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import utils.ElementActions;
import utils.Validations;

public class AddPolygonPage {
    private By polygonNameField = By.id("polygonName");
    private By latitudeField_1 = By.xpath("(//input[@formcontrolname='latitude'])[1]");
    private By latitudeField_2 = By.xpath("(//input[@formcontrolname='latitude'])[2]");
    private By latitudeField_3 = By.xpath("(//input[@formcontrolname='latitude'])[3]");
    private By longitudeField_1 = By.xpath("(//input[@formcontrolname='longitude'])[1]");
    private By longitudeField_2 = By.xpath("(//input[@formcontrolname='longitude'])[2]");
    private By longitudeField_3 = By.xpath("(//input[@formcontrolname='longitude'])[3]");
    private By addCoordinateButton = By.xpath("//button[@class='add-coordinate-btn']");
    private By savePolygonButton = By.id("save-polygon-btn");
    private By SuccessMessageLocator = By.xpath("//div[@class='success-message']");


    @Step("Fill Polygon Form With All Required Fields")
    public AddPolygonPage fillPolygonForm(String polygonName, String latitude_1, String latitude_2, String latitude_3, String longitude_1, String longitude_2, String longitude_3) {
        ElementActions.clearAndTypeText(polygonNameField, polygonName);
        addCoordinates(latitude_1, latitude_2, latitude_3, longitude_1, longitude_2, longitude_3);
        return this;
    }

    @Step("Click On Add Coordinate Button")
    public AddPolygonPage clickOnAddCoordinateButton() {
        ElementActions.clickElement(addCoordinateButton);
        return this;
    }

    @Step("Click On Save Polygon Button")
    public AddPolygonPage clickOnSavePolygonButton() {
        ElementActions.clickElement(savePolygonButton);
        return this;
    }


    @Step("Click On Save Polygon Button")
    public AddPolygonPage addCoordinates(String latitude_1, String latitude_2, String latitude_3, String longitude_1, String longitude_2, String longitude_3) {
        ElementActions.clearAndTypeText(latitudeField_1, latitude_1);
        ElementActions.clearAndTypeText(latitudeField_2, latitude_2);
        ElementActions.clearAndTypeText(latitudeField_3, latitude_3);
        ElementActions.clearAndTypeText(longitudeField_1, longitude_1);
        ElementActions.clearAndTypeText(longitudeField_2, longitude_2);
        ElementActions.clearAndTypeText(longitudeField_3, longitude_3);
        return this;
    }

    @Step("Adding Polygon Success Message [message={message}]")
    public AddPolygonPage assertOnAddPolygonSuccessMessage(String message)
    {
        Validations.assertTextEquals(SuccessMessageLocator, message);
        return this;
    }
}