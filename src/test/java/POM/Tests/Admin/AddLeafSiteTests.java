package POM.Tests.Admin;

import POM.pages.*;
import io.qameta.allure.*;
import org.testng.annotations.*;
import utils.*;
import utils.JsonFileManager;

@Feature("Parking Sites Management")
@Story("Add Leaf Site")
public class AddLeafSiteTests {
    JsonFileManager siteData;
    JsonFileManager polygonData;
    long timeStamp;

    @Test(description = "Add a valid full leaf site with parent and leaf details")
    @Severity(SeverityLevel.CRITICAL)
    public void addLeafSite() {
        timeStamp = System.currentTimeMillis();
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormDisplay("Add Site")
                .fillParentAndLeafSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr"), siteData.getTestData("$.siteData.price.valid"), siteData.getTestData("$.siteData.numberOfSlots.valid"), siteData.getTestData("$.siteData.integrationCode.valid") + timeStamp)
                .clickOnAddPolygonButton();
        new AddPolygonPage()
                .fillPolygonForm(polygonData.getTestData("$.polygonData.polygon.name"), polygonData.getTestData("$.polygonData.polygon.latitudes[0]"), polygonData.getTestData("$.polygonData.polygon.latitudes[1]"), polygonData.getTestData("$.polygonData.polygon.latitudes[2]"), polygonData.getTestData("$.polygonData.polygon.longitudes[0]"), polygonData.getTestData("$.polygonData.polygon.longitudes[1]"), polygonData.getTestData("$.polygonData.polygon.longitudes[2]"))
                .clickOnSavePolygonButton();
        new AddSitePage()
                .clickOnSaveButton();
    }

    @Test(description = "PRICE field tests")
    @Severity(SeverityLevel.CRITICAL)
    public void priceFieldTests() {
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormDisplay("Add Site")
                .fillParentAndLeafSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr"), siteData.getTestData("$.siteData.price.empty"), siteData.getTestData("$.siteData.numberOfSlots.valid"), siteData.getTestData("$.siteData.integrationCode.valid"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• This field is required")
                .enterPrice(siteData.getTestData("$.siteData.price.outOfRangeLow"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• Price must be greater than 0")
                .enterPrice(siteData.getTestData("$.siteData.price.outOfRangeHigh"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• Price cannot exceed 999.99")
                .enterPrice(siteData.getTestData("$.siteData.price.nonNumericInput"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• This field is required");
    }

    @Test(description = "NUMBER OF SLOTS field tests")
    @Severity(SeverityLevel.CRITICAL)
    public void numberOfSlotsFieldTests() {
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormDisplay("Add Site")
                .fillParentAndLeafSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr"), siteData.getTestData("$.siteData.price.valid"), siteData.getTestData("$.siteData.numberOfSlots.empty"), siteData.getTestData("$.siteData.integrationCode.valid"))
                .assertOnFieldFirstErrorMessage("• This field is required")
                .assertSaveButtonIsDisabled()
                .enterNumberOfSlots(siteData.getTestData("$.siteData.numberOfSlots.zero"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• The number of slots should be in the range of 1 to 10000 slot")
                .enterNumberOfSlots(siteData.getTestData("$.siteData.numberOfSlots.outOfRangeLow"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• The number of slots should be in the range of 1 to 10000 slot")
                .enterNumberOfSlots(siteData.getTestData("$.siteData.numberOfSlots.outOfRangeHigh"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• The number of slots should be in the range of 1 to 10000 slot")
                .enterPrice(siteData.getTestData("$.siteData.numberOfSlots.nonNumericInput"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• This field is required");
    }

    @Test(description = "INTEGRATION CODE field tests")
    @Severity(SeverityLevel.CRITICAL)
    public void integrationCodeFieldTests() {
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormDisplay("Add Site")
                .fillParentAndLeafSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr"), siteData.getTestData("$.siteData.price.valid"), siteData.getTestData("$.siteData.numberOfSlots.valid"), siteData.getTestData("$.siteData.integrationCode.empty"))
                .assertOnFieldFirstErrorMessage("• This field is required")
                .assertSaveButtonIsDisabled()
                .enterIntegrationCode(siteData.getTestData("$.siteData.integrationCode.tooShort"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• The minimum length is 3 characters")
                .enterIntegrationCode(siteData.getTestData("$.siteData.integrationCode.withDisallowedSpecialCharacter"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• Please enter a valid format")
                .enterIntegrationCode(siteData.getTestData("$.siteData.integrationCode.arabicInput"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• Please enter a valid format");
    }

    @Test(description = "Verify that the Integration Code field ensures uniqueness when submitting the form")
    @Severity(SeverityLevel.CRITICAL)
    public void verifyIntegrationCodeFieldUniqueness() {
        timeStamp = System.currentTimeMillis();
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormDisplay("Add Site")
                .fillParentAndLeafSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr"), siteData.getTestData("$.siteData.price.valid"), siteData.getTestData("$.siteData.numberOfSlots.valid"), siteData.getTestData("$.siteData.integrationCode.valid") + timeStamp)
                .clickOnAddPolygonButton();
        new AddPolygonPage()
                .fillPolygonForm(polygonData.getTestData("$.polygonData.polygon.name"), polygonData.getTestData("$.polygonData.polygon.latitudes[0]"), polygonData.getTestData("$.polygonData.polygon.latitudes[1]"), polygonData.getTestData("$.polygonData.polygon.latitudes[2]"), polygonData.getTestData("$.polygonData.polygon.longitudes[0]"), polygonData.getTestData("$.polygonData.polygon.longitudes[1]"), polygonData.getTestData("$.polygonData.polygon.longitudes[2]"))
                .clickOnSavePolygonButton();
        new AddSitePage()
                .enterIntegrationCode(siteData.getTestData("$.siteData.integrationCode.valid") + timeStamp)
                .assertSaveButtonIsEnabled()
                .assertOnFieldUniquenessErrorMessage("The site name is already existed");
    }

    @Test(description = "Attempt to add a leaf site without adding a polygon first")
    @Severity(SeverityLevel.CRITICAL)
    public void verifyPolygonMustBeAddedBeforeSavingLeafSite() {
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormDisplay("Add Site")
                .fillParentAndLeafSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr"), siteData.getTestData("$.siteData.price.valid"), siteData.getTestData("$.siteData.numberOfSlots.valid"), siteData.getTestData("$.siteData.integrationCode.valid") + timeStamp)
                .assertSaveButtonIsDisabled()
                .assertOnAddPolygonWarningMessage("Polygon must be added before saving a leaf site");
    }

    @Test(description = "Validate 'Save' button is disabled when switching to leaf site with filled add site fields")
    @Severity(SeverityLevel.NORMAL)
    public void validateSaveDisabledOnLeafToggle() {
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormDisplay("Add Site")
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr"))
                .leafToggleButton()
                .assertSaveButtonIsDisabled();
    }

    @BeforeClass
    public void setup() {
        siteData = new JsonFileManager("src/test/resources/AddLeafSitesData.json");
        polygonData = new  JsonFileManager("src/test/resources/AddPolygonData.json");
        System.out.println(".....ADD LEAF SITE CLASS STARTS.....");
    }

    @BeforeMethod
    public void beforeTest() {
        DriverFactory.InitializeDriver();
        new HomePage()
                .navigateToHomePage(System.getProperty("baseUrl"))
                .assertOnPageHeader("Welcome to Admin Portal")
                .clickOnGetStared();
        new ParkingTreePage()
                .assertOnMainParkingHeader("Admin Portal")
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
