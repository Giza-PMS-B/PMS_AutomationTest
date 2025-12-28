package POM.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.ElementActions;

public class ParkerLanguage {
    private By langButtonLocator = By.xpath("//button[@class='lang-switcher']");

    public void changeLanguage(String languageButtonLabel) {
        String headerText = ElementActions.getElement(langButtonLocator).getText();
        if (!headerText.equalsIgnoreCase(languageButtonLabel)) {
            ElementActions.clickElement(langButtonLocator);
        }
    }
}
