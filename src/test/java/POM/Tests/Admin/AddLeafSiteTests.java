package POM.Tests.Admin;

import POM.pages.*;
import io.qameta.allure.*;
import org.testng.annotations.*;
import utils.*;
import utils.JsonFileManager;

@Feature("Parking Sites Management")
@Story("Add Leaf Site")
public class AddLeafSiteTests {
    JsonFileManager homePageMessages;
    JsonFileManager parkingTreeMessages;
    JsonFileManager siteData;
    JsonFileManager LeafSiteMessages;
    JsonFileManager polygonData;

    long timeStamp;

    @Test(description = "Add a valid full leaf site with parent and leaf details")
    @Severity(SeverityLevel.CRITICAL)
    public void addLeafSite() {
        timeStamp = System.currentTimeMillis();
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormDisplay(LeafSiteMessages.getTestData("$.addSiteFormHeader"))
                .fillParentAndLeafSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr"), siteData.getTestData("$.siteData.price.valid"), siteData.getTestData("$.siteData.numberOfSlots.valid"), siteData.getTestData("$.siteData.integrationCode.valid") + timeStamp)
                .clickOnAddPolygonButton();
        new AddPolygonPage()
                .fillPolygonForm(polygonData.getTestData("$.adminCanAddPolygon.polygonName")+System.currentTimeMillis(), polygonData.getTestData("$.adminCanAddPolygon.latitude_1"), polygonData.getTestData("$.adminCanAddPolygon.latitude_2"), polygonData.getTestData("$.adminCanAddPolygon.latitude_3"), polygonData.getTestData("$.adminCanAddPolygon.longitude_1"), polygonData.getTestData("$.adminCanAddPolygon.longitude_2"), polygonData.getTestData("$.adminCanAddPolygon.longitude_3"))
                .clickOnSavePolygonButton()
                .assertOnAddPolygonSuccessMessage(polygonData.getTestData("$.adminCanAddPolygon.AddPolygonSuccessMessage"));
        new AddSitePage()
                .clickOnSaveButton();
    }

