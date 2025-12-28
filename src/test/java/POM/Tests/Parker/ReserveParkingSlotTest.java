package POM.Tests.Parker;


import POM.pages.ParkerLanguage;
import POM.pages.ParkingTicketPage;
import POM.pages.ReserveParkingSlotPage;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.*;
import utils.DriverFactory;
import utils.JsonFileManager;

@Feature("Parker Web App –  Reserve Parking Slot")
public class ReserveParkingSlotTest {
    JsonFileManager testData;

    @Test(description = "Reserve Parking Slot - Validate User Can Reserve A Parking Slot")
    @Description("Validate User Can Reserve A Parking Slot - Full positive scenario")
    @Story("Reserve Parking Slot")
    public void userCanReserveAParkingSlot() {
        new ReserveParkingSlotPage()
                .assertOnReserveParkingSlotText(testData.getTestData("reserveParkingSlotText"))
                .fillReservationForm(testData.getTestData("parkingSlotReservation.siteName"), testData.getTestData("parkingSlotReservation.plateNumber"), testData.getTestData("parkingSlotReservation.phoneNumber"), testData.getTestData("parkingSlotReservation.hours"))
                .clickBookTicketButton();
        new ParkingTicketPage()
                .assertOnBookingConfirmedText(testData.getTestData("parkingSlotReservation.bookingConfirmedText"));
    }

    @Test(description = "Reserve Parking Slot - Validate That Parking Ticket Has Same Data Entered While Booking")
    @Description("Validate That Parking Ticket Has Same Data Entered While Booking")
    @Story("Reserve Parking Slot")
    public void validateThatParkingTicketHasSameDataEnteredWhileBooking() {
        new ReserveParkingSlotPage()
                .assertOnReserveParkingSlotText(testData.getTestData("reserveParkingSlotText"))
                .fillReservationForm(testData.getTestData("parkingSlotReservation.siteName"), testData.getTestData("parkingSlotReservation.plateNumber"), testData.getTestData("parkingSlotReservation.phoneNumber"), testData.getTestData("parkingSlotReservation.hours"))
                .clickBookTicketButton();
        new ParkingTicketPage()
                .assertOnBookingConfirmedText(testData.getTestData("parkingSlotReservation.bookingConfirmedText"))
                .assertOnSiteNameText(testData.getTestData("parkingSlotReservation.siteName"))
                .assertOnPlateNumberText(testData.getTestData("parkingSlotReservation.plateNumber"))
                .assertOnPhoneNumberText(testData.getTestData("parkingSlotReservation.phoneNumber"))
                .assertOnHoursText(testData.getTestData("parkingSlotReservation.hours"));
    }

    @Test(description = "Reserve Parking Slot - Book Ticket Button Is Disabled When Fields Are Not Filled")
    @Description("Validate That Book Ticket Button Is Disabled When Required Fields Are Not Filled And Valid")
    @Story("Reserve Parking Slot")
    public void bookTicketButtonIsDisabledWhenFieldsAreNotFilled() {
        new ReserveParkingSlotPage()
                .assertOnReserveParkingSlotText(testData.getTestData("reserveParkingSlotText"))
                .leaveReservationFormEmpty(testData.getTestData("bookTicketButtonIsDisabledWhenFieldsAreNotFilled.plateNumber"), testData.getTestData("bookTicketButtonIsDisabledWhenFieldsAreNotFilled.phoneNumber"), testData.getTestData("bookTicketButtonIsDisabledWhenFieldsAreNotFilled.hours"))
                .checkBookTicketButtonIsNotEnabled();
    }

    @Test(description = "Reserve Parking Slot - User Can Select A Leaf Site")
    @Description("Validate That User Can Select A Leaf Site")
    @Story("Reserve Parking Slot")
    public void userIsAbleToSelectALeafSite() {
        new ReserveParkingSlotPage()
                .assertOnReserveParkingSlotText(testData.getTestData("reserveParkingSlotText"))
                .selectLeafSite(testData.getTestData("userIsAbleToSelectALeafSite.siteName"));
    }

//    @BeforeClass(description = "Initialize Json File Manager")
//    public void beforeClass() {
//
//    }

    @BeforeMethod(description = "Setup")
    public void setup() {
        DriverFactory.InitializeDriver();
        new ReserveParkingSlotPage()
                .navigate();
        testData = new JsonFileManager("src/test/resources/JsonTestDataFiles/reservingParkingSlotTestDataFile_" + System.getProperty("language") + ".json");
        new ParkerLanguage()
                .changeLanguage(testData.getTestData("LanguageButtonLabel"));
    }

    @AfterMethod
    public void afterMethod() {
        DriverFactory.quitDriver();
    }
}
