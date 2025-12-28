package POM.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import utils.BrowserUtils;
import utils.ElementActions;
import utils.Validations;

public class AddSitePage {

    private By addSiteFormHeader = By.xpath("//div[@class='form-header']/h2");
    private By nameEnField = By.id("nameEn");
    private By nameArField = By.id("nameAr");
    private By priceField = By.id("pricePerHour");
    private By slotsField = By.id("numberOfSlots");
    private By integrationCodeField = By.id("integrationCode");
    private By saveButton = By.id("save-site-btn");
    private By successMessage = By.xpath("");
    private By languageButton = By.xpath("//button[@class='language-btn']");
    private By FirstErrorMessageLocator = By.xpath("(//div[@class='error-message']//div)[1]");
    private By SecondErrorMessageLocator = By.xpath("(//div[@class='error-message']//div)[2]");
    private By niquenessErrorMessageLocator = By.xpath("//span[@class='error-text']");
    private By leafToggleCheckBoxLocator = By.xpath("//input[@type='checkbox']");
    private By addPolygonWarningMessage = By.xpath("//small[@class='text-warning']");
    private By addPolygonButton = By.xpath("//button[@class='add-polygon-btn']");

    @Step("Fill Parent Site Form with English and Arabic Names [englishName={englishName}, arabicName={arabicName}]")
    public AddSitePage fillParentSiteForm(String englishName, String arabicName) {
        BrowserUtils.refreshPage();
        enterNameEn(englishName);
        enterNameAr(arabicName);
        clickOnSaveButton();
        return this;
    }

    @Step("Fill Parent and Leaf Site Form with all required ")
    public AddSitePage fillParentAndLeafSiteForm(String englishName, String arabicName, String price, String slots, String integrationCode) {
        BrowserUtils.refreshPage();
        enterNameEn(englishName);
        enterNameAr(arabicName);
        leafToggle();
        enterPrice(price);
        enterNumberOfSlots(slots);
        enterIntegrationCode(integrationCode);
        clickOnSaveButton();
        return this;
    }

    @Step("Enter English Name [nameEn={nameEn}]")
    public AddSitePage enterNameEn(String nameEn) {
        ElementActions.clearAndTypeText(nameEnField, nameEn);
        return this;
    }

    @Step("Enter Arabic Name [nameAr={nameAr}]")
    public AddSitePage enterNameAr(String nameAr) {
        ElementActions.clearAndTypeText(nameArField, nameAr);
        return this;
    }

    @Step("Enter Price [price={price}]")
    public AddSitePage enterPrice(String price) {
        ElementActions.clearAndTypeText(priceField, price);
        return this;
    }

    @Step("Enter Number of Slots [slots={slots}]")
    public AddSitePage enterNumberOfSlots(String slots) {
        ElementActions.clearAndTypeText(slotsField, slots);
        return this;
    }

    @Step("Enter Integration Code [integrationCode={integrationCode}]")
    public AddSitePage enterIntegrationCode(String integrationCode) {
        ElementActions.clearAndTypeText(integrationCodeField, integrationCode);
        return this;
    }

    @Step("Toggle Leaf Site Button")
    public AddSitePage leafToggle() {
        ElementActions.checkCheckbox(leafToggleCheckBoxLocator);
        return this;
    }

    @Step("Click Save Button")
    public AddSitePage clickOnSaveButton() {
        ElementActions.clickElement(saveButton);
        return this;
    }

    @Step
    public AddSitePage clickOnAddPolygonButton() {
        ElementActions.clickElement(addPolygonButton);
        return this;
    }

    @Step("Switch Application Language")
    public AddSitePage switchApplicationLanguage() {
        ElementActions.clickElement(languageButton);
        return this;
    }

    @Step("Assert Form Header [text={text}]")
    public AddSitePage assertOnFormDisplay(String text) {
        Validations.assertTextEquals(addSiteFormHeader, text);
        return this;
    }

    @Step("Assert Success Message [message={message}]")
    public AddSitePage assertOnSuccessMessage(String message) {
        Validations.assertTextEquals(successMessage, message);
        return this;
    }

    @Step("Assert Save Button is Disabled")
    public AddSitePage assertSaveButtonIsDisabled() {
        ElementActions.clickElement(saveButton);
        Validations.assertButtonIsDisabled(saveButton);
        return this;
    }

    @Step("Assert Save Button is Enabled")
    public AddSitePage assertSaveButtonIsEnabled() {
        Validations.assertButtonIsEnabled(saveButton);
        ElementActions.clickElement(saveButton);
        return this;
    }

    @Step("Assert First Error Message [message={message}]")
    public AddSitePage assertOnFieldFirstErrorMessage(String message) {
        Validations.assertRequiredFieldError(FirstErrorMessageLocator, message);
        return this;
    }

    @Step("Assert Second Error Message [message={message}]")
    public AddSitePage assertOnFieldSecondErrorMessage(String message) {
        Validations.assertRequiredFieldError(SecondErrorMessageLocator, message);
        return this;
    }

    @Step("Assert uniqueness Error Message [message={message}]")
    public AddSitePage assertOnFieldUniquenessErrorMessage(String message) {
        Validations.assertRequiredFieldError(niquenessErrorMessageLocator, message);
        return this;
    }

    @Step("Assert Add Polygon Warning Message [message={message}]")
    public AddSitePage assertOnAddPolygonWarningMessage(String message) {
        Validations.assertRequiredFieldError(addPolygonWarningMessage, message);
        return this;
    }
}
