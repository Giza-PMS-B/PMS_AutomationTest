package POM.Tests;


import POM.pages.ParkerLanguage;
import POM.pages.ParkingTicketPage;
import POM.pages.ReserveParkingSlotPage;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.*;
import utils.DriverFactory;
import utils.JsonFileManager;

import java.time.Duration;

@Feature("Parker Web App –  Reserve Parking Slot")
@Listeners({utils.TestNgListener.class})
public class ReserveParkingSlot {
    WebDriver driver;
    JsonFileManager testData;

    @Test(description = "Reserve Parking Slot - Full positive scenario")
    @Description("This is a full description for the test case: Reserve Parking Slot - Full positive scenario")
    @Story("Reserve Parking Slot")
    public void userCanReserveAParkingSlot() {
        new ReserveParkingSlotPage(driver)
                .assertOnReserveParkingSlotText(testData.getTestData("userCanReserveAParkingSlot.reserveParkingSlotText"))
                .fillReservationForm(testData.getTestData("userCanReserveAParkingSlot.siteName"), testData.getTestData("userCanReserveAParkingSlot.plateNumber"), testData.getTestData("userCanReserveAParkingSlot.phoneNumber"), testData.getTestData("userCanReserveAParkingSlot.hours"))
                .clickBookTicketButton();
        new ParkingTicketPage(driver)
                .assertOnBookingConfirmedText(testData.getTestData("userCanReserveAParkingSlot.bookingConfirmedText"));
    }

    @Test(description = "Reserve Parking Slot - Book Ticket Button Is Disabled When Fields Are Not Filled")
    @Description("This is a full description for the test case: Reserve Parking Slot - Book Ticket Button Is Disabled When Fields Are Not Filled")
    @Story("Reserve Parking Slot")
    public void bookTicketButtonIsDisabledWhenFieldsAreNotFilled() {
        new ReserveParkingSlotPage(driver)
                .assertOnReserveParkingSlotText(testData.getTestData("bookTicketButtonIsDisabledWhenFieldsAreNotFilled.reserveParkingSlotText"))
                .fillReservationForm(testData.getTestData("bookTicketButtonIsDisabledWhenFieldsAreNotFilled.siteName"), testData.getTestData("bookTicketButtonIsDisabledWhenFieldsAreNotFilled.plateNumber"), testData.getTestData("bookTicketButtonIsDisabledWhenFieldsAreNotFilled.phoneNumber"), testData.getTestData("bookTicketButtonIsDisabledWhenFieldsAreNotFilled.hours"))
                .checkBookTicketButtonIsNotEnabled();
    }

    @Test(description = "Reserve Parking Slot - User Can Select A Leaf Site")
    @Description("This is a full description for the test case: Reserve Parking Slot - User Can Select A Leaf Site")
    @Story("Reserve Parking Slot")
    public void userIsAbleToSelectALeafSite() {
        new ReserveParkingSlotPage(driver)
                .assertOnReserveParkingSlotText(testData.getTestData("userCanReserveAParkingSlot.reserveParkingSlotText"))
                .selectLeafSite(testData.getTestData("userIsAbleToSelectALeafSite.siteName"));
    }

    @BeforeClass(description = "Initialize Json File Manager")
    public void beforeClass() {

        testData = new JsonFileManager("src/test/resources/JsonTestDataFiles/reservingParkingSlotTestDataFile_" + System.getProperty("language") + ".json");
    }


    @BeforeMethod(description = "Setup")
    public void setup() {
        DriverFactory.InitializeDriver();
        driver = DriverFactory.getDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
        new ReserveParkingSlotPage(driver)
                .navigate();
    }

    @AfterMethod
    public void afterMethod() {
        driver.quit();
    }
}
