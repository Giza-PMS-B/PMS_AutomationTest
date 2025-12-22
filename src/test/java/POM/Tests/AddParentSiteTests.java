package POM.Tests;

import POM.pages.*;
import io.qameta.allure.*;
import org.testng.annotations.*;
import utils.*;
import utils.JsonFileManager;

@Feature("Parking Sites Management")
@Story("Add Parent Site")
public class AddParentSiteTests {

    JsonFileManager siteData;

    @Test
    @Description("Verify admin can add a new main parent parking site successfully")
    @Severity(SeverityLevel.CRITICAL)
    public void addMainParentSite() {
        new ParkingTreePage()
                .clickOnAddMainSiteButton();
        new AddSitePage()
                .assertOnFormHeader("Add Site")
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr"));
    }

    @Test
    @Description("Verify admin can add a new parent parking site in side main site successfully")
    @Severity(SeverityLevel.CRITICAL)
    public void addParentSite() {
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormHeader("Add Site")
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr"));
    }

    @Test
    @Description("Validate that leaving required field -Name(EN)- empty shows the appropriate error message")
    @Severity(SeverityLevel.CRITICAL)
    public void validateLeavingNameEnEmpty() {
        new ParkingTreePage()
                .clickOnAddMainSiteButton();
        new AddSitePage()
                .assertOnFormHeader("Add Site")
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.empty"), siteData.getTestData("$.siteData.names.validNameAr"))
                .assertSaveButtonIsDisabled()
                .assertOnAnyRequiredField("• This field is required");
    }

    @Test
    @Description("Validate that leaving required field -Name(AR)- empty shows the appropriate error message")
    @Severity(SeverityLevel.CRITICAL)
    public void validateLeavingNameArEmpty() {
        new ParkingTreePage()
                .clickOnAddMainSiteButton();
        new AddSitePage()
                .assertOnFormHeader("Add Site")
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.empty"))
                .assertSaveButtonIsDisabled()
                .assertOnAnyRequiredField("• This field is required");
    }

    @Test
    @Description("Validate short name in EN and AR (less than minimum length) shows validation error")
    @Severity(SeverityLevel.CRITICAL)
    public void validateShortNameEnAndAr() {
        new ParkingTreePage()
                .clickOnAddMainSiteButton();
        new AddSitePage()
                .assertOnFormHeader("Add Site")
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.shortNameEn"), siteData.getTestData("$.siteData.names.shortNameAr"))
                .assertSaveButtonIsDisabled()
                .assertOnAnyRequiredField("• The site name must contain number of characters in the range 3 to 100 characters");
    }

    @Test
    @Description("Validate long name in EN and AR (more than maximum length) shows validation error")
    @Severity(SeverityLevel.CRITICAL)
    public void validateLongNameEnAndAr() {
        new ParkingTreePage()
                .clickOnAddMainSiteButton();
        new AddSitePage()
                .assertOnFormHeader("Add Site")
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.longNameEn"), siteData.getTestData("$.siteData.names.longNameAr"))
                .assertSaveButtonIsDisabled()
                .assertOnAnyRequiredField("• The site name must contain number of characters in the range 3 to 100 characters");
    }

    @Test
    @Description("Add a valid full leaf site with parent and leaf details")
    @Severity(SeverityLevel.CRITICAL)
    public void addLeafSite() {
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormHeader("Add Site")
                .fillParentAndLeafSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr"), siteData.getTestData("$.siteData.price.valid"), siteData.getTestData("$.siteData.numberOfSlots.valid"), siteData.getTestData("$.siteData.integrationCode.valid"))
                .assertSaveButtonIsDisabled()
                .assertOnAddPolygonWarningMessage("Polygon must be added before saving a leaf site");
    }

    @Test
    @Description("Validate 'Save' button is disabled when switching to leaf site with filled add site fields")
    @Severity(SeverityLevel.CRITICAL)
    public void validateSaveDisabledOnLeafToggle() {
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormHeader("Add Site")
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr"))
                .leafToggle()
                .assertSaveButtonIsDisabled();
    }


    @BeforeClass
    public void setup() {
        siteData = new JsonFileManager("src/test/resources/SitesData.json");
        System.out.println(".....CLASS START.....");
    }

    @BeforeMethod
    public void beforeTest() {
        DriverFactory.InitializeDriver();
        new HomePage()
                .navigateToHomePage(System.getProperty("baseUrl"))
                .assertOnPageHeader("Welcome to Admin Portal")
                .clickOnGetStared();
        new ParkingTreePage()
                .assertOnMainParkingHeader("Admin Portal");
    }

    @AfterMethod
    public void afterTest() {
        DriverFactory.quitDriver();
    }

    @AfterClass
    public void tearDown() {
        System.out.println(".....CLASS END.....");
    }

}