    @Test(description = "PRICE field tests")
    @Severity(SeverityLevel.CRITICAL)
    public void priceFieldTests() {
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormDisplay(LeafSiteMessages.getTestData("$.addSiteFormHeader"))
                .fillParentAndLeafSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr"), siteData.getTestData("$.siteData.price.empty"), siteData.getTestData("$.siteData.numberOfSlots.valid"), siteData.getTestData("$.siteData.integrationCode.valid"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(LeafSiteMessages.getTestData("$.requiredFieldErrorMessage"))
                .enterPrice(siteData.getTestData("$.siteData.price.outOfRangeLow"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(LeafSiteMessages.getTestData("$.priceGreaterThanZeroErrorMessage"))
                .enterPrice(siteData.getTestData("$.siteData.price.outOfRangeHigh"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(LeafSiteMessages.getTestData("$.priceMaxLimitErrorMessage"))
                .enterPrice(siteData.getTestData("$.siteData.price.nonNumericInput"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(LeafSiteMessages.getTestData("$.requiredFieldErrorMessage"));
    }

    @Test(description = "NUMBER OF SLOTS field tests")
    @Severity(SeverityLevel.CRITICAL)
    public void numberOfSlotsFieldTests() {
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormDisplay(LeafSiteMessages.getTestData("$.addSiteFormHeader"))
                .fillParentAndLeafSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr"), siteData.getTestData("$.siteData.price.valid"), siteData.getTestData("$.siteData.numberOfSlots.empty"), siteData.getTestData("$.siteData.integrationCode.valid"))
                .assertOnFieldFirstErrorMessage(LeafSiteMessages.getTestData("$.requiredFieldErrorMessage"))
                .assertSaveButtonIsDisabled()
                .enterNumberOfSlots(siteData.getTestData("$.siteData.numberOfSlots.zero"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(LeafSiteMessages.getTestData("$.numberOfSlotsRangeErrorMessage"))
                .enterNumberOfSlots(siteData.getTestData("$.siteData.numberOfSlots.outOfRangeLow"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(LeafSiteMessages.getTestData("$.numberOfSlotsRangeErrorMessage"))
                .enterNumberOfSlots(siteData.getTestData("$.siteData.numberOfSlots.outOfRangeHigh"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(LeafSiteMessages.getTestData("$.numberOfSlotsRangeErrorMessage"))
                .enterPrice(siteData.getTestData("$.siteData.numberOfSlots.nonNumericInput"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(LeafSiteMessages.getTestData("$.requiredFieldErrorMessage"));
    }

    @Test(description = "INTEGRATION CODE field tests")
    @Severity(SeverityLevel.CRITICAL)
    public void integrationCodeFieldTests() {
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormDisplay(LeafSiteMessages.getTestData("$.addSiteFormHeader"))
                .fillParentAndLeafSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr"), siteData.getTestData("$.siteData.price.valid"), siteData.getTestData("$.siteData.numberOfSlots.valid"), siteData.getTestData("$.siteData.integrationCode.empty"))
                .assertOnFieldFirstErrorMessage(LeafSiteMessages.getTestData("$.requiredFieldErrorMessage"))
                .assertSaveButtonIsDisabled()
                .enterIntegrationCode(siteData.getTestData("$.siteData.integrationCode.tooShort"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(LeafSiteMessages.getTestData("$.integrationCodeMinLengthErrorMessage"))
                .enterIntegrationCode(siteData.getTestData("$.siteData.integrationCode.withDisallowedSpecialCharacter"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(LeafSiteMessages.getTestData("$.integrationCodeInvalidFormatErrorMessage"))
                .enterIntegrationCode(siteData.getTestData("$.siteData.integrationCode.arabicInput"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(LeafSiteMessages.getTestData("$.integrationCodeInvalidFormatErrorMessage"));
    }

    @Test(description = "Verify that the Integration Code field ensures uniqueness when submitting the form")
    @Severity(SeverityLevel.CRITICAL)
    public void verifyIntegrationCodeFieldUniqueness() {
        timeStamp = System.currentTimeMillis();
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormDisplay(LeafSiteMessages.getTestData("$.addSiteFormHeader"))
                .fillParentAndLeafSiteForm(siteData.getTestData("$.siteData.names.validNameEn") + System.currentTimeMillis(), siteData.getTestData("$.siteData.names.validNameAr") + System.currentTimeMillis(), siteData.getTestData("$.siteData.price.valid"), siteData.getTestData("$.siteData.numberOfSlots.valid"), siteData.getTestData("$.siteData.integrationCode.valid") + timeStamp)
                .clickOnAddPolygonButton();
        new AddPolygonPage()
                .fillPolygonForm(polygonData.getTestData("$.adminCanAddPolygon.polygonName")+System.currentTimeMillis(), polygonData.getTestData("$.adminCanAddPolygon.latitude_1"), polygonData.getTestData("$.adminCanAddPolygon.latitude_2"), polygonData.getTestData("$.adminCanAddPolygon.latitude_3"), polygonData.getTestData("$.adminCanAddPolygon.longitude_1"), polygonData.getTestData("$.adminCanAddPolygon.longitude_2"), polygonData.getTestData("$.adminCanAddPolygon.longitude_3"))
                .clickOnSavePolygonButton()
                .assertOnAddPolygonSuccessMessage(polygonData.getTestData("$.adminCanAddPolygon.AddPolygonSuccessMessage"));
        new AddSitePage()
                .clickOnSaveButton();
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormDisplay(LeafSiteMessages.getTestData("$.addSiteFormHeader"))
                .fillParentAndLeafSiteForm(siteData.getTestData("$.siteData.names.validNameEn") + System.currentTimeMillis(), siteData.getTestData("$.siteData.names.validNameAr") + System.currentTimeMillis(), siteData.getTestData("$.siteData.price.valid"), siteData.getTestData("$.siteData.numberOfSlots.valid"), siteData.getTestData("$.siteData.integrationCode.valid") + timeStamp)
                .clickOnAddPolygonButton();
        new AddPolygonPage()
                .fillPolygonForm(polygonData.getTestData("$.adminCanAddPolygon.polygonName")+System.currentTimeMillis(), polygonData.getTestData("$.adminCanAddPolygon.latitude_1"), polygonData.getTestData("$.adminCanAddPolygon.latitude_2"), polygonData.getTestData("$.adminCanAddPolygon.latitude_3"), polygonData.getTestData("$.adminCanAddPolygon.longitude_1"), polygonData.getTestData("$.adminCanAddPolygon.longitude_2"), polygonData.getTestData("$.adminCanAddPolygon.longitude_3"))
                .clickOnSavePolygonButton()
                .assertOnAddPolygonSuccessMessage(polygonData.getTestData("$.adminCanAddPolygon.AddPolygonSuccessMessage"));
        new AddSitePage()
                .clickOnSaveButton()
                .assertOnFieldUniquenessErrorMessage(LeafSiteMessages.getTestData("$.integrationCodeUniquenessErrorMessage"));
    }

    @Test(description = "Attempt to add a leaf site without adding a polygon first")
    @Severity(SeverityLevel.CRITICAL)
    public void verifyPolygonMustBeAddedBeforeSavingLeafSite() {
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormDisplay(LeafSiteMessages.getTestData("$.addSiteFormHeader"))
                .fillParentAndLeafSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr"), siteData.getTestData("$.siteData.price.valid"), siteData.getTestData("$.siteData.numberOfSlots.valid"), siteData.getTestData("$.siteData.integrationCode.valid") + timeStamp)
                .assertSaveButtonIsDisabled()
                .assertOnAddPolygonWarningMessage(LeafSiteMessages.getTestData("$.polygonRequiredWarningMessage"));
    }

    @Test(description = "Validate 'Save' button is disabled when switching to leaf site with filled add site fields")
    @Severity(SeverityLevel.NORMAL)
    public void validateSaveDisabledOnLeafToggle() {
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormDisplay(LeafSiteMessages.getTestData("$.addSiteFormHeader"))
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr"))
                .leafToggle()
                .assertSaveButtonIsDisabled();
    }

    @BeforeClass
    public void setup() {
        homePageMessages = new JsonFileManager("src/test/resources/HomePage_Data/HomePageMessages_" + System.getProperty("language") + ".json");
        parkingTreeMessages = new JsonFileManager("src/test/resources/ParkingTreePage_Data/ParkingTreeMessages_" + System.getProperty("language") + ".json");
        LeafSiteMessages = new JsonFileManager("src/test/resources/AddLeafSitePage_Data/AddLeafSiteMessages_" + System.getProperty("language") + ".json");
        polygonData = new JsonFileManager("src/test/resources/AddPolygonPage_Data/addPolygonTestDataFile_" + System.getProperty("language") + ".json");
        siteData = new JsonFileManager("src/test/resources/AddLeafSitePage_Data/AddLeafSitesData.json");
        System.out.println(".....ADD PARENT SITE CLASS STARTS.....");
    }

    @BeforeMethod
    public void beforeTest() {
        DriverFactory.InitializeDriver();
        new HomePage()
                .navigateToHomePage(System.getProperty("adminUrl"))
                .languageSelect(System.getProperty("language"))
                .assertOnPageHeader(homePageMessages.getTestData("$.homePageHeader"))
                .clickOnGetStared();
        new ParkingTreePage()
                .assertOnMainParkingHeader(parkingTreeMessages.getTestData("$.parkingTreeHeader"))
                .assertAddSiteButtonEnabled();
    }

    @AfterMethod
    public void afterTest() {
        DriverFactory.quitDriver();
    }

    @AfterClass
    public void tearDown() {
        System.out.println(".....ADD LEAF SITE CLASS ENDS.....");
    }
}
