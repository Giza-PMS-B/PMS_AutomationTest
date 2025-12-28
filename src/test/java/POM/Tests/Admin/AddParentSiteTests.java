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
    JsonFileManager parentSiteMessages;
    JsonFileManager homePageMessages;
    JsonFileManager parkingTreeMessages;
    long timeStamp;

    @Test(description = "Verify admin can add a new main parent parking site successfully")
    @Severity(SeverityLevel.CRITICAL)
    public void addMainParentSite() {
        timeStamp = System.currentTimeMillis();
        new ParkingTreePage()
                .clickOnAddMainSiteButton();
        new AddSitePage()
                .assertOnFormDisplay(parentSiteMessages.getTestData("$.addSiteFormHeader"))
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.validNameEn") + timeStamp, siteData.getTestData("$.siteData.names.validNameAr") + timeStamp);
    }

    @Test(description = "Verify that the Name fields (English and Arabic) ensure uniqueness when submitting the form")
    @Severity(SeverityLevel.CRITICAL)
    public void verifyNameFieldsUniqueness() {
        timeStamp = System.currentTimeMillis();
        new ParkingTreePage()
                .clickOnAddMainSiteButton();
        new AddSitePage()
                .assertOnFormDisplay(parentSiteMessages.getTestData("$.addSiteFormHeader"))
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.validNameEn") + timeStamp, siteData.getTestData("$.siteData.names.validNameAr") + timeStamp)
                .clickOnSaveButton();
        new ParkingTreePage()
                .clickOnAddMainSiteButton();
        new AddSitePage()
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.validNameEn") + timeStamp, siteData.getTestData("$.siteData.names.validNameAr"))
                .assertSaveButtonIsEnabled()
                .assertOnFieldUniquenessErrorMessage(parentSiteMessages.getTestData("$.siteNameUniquenessErrorMessage"))
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr") + timeStamp)
                .assertSaveButtonIsEnabled()
                .assertOnFieldUniquenessErrorMessage(parentSiteMessages.getTestData("$.siteNameUniquenessErrorMessage"));
    }

    @Test(description = "Verify admin can add a new parent parking site in side main site successfully")
    @Severity(SeverityLevel.CRITICAL)
    public void addParentSite() {
        new ParkingTreePage()
                .clickOnAddParentSiteButton();
        new AddSitePage()
                .assertOnFormDisplay(parentSiteMessages.getTestData("$.addSiteFormHeader"))
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.validNameAr"));
    }

    @Test(description = "Name EN field tests")
    @Severity(SeverityLevel.CRITICAL)
    public void NameEnFieldTests() {
        new ParkingTreePage()
                .clickOnAddMainSiteButton();
        new AddSitePage()
                .assertOnFormDisplay(parentSiteMessages.getTestData("$.addSiteFormHeader"))
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.empty"), siteData.getTestData("$.siteData.names.validNameAr"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(parentSiteMessages.getTestData("$.requiredFieldErrorMessage"))
                .enterNameEn(siteData.getTestData("$.siteData.names.shortNameEn"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(parentSiteMessages.getTestData("$.siteNameLengthRangeErrorMessage"))
                .enterNameEn(siteData.getTestData("$.siteData.names.longNameEn"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(parentSiteMessages.getTestData("$.siteNameLengthRangeErrorMessage"))
                .enterNameEn(siteData.getTestData("$.siteData.names.nameEnWithDisallowedSpecialCharacter"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(parentSiteMessages.getTestData("$.invalidEnglishNameErrorMessage"))
                .enterNameEn(siteData.getTestData("$.siteData.names.validNameAr"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(parentSiteMessages.getTestData("$.invalidEnglishNameErrorMessage"))
                .enterNameEn(siteData.getTestData("$.siteData.names.shortNameAr"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(parentSiteMessages.getTestData("$.siteNameLengthRangeErrorMessage"))
                .assertOnFieldSecondErrorMessage(parentSiteMessages.getTestData("$.invalidEnglishNameErrorMessage"));
    }

    @Test(description = "Name AR field tests")
    @Severity(SeverityLevel.CRITICAL)
    public void NameArFieldTests() {
        new ParkingTreePage()
                .clickOnAddMainSiteButton();
        new AddSitePage()
                .assertOnFormDisplay(parentSiteMessages.getTestData("$.addSiteFormHeader"))
                .fillParentSiteForm(siteData.getTestData("$.siteData.names.validNameEn"), siteData.getTestData("$.siteData.names.empty"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(parentSiteMessages.getTestData("$.requiredFieldErrorMessage"))
                .enterNameAr(siteData.getTestData("$.siteData.names.shortNameAr"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(parentSiteMessages.getTestData("$.siteNameLengthRangeErrorMessage"))
                .enterNameAr(siteData.getTestData("$.siteData.names.longNameAr"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(parentSiteMessages.getTestData("$.siteNameLengthRangeErrorMessage"))
                .enterNameAr(siteData.getTestData("$.siteData.names.nameEnWithDisallowedSpecialCharacter"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(parentSiteMessages.getTestData("$.invalidArabicNameErrorMessage"))
                .enterNameAr(siteData.getTestData("$.siteData.names.validNameEn"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(parentSiteMessages.getTestData("$.invalidArabicNameErrorMessage"))
                .enterNameAr(siteData.getTestData("$.siteData.names.shortNameEn"))
                .assertSaveButtonIsDisabled()
                .assertOnFieldFirstErrorMessage(parentSiteMessages.getTestData("$.siteNameLengthRangeErrorMessage"))
                .assertOnFieldSecondErrorMessage(parentSiteMessages.getTestData("$.invalidArabicNameErrorMessage"))
                .enterNameAr(siteData.getTestData("$.siteData.names.validNameAr") + timeStamp)
                .assertSaveButtonIsEnabled()
                .assertOnFieldUniquenessErrorMessage(parentSiteMessages.getTestData("$.siteNameUniquenessErrorMessage"));
    }

    @BeforeClass
    public void setup() {
        siteData = new JsonFileManager("src/test/resources/AddParentSitePage_Data/AddParentSitesData.json");
        parentSiteMessages = new JsonFileManager("src/test/resources/AddParentSitePage_Data/AddParentSiteMessages_" + System.getProperty("language") + ".json");
        homePageMessages = new JsonFileManager("src/test/resources/HomePage_Data/HomePageMessages_" + System.getProperty("language") + ".json");
        parkingTreeMessages = new JsonFileManager("src/test/resources/ParkingTreePage_Data/ParkingTreeMessages_" + System.getProperty("language") + ".json");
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
        System.out.println(".....ADD PARENT SITE CLASS ENDS.....");
    }
}
