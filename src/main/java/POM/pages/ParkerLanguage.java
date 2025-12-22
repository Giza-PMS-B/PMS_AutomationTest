package POM.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ParkerLanguage {
    private WebDriver driver;

    private By langButtonLocator = By.xpath("//app-language-switcher/button[@class='lang-switcher']");
    private By reserveParkingSlotText = By.xpath("//div[@class='booking-card']/div[@class='booking-header']/h1");

    public ParkerLanguage(WebDriver driver) {
        this.driver = driver;
    }

    public void switchLanguage() {

        String headerText = driver.findElement(reserveParkingSlotText).getText().trim();

        if (System.getProperty("language").equals("En") && !headerText.equalsIgnoreCase("Reserve Parking Slot")) {
            driver.findElement(langButtonLocator).click();
        }

        else if (System.getProperty("language").equals("AR") && !headerText.equalsIgnoreCase("حجز موقف سيارات")) {
            driver.findElement(langButtonLocator).click();
        }
    }
}
