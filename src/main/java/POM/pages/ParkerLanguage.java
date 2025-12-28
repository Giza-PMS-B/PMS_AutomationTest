package POM.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.ElementActions;

public class ParkerLanguage {
    private By langButtonLocator = By.xpath("//app-language-switcher/button[@class='lang-switcher']");
    private By reserveParkingSlotText = By.xpath("//div[@class='booking-card']/div[@class='booking-header']/h1");

    public void switchLanguage() {

        String headerText = ElementActions.getText(reserveParkingSlotText).trim();

        if (System.getProperty("language").equals("En") && !headerText.equalsIgnoreCase("Reserve Parking Slot")) {
            ElementActions.clickElement(langButtonLocator);
        }

        else if (System.getProperty("language").equals("AR") && !headerText.equalsIgnoreCase("حجز موقف سيارات")) {
            ElementActions.clickElement(langButtonLocator);
        }
    }
}
