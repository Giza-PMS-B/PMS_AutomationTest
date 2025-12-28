package POM.Tests.Admin;

import POM.pages.*;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.*;
import utils.DriverFactory;
import utils.JsonFileManager;

@Feature("Admin Portal – Add Polygon")
public class AddPolygon {
    JsonFileManager testData;

    @Test(description = "Add Polygon - Admin Can Add Polygon")
    @Description("This is a full description for the test case: Add Polygon - Admin Can Add Polygon")
    @Story("Add Polygon")
    public void adminCanAddPolygon() {
        new HomePage()
                .clickOnGetStartedButton();
        new ParkingTreePage()
                .clickOnAddChildSiteButton();
        new AddSitePage()
                .leafToggle();
        new AddSitePage()
                .clickAddPolygonButton();
        new AddPolygonPage()
                .fillPolygonForm(testData.getTestData("adminCanAddPolygon.polygonName"),testData.getTestData("adminCanAddPolygon.latitude_1"),testData.getTestData("adminCanAddPolygon.latitude_2"),testData.getTestData("adminCanAddPolygon.latitude_3"),testData.getTestData("adminCanAddPolygon.longitude_1"),testData.getTestData("adminCanAddPolygon.longitude_2"),testData.getTestData("adminCanAddPolygon.longitude_3"));
        new AddPolygonPage()
                .clickOnSavePolygonButton();
    }

    @Test(description = "Add Polygon - Validate That Duplicate points are not allowed in the polygon")
    @Description("This is a full description for the test case: Add Polygon - Validate That Duplicate points are not allowed in the polygon")
    @Story("Add Polygon")
    public void validateThatDuplicatePointsAreNotAllowedInThePolygon() {
        new HomePage()
                .clickOnGetStartedButton();
        new ParkingTreePage()
                .clickOnAddChildSiteButton();
        new AddSitePage()
                .leafToggle();
        new AddSitePage()
                .clickAddPolygonButton();
        new AddPolygonPage()
                .fillPolygonForm(testData.getTestData("validateThatDuplicatePointsAreNotAllowedInThePolygon.polygonName"),testData.getTestData("validateThatDuplicatePointsAreNotAllowedInThePolygon.latitude_1"),testData.getTestData("validateThatDuplicatePointsAreNotAllowedInThePolygon.latitude_2"),testData.getTestData("validateThatDuplicatePointsAreNotAllowedInThePolygon.latitude_3"),testData.getTestData("validateThatDuplicatePointsAreNotAllowedInThePolygon.longitude_1"),testData.getTestData("validateThatDuplicatePointsAreNotAllowedInThePolygon.longitude_2"),testData.getTestData("validateThatDuplicatePointsAreNotAllowedInThePolygon.longitude_3"));
        new AddPolygonPage()
                .assertOnDuplicatePointsAreNotAllowedInThePolygonText(testData.getTestData("validateThatDuplicatePointsAreNotAllowedInThePolygon.duplicatePointsAreNotAllowedInThePolygonText"));
    }

    @BeforeClass(description = "Initialize Json File Manager")
    public void beforeClass() {
        testData = new JsonFileManager("src/test/resources/JsonTestDataFiles/addPolygonTestDataFile_" + System.getProperty("language") + ".json");
    }

    @BeforeMethod(description = "Setup")
    public void setup() {
        DriverFactory.InitializeDriver();
        new HomePage()
                .navigate();
    }

    @AfterMethod
    public void afterMethod() {
        DriverFactory.quitDriver();
    }
}
