package POM.Tests.Admin;

import POM.pages.*;
import io.qameta.allure.*;
import org.testng.annotations.*;
import utils.*;
import utils.JsonFileManager;

@Feature("Parking Sites Management")
@Story("Add Parent Site")
public class AddParentSiteTests {

    JsonFileManager siteData;
    long timeStamp;

    @Test(description = "Verify admin can add a new main parent parking site successfully")
    @Severity(SeverityLevel.CRITICAL)
    public void addMainParentSite() {
        timeStamp = System.currentTimeMillis();
        new ParkingTreePage()
                .clickOnAddMainSiteButton();
        new AddSitePage()
                .assertOnFormDisplay("Add Site")
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.validNameEn") + timeStamp, siteData.getTestData("$.siteData.names.validNameAr") + timeStamp);
    }

    @Test(description = "Verify that the Name fields (English and Arabic) ensure uniqueness when submitting the form")
    @Severity(SeverityLevel.CRITICAL)
    public void verifyNameFieldsUniqueness() {
        timeStamp = System.currentTimeMillis();
        new ParkingTreePage()
                .clickOnAddMainSiteButton();
        new AddSitePage()
                .assertOnFormDisplay("Add Site")
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.validNameEn") + timeStamp, siteData.getTestData("$.siteData.names.validNameAr") + timeStamp)
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.validNameEn") +timeStamp , siteData.getTestData("$.siteData.names.validNameAr"))
                .assertSaveButtonIsEnabled()
                .assertOnFieldUniquenessErrorMessage("The site name is already existed")
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.validNameEn") , siteData.getTestData("$.siteData.names.validNameAr") +timeStamp )
                .assertSaveButtonIsEnabled()
                .assertOnFieldUniquenessErrorMessage("The site name is already existed");
    }

    @Test(description = "Verify admin can add a new parent parking site in side main site successfully")
    @Severity(SeverityLevel.CRITICAL)
    public void addParentSite() {
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormDisplay("Add Site")
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr"));
    }

    @Test(description = "Name EN field tests")
    @Severity(SeverityLevel.CRITICAL)
    public void NameEnFieldTests() {
        new ParkingTreePage()
                .clickOnAddMainSiteButton();
        new AddSitePage()
                .assertOnFormDisplay("Add Site")
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.empty"), siteData.getTestData("$.siteData.names.validNameAr"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• This field is required")
                .enterNameEn(siteData.getTestData("$.siteData.names.shortNameEn"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• The site name must contain number of characters in the range 3 to 100 characters")
                .enterNameEn(siteData.getTestData("$.siteData.names.longNameEn"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• The site name must contain number of characters in the range 3 to 100 characters")
                .enterNameEn(siteData.getTestData("$.siteData.names.nameEnWithDisallowedSpecialCharacter"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• Please enter valid input using English letters, and the following special characters: [ - , _ , space, .]")
                .enterNameEn(siteData.getTestData("$.siteData.names.validNameAr"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• Please enter valid input using English letters, and the following special characters: [ - , _ , space, .]")
                .enterNameEn(siteData.getTestData("$.siteData.names.shortNameAr"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• The site name must contain number of characters in the range 3 to 100 characters")
                .assertOnFieldSecondErrorMessage("• Please enter valid input using English letters, and the following special characters: [ - , _ , space, .]");
    }


    @Test(description = "Name AR field tests")
    @Severity(SeverityLevel.CRITICAL)
    public void NameArFieldTests() {
        new ParkingTreePage()
                .clickOnAddMainSiteButton();
        new AddSitePage()
                .assertOnFormDisplay("Add Site")
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.empty"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• This field is required")
                .enterNameAr(siteData.getTestData("$.siteData.names.shortNameAr"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• The site name must contain number of characters in the range 3 to 100 characters")
                .enterNameAr(siteData.getTestData("$.siteData.names.longNameAr"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• The site name must contain number of characters in the range 3 to 100 characters")
                .enterNameAr(siteData.getTestData("$.siteData.names.nameEnWithDisallowedSpecialCharacter"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• Please enter valid input using Arabic letters, and the following special characters: [ - , _ , space, .]")
                .enterNameAr(siteData.getTestData("$.siteData.names.validNameEn"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• Please enter valid input using Arabic letters, and the following special characters: [ - , _ , space, .]")
                .enterNameAr(siteData.getTestData("$.siteData.names.shortNameEn"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage("• The site name must contain number of characters in the range 3 to 100 characters")
                .assertOnFieldSecondErrorMessage("• Please enter valid input using Arabic letters, and the following special characters: [ - , _ , space, .]")
                .enterNameAr(siteData.getTestData("$.siteData.names.validNameAr") +timeStamp)
                .assertSaveButtonIsEnabled()
                .assertOnFieldUniquenessErrorMessage("The site name is already existed");
    }

    @BeforeClass
    public void setup() {
        siteData = new JsonFileManager("src/test/resources/AddParentSitesData.json");
        System.out.println(".....ADD PARENT SITE CLASS STARTS.....");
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
        System.out.println(".....ADD PARENT SITE CLASS ENDS.....");
    }

}
