package POM.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import utils.ElementActions;

public class ParkingTicketPage {
    private WebDriver driver;
    private By bookingConfirmedText = By.xpath("//div[@class='ticket-card']/div[@class='ticket-header']/p");
    private By ticketIDText = By.xpath("//div[@class='ticket-details']/div[@class='detail-row']/span");
    private By siteNameText = By.cssSelector("body > app-root > app-ticket-details > div > div > div.ticket-details > div:nth-child(1) > span.detail-label");
    private By plateNumberText = By.cssSelector("body > app-root > app-ticket-details > div > div > div.ticket-details > div:nth-child(1) > span.detail-label");

    public ParkingTicketPage(WebDriver driver) {
        this.driver = driver;
    }

    public ParkingTicketPage assertOnBookingConfirmedText(String text) {
        Assert.assertEquals(ElementActions.getText(bookingConfirmedText), text);
        return this;
    }

    public ParkingTicketPage assertOnPlateNumberText(String text) {
        Assert.assertEquals(ElementActions.getText(plateNumberText), text);
        return this;
    }

    public ParkingTicketPage assertOnSiteNameText(String text) {
        Assert.assertEquals(ElementActions.getText(siteNameText), text);
        return this;
    }

    public ParkingTicketPage assertOnTicketIDText(String text) {
        Assert.assertEquals(ElementActions.getText(ticketIDText), text);
        return this;
    }


}
