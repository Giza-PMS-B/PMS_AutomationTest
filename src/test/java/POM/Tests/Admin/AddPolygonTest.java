package POM.Tests.Admin;

import POM.pages.*;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.*;
import utils.DriverFactory;
import utils.JsonFileManager;

@Feature("Parking Sites Management")
@Story("Admin Portal – Add Polygon")
public class AddPolygonTest {
    JsonFileManager testData;

    @Test(description = "Add Polygon - Admin Can Add Polygon")
    @Description("Admin adds polygon with unique name and at least 3 coordinate points")
    @Story("Add Polygon")
    public void adminCanAddPolygon() {
        new HomePage()
                .clickOnGetStared();
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .leafToggle()
                .clickOnAddPolygonButton();
        new AddPolygonPage()
                .fillPolygonForm(testData.getTestData("adminCanAddPolygon.polygonName"), testData.getTestData("adminCanAddPolygon.latitude_1"), testData.getTestData("adminCanAddPolygon.latitude_2"), testData.getTestData("adminCanAddPolygon.latitude_3"), testData.getTestData("adminCanAddPolygon.longitude_1"), testData.getTestData("adminCanAddPolygon.longitude_2"), testData.getTestData("adminCanAddPolygon.longitude_3"))
                .clickOnSavePolygonButton()
                .assertOnAddPolygonSuccessMessage(testData.getTestData("adminCanAddPolygon.AddPolygonSuccessMessage"));
    }

    @Test(description = "Add Polygon - Validate That Duplicate points are not allowed in the polygon")
    @Description("The Latitude And Longitude Of A point Cannot Be The Same As Another Point In One Polygon")
    @Story("Add Polygon")
    public void validateThatDuplicatePointsAreNotAllowedInThePolygon() {
        new HomePage()
                .clickOnGetStared();
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .leafToggle()
                .clickOnAddPolygonButton();
        new AddPolygonPage()
                .fillPolygonForm(testData.getTestData("validateThatDuplicatePointsAreNotAllowedInThePolygon.polygonName")+System.currentTimeMillis(), testData.getTestData("validateThatDuplicatePointsAreNotAllowedInThePolygon.latitude_1"), testData.getTestData("validateThatDuplicatePointsAreNotAllowedInThePolygon.latitude_2"), testData.getTestData("validateThatDuplicatePointsAreNotAllowedInThePolygon.latitude_3"), testData.getTestData("validateThatDuplicatePointsAreNotAllowedInThePolygon.longitude_1"), testData.getTestData("validateThatDuplicatePointsAreNotAllowedInThePolygon.longitude_2"), testData.getTestData("validateThatDuplicatePointsAreNotAllowedInThePolygon.longitude_3"))
                .assertOnDuplicatePointsAreNotAllowedInThePolygonText(testData.getTestData("validateThatDuplicatePointsAreNotAllowedInThePolygon.duplicatePointsAreNotAllowedInThePolygonText"));
    }

    @Test(description = "Add Polygon - Validate Admin Can't Add Polygon With Empty Fields")
    @Description("Admin Should Fill All Required Fields (Name, Latitude, Longitude), To Be Able To Click Save Button And Add Polygon")
    @Story("Add Polygon")
    public void validateThatAdminCannotAddPolygonWithEmptyFields() {
        new HomePage()
                .clickOnGetStared();
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .leafToggle()
                .clickOnAddPolygonButton();
        new AddPolygonPage()
                .fillPolygonForm(testData.getTestData("validateThatAdminCannotAddPolygonWithEmptyFields.polygonName"), testData.getTestData("validateThatAdminCannotAddPolygonWithEmptyFields.latitude_1"), testData.getTestData("validateThatAdminCannotAddPolygonWithEmptyFields.latitude_2"), testData.getTestData("validateThatAdminCannotAddPolygonWithEmptyFields.latitude_3"), testData.getTestData("validateThatAdminCannotAddPolygonWithEmptyFields.longitude_1"), testData.getTestData("validateThatAdminCannotAddPolygonWithEmptyFields.longitude_2"), testData.getTestData("validateThatAdminCannotAddPolygonWithEmptyFields.longitude_3"))
                .checkBookTicketButtonIsNotEnabled();
    }

    @Test(description = "Add Polygon -  Validate That Longitude And Latitude Shows Error When They Are Out Of Range")
    @Description("The Range Of Longitude Is: -180 to +180\nThe Range Of Latitude Is: -90 to +90 ")
    @Story("Add Polygon")
    public void validateThatLongitudeAndLatitudeShowsErrorWhenTheyAreOutOfRange() {
        new HomePage()
                .clickOnGetStared();
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .leafToggle()
                .clickOnAddPolygonButton();
        new AddPolygonPage()
                .addCoordinates(testData.getTestData("validateThatLongitudeAndLatitudeShowsErrorWhenTheyAreOutOfRange.latitude_1"), testData.getTestData("validateThatLongitudeAndLatitudeShowsErrorWhenTheyAreOutOfRange.latitude_2"), testData.getTestData("validateThatLongitudeAndLatitudeShowsErrorWhenTheyAreOutOfRange.latitude_3"), testData.getTestData("validateThatLongitudeAndLatitudeShowsErrorWhenTheyAreOutOfRange.longitude_1"), testData.getTestData("validateThatLongitudeAndLatitudeShowsErrorWhenTheyAreOutOfRange.longitude_2"), testData.getTestData("validateThatLongitudeAndLatitudeShowsErrorWhenTheyAreOutOfRange.longitude_3"))
                .assertOnLatitudeRangeText(testData.getTestData("validateThatLongitudeAndLatitudeShowsErrorWhenTheyAreOutOfRange.latitudeRangeText"))
                .assertOnLongitudeRangeText(testData.getTestData("validateThatLongitudeAndLatitudeShowsErrorWhenTheyAreOutOfRange.longitudeRangeText"));
    }

    @Test(description = "Add Polygon -  Validate That Error Message Appears When The Length Of Polygon Name Is Out Of The Range (3-100)")
    @Description("The Min Length Of Polygon Name Is 3 And Max Is 100")
    @Story("Add Polygon")
    public void validateThatErrorMessageAppearsWhenTheLengthOPolygonNameIsOutOfRange() {
        new HomePage()
                .clickOnGetStared();
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .leafToggle()
                .clickOnAddPolygonButton();
        new AddPolygonPage()
                .enterPolygonName(testData.getTestData("validateThatErrorMessageAppearsWhenTheLengthOPolygonNameIsOutOfRange.polygonName_lessThanRange"))
                .enterPolygonName(testData.getTestData("validateThatErrorMessageAppearsWhenTheLengthOPolygonNameIsOutOfRange.polygonName_moreThanRange"))
                .assertOnPolygonNameRangeErrorText(testData.getTestData("validateThatErrorMessageAppearsWhenTheLengthOPolygonNameIsOutOfRange.polygonNameRangeErrorMessage"));
    }

    @BeforeClass(description = "Initialize Json File Manager")
    public void beforeClass() {
        testData = new JsonFileManager("src/test/resources/AddPolygonPage_Data/addPolygonTestDataFile_" + System.getProperty("language") + ".json");
    }

    @BeforeMethod(description = "Setup")
    public void setup() {
        DriverFactory.InitializeDriver();
        new HomePage()
                .navigateToHomePage(System.getProperty("adminUrl"))
                .languageSelect(System.getProperty("language"));

    }

    @AfterMethod
    public void afterMethod() {
        DriverFactory.quitDriver();
    }

}
