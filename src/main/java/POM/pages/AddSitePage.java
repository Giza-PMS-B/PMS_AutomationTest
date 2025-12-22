package POM.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import utils.ElementActions;
import utils.Validations;

public class AddSitePage {
    private String NameEN;
    private String NameAR;
    private String Price;
    private String NumberOfSlots;
    private String IntegartionCode;

    private By addSiteFormHeader = By.xpath("//div[@class='form-header']/h2");
    private By nameEN = By.id("nameEn");
    private By nameAR = By.id("nameAr");
    private By priceField = By.id("pricePerHour");
    private By slotsField = By.id("numberOfSlots");
    private By integrationCodeField = By.id("integrationCode");
    private By saveButton = By.xpath("//button[@class='btn btn-primary']");
    private By cancelButton = By.xpath("//button[@class='btn btn-secondary']");
    private By successMessage = By.xpath("");
    private By languageButton = By.xpath("//button[@class='language-btn']");
    private By nameEnErrorMessage = By.xpath("//input[@id='nameEn']/following-sibling::div[@class='error-message']");
    private By nameArErrorMessage = By.xpath("//input[@id='nameAr']/following-sibling::div[@class='error-message']");
    private By leafToggleBox = By.xpath("//input[@type='checkbox']");
    private By addPolygonWarningMessage = By.xpath("//small[@class='text-warning']");

    public AddSitePage fillParentSiteForm(String englishName, String arabicName) {
        NameEN = englishName;
        NameAR = arabicName;

        ElementActions.typeText(nameEN, englishName);
        ElementActions.typeText(nameAR, arabicName);
        return this;
    }


    public AddSitePage fillLeafSiteForm(String priceIN, String slotsIN, String integrationCodeIN) {
        Price = priceIN;
        NumberOfSlots = slotsIN;
        IntegartionCode = integrationCodeIN;

        leafToggle();
        ElementActions.typeText(priceField, priceIN);
        ElementActions.typeText(slotsField, priceIN);
        ElementActions.typeText(integrationCodeField, integrationCodeIN);
        return this;
    }

    public AddSitePage fillParentAndLeafSiteForm(String englishName, String arabicName, String price, String slots, String integrationCode) {
        fillParentSiteForm(englishName, arabicName);
        fillLeafSiteForm(price, slots, integrationCode);
        clickOnSaveButton();
        return this;
    }

    public AddSitePage clickOnSaveButton() {
        ElementActions.clickElement(saveButton);
        return this;
    }


    @Step("Switch application language")
    public AddSitePage switchApplicationLanguage() {
        ElementActions.clickElement(languageButton);
        return this;
    }

    public AddSitePage leafToggle() {
        ElementActions.checkCheckbox(leafToggleBox);
        return this;
    }

    public AddSitePage assertOnFormHeader(String text) {
        Validations.assertTextEquals(addSiteFormHeader, text);
        return this;
    }

    public AddSitePage assertOnSuccessMessage(String message) {
        Validations.assertTextEquals(successMessage, message);
        return this;
    }

    public AddSitePage assertSaveButtonIsDisabled() {
        ElementActions.clickElement(saveButton);
        Validations.assertButtonIsDisabled(saveButton);
        return this;
    }

    public AddSitePage assertOnAnyRequiredField(String message) {
        if (NameEN.equals("")) {
            Validations.assertRequiredFieldError(nameEnErrorMessage, message);
        }
        if (NameAR.equals("")) {
            Validations.assertRequiredFieldError(nameArErrorMessage, message);
        }
        return this;
    }

    public AddSitePage assertOnAddPolygonWarningMessage(String message) {
        Validations.assertRequiredFieldError(addPolygonWarningMessage, message);
        return this;
    }


}
