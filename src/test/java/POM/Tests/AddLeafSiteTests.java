package POM.Tests;

import POM.pages.*;
import io.qameta.allure.*;
import org.testng.annotations.*;
import utils.*;
import utils.JsonFileManager;

@Feature("Parking Sites Management")
@Story("Add Leaf Site")
public class AddLeafSiteTests {
    JsonFileManager siteData;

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
