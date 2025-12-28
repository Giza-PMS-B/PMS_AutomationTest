package POM.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import utils.ElementActions;

public class ParkingTicketPage {
    private By bookingConfirmedText = By.xpath("//div[@class='ticket-card']/div[@class='ticket-header']/p");
    private By ticket_siteNameText = By.xpath("(//div[@class='ticket-details']/div[@class='detail-row']/span[@class='detail-value'])[2]");
    private By ticket_plateNumberText = By.xpath("(//div[@class='ticket-details']/div[@class='detail-row']/span[@class='detail-value'])[3]");
    private By ticket_phoneNumberText = By.xpath("(//div[@class='ticket-details']/div[@class='detail-row']/span[@class='detail-value'])[4]");
    private By ticket_hoursText = By.xpath("(//div[@class='ticket-details']/div[@class='detail-row']/span[@class='detail-value'])[5]");

    @Step("Assert On Booking Confirmed Text")
    public ParkingTicketPage assertOnBookingConfirmedText(String text) {
        Assert.assertEquals(ElementActions.getText(bookingConfirmedText), text);
        return this;
    }

    @Step("Asserting On Ticket Site Name")
    public ParkingTicketPage assertOnSiteNameText(String text) {
        Assert.assertTrue(ElementActions.getText(ticket_siteNameText).contains(text));
        return this;
    }

    @Step("Assert on Ticket Plate Number")
    public ParkingTicketPage assertOnPlateNumberText(String text) {
        Assert.assertEquals(ElementActions.getText(ticket_plateNumberText), text);
        return this;
    }

    @Step("Assert on Ticket Phone Number")
    public ParkingTicketPage assertOnPhoneNumberText(String text) {
        Assert.assertEquals(ElementActions.getText(ticket_phoneNumberText), text);
        return this;
    }

    @Step("Assert on Ticket Parking Hours")
    public ParkingTicketPage assertOnHoursText(String text) {
        Assert.assertEquals(ElementActions.getText(ticket_hoursText), text);
        return this;
    }

}
