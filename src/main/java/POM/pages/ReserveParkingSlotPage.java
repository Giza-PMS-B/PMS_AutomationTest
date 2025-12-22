package POM.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import utils.ElementActions;

import java.security.PublicKey;

public class ReserveParkingSlotPage {
    private WebDriver driver;
    private By reserveParkingSlotText = By.xpath("//div[@class='booking-card']/div[@class='booking-header']/h1");
    private By siteNameDropDown = By.id("siteId");
    private By plateNumberField = By.id("plateNumber");
    private By phoneNumberField = By.id("phoneNumber");
    private By hoursField = By.id("hours");
    private By bookTicketButton = By.xpath("//button[@class='submit-button']");


    public ReserveParkingSlotPage(WebDriver driver) {
        this.driver = driver;
    }

    @Step
    public ReserveParkingSlotPage navigate() {
        driver.navigate().to(System.getProperty("baseUrl"));
        return this;
    }

    @Step
    public ReserveParkingSlotPage fillReservationForm(String siteName, String plateNumber, String phoneNumber, String hours) {
        ElementActions.selectDropdownByVisibleText(siteNameDropDown, siteName);
        ElementActions.typeText(plateNumberField, plateNumber);
        ElementActions.typeText(phoneNumberField, phoneNumber);
        ElementActions.typeText(hoursField, hours);
        return this;
    }

    @Step
    public ReserveParkingSlotPage selectLeafSite(String siteName) {
        ElementActions.selectDropdownByVisibleText(siteNameDropDown, siteName);
        return this;
    }

    @Step
    public ReserveParkingSlotPage clickBookTicketButton() {
        ElementActions.clickElement(bookTicketButton);
        return this;
    }

    @Step
    public ReserveParkingSlotPage checkBookTicketButtonIsNotEnabled() {
        Assert.assertFalse(ElementActions.getElement(bookTicketButton).isEnabled(), "Button should be disabled");
        return this;
    }

    public ReserveParkingSlotPage assertOnReserveParkingSlotText(String text) {
        Assert.assertEquals(ElementActions.getText(reserveParkingSlotText), text);
        return this;
    }

}
