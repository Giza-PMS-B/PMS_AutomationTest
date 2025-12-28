package POM.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import utils.BrowserUtils;
import utils.DriverFactory;
import utils.ElementActions;

import java.security.PublicKey;

public class ReserveParkingSlotPage {
    private By reserveParkingSlotText = By.xpath("//div[@class='booking-card']/div[@class='booking-header']/h1");
    private By siteNameDropDown = By.id("siteId");
    private By plateNumberField = By.id("plateNumber");
    private By phoneNumberField = By.id("phoneNumber");
    private By hoursField = By.id("hours");
    private By bookTicketButton = By.xpath("//button[@class='submit-button']");

    @Step("Navigate To Url")
    public ReserveParkingSlotPage navigate() {
        BrowserUtils.navigateToUrl(System.getProperty("parkerUrl"));
        return this;
    }

    @Step("Select Leaf Site {siteName}, Plate Number {plateNumber}, Phone Number {phoneNumber}, Hours {hours}")
    public ReserveParkingSlotPage fillReservationForm(String siteName, String plateNumber, String phoneNumber, String hours) {
        ElementActions.selectDropdownByVisibleText(siteNameDropDown, siteName);
        ElementActions.typeText(plateNumberField, plateNumber);
        ElementActions.typeText(phoneNumberField, phoneNumber);
        ElementActions.typeText(hoursField, hours);
        return this;
    }

    @Step("Plate Number {plateNumber}, Phone Number {phoneNumber}, Hours {hours}")
    public ReserveParkingSlotPage leaveReservationFormEmpty(String plateNumber, String phoneNumber, String hours) {
        ElementActions.typeText(plateNumberField, plateNumber);
        ElementActions.typeText(phoneNumberField, phoneNumber);
        ElementActions.typeText(hoursField, hours);
        return this;
    }

    @Step("Select Leaf Site {siteName}")
    public ReserveParkingSlotPage selectLeafSite(String siteName) {
        ElementActions.selectDropdownByVisibleText(siteNameDropDown, siteName);
        return this;
    }

    @Step("Click On Book Ticket Button")
    public ReserveParkingSlotPage clickBookTicketButton() {
        ElementActions.clickElement(bookTicketButton);
        return this;
    }

    @Step("Check That Book Ticket Button Is Not Enabled ")
    public ReserveParkingSlotPage checkBookTicketButtonIsNotEnabled() {
        Assert.assertFalse(ElementActions.getElement(bookTicketButton).isEnabled(), "Button should be disabled");
        return this;
    }

    @Step("Asserting on {text} text")
    public ReserveParkingSlotPage assertOnReserveParkingSlotText(String text) {
        Assert.assertEquals(ElementActions.getText(reserveParkingSlotText), text);
        return this;
    }

}
