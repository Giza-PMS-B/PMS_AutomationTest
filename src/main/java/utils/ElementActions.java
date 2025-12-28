package utils;

<<<<<<< HEAD
import io.qameta.allure.Step;
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.time.Duration;
import java.util.List;

public class ElementActions {

<<<<<<< HEAD
    private static WebDriver driver() {
=======
    private static WebDriver driver(){
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
        return DriverFactory.getDriver();
    }

    /////////////////////////////////////////////Bacis Methods//////////////////////////////////////////////////
<<<<<<< HEAD

    @Step("Get the element located by: [{locator}]")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static WebElement getElement(By locator) {
        return WaitUtils.waitForVisibility(locator);
    }

<<<<<<< HEAD
    @Step("Get all elements located by: [{locator}]")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static List<WebElement> getElements(By locator) {
        WebDriverWait wait = new WebDriverWait(driver(), Duration.ofSeconds(10));
        return wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
    }

<<<<<<< HEAD
    @Step("Get text from element located by: [{locator}]")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static String getText(By locator) {
        return getElement(locator).getText();
    }

    /////////////////////////////////////////////Mouse Methods//////////////////////////////////////////////////
<<<<<<< HEAD

    @Step("Click on element located in : [{locator}]")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static void clickElement(By locator) {
        getElement(locator).click();
    }

<<<<<<< HEAD
    @Step("Double-click on element located by: [{locator}]")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static void doubleClickOnElement(By locator) {
        Actions actions = new Actions(driver());
        actions.doubleClick(getElement(locator)).perform();
    }

<<<<<<< HEAD
    @Step("Right-click on element located by: [{locator}]")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static void rightClickOnElement(By locator) {
        Actions actions = new Actions(driver());
        actions.contextClick(getElement(locator)).perform();
    }

<<<<<<< HEAD
    @Step("Click and hold on element located by: [{locator}]")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static void clickAndHold(By locator) {
        Actions actions = new Actions(driver());
        actions.clickAndHold(getElement(locator)).perform();
    }

<<<<<<< HEAD
    @Step("Drag and drop element from [{sourceLocator}] to [{targetLocator}]")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static void dragAndDrop(By sourceLocator, By targetLocator) {
        Actions actions = new Actions(driver());
        actions.dragAndDrop(getElement(sourceLocator), getElement(targetLocator)).perform();
    }

<<<<<<< HEAD
    @Step("Scroll to element located by: [{locator}]")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static void scrollToElement(By locator) {
        Actions actions = new Actions(driver());
        actions.scrollToElement(getElement(locator)).perform();
    }

<<<<<<< HEAD
    @Step("Hover over element located by: [{locator}]")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static void hoverOverElement(By locator) {
        Actions actions = new Actions(driver());
        actions.moveToElement(getElement(locator)).perform();
    }

<<<<<<< HEAD
    @Step("Hover over element located by [{locator}] and click")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static void hoverAndClick(By locator) {
        Actions actions = new Actions(driver());
        actions.moveToElement(getElement(locator)).click().perform();
    }

<<<<<<< HEAD
    @Step("Release the mouse button")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static void releaseMouse() {
        Actions actions = new Actions(driver());
        actions.release().perform();
    }

<<<<<<< HEAD
    @Step("Select dropdown option by visible text: [{visibleText}] from element located by: [{locator}]")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static void selectDropdownByVisibleText(By locator, String visibleText) {
        new Select(WaitUtils.waitForVisibility(locator)).selectByVisibleText(visibleText);
    }

<<<<<<< HEAD
    @Step("Select dropdown option by value: [{value}] from element located by: [{locator}]")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static void selectDropdownByValue(By locator, String value) {
        new Select(WaitUtils.waitForVisibility(locator)).selectByValue(value);
    }

<<<<<<< HEAD
    @Step("Select dropdown option by index: [{index}] from element located by: [{locator}]")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static void selectDropdownByIndex(By locator, int index) {
        new Select(WaitUtils.waitForVisibility(locator)).selectByIndex(index);
    }

<<<<<<< HEAD
    @Step("Check the checkbox located by: [{locator}] if unchecked")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static void checkCheckbox(By locator) {
        WebElement checkbox = getElement(locator);
        if (!checkbox.isSelected()) {
            checkbox.click();
        }
    }

<<<<<<< HEAD
    @Step("Uncheck the checkbox located by: [{locator}] if checked")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static void uncheckCheckbox(By locator) {
        WebElement checkbox = getElement(locator);
        if (checkbox.isSelected()) {
            checkbox.click();
        }
    }

<<<<<<< HEAD
    @Step("Select the radio button located by: [{locator}] if not selected")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static void selectRadioButton(By locator) {
        WebElement radioButton = getElement(locator);
        if (!radioButton.isSelected()) {
            radioButton.click();
        }
    }

    /////////////////////////////////////////////Keyboard Methods//////////////////////////////////////////////////
<<<<<<< HEAD

    @Step("Clear and type text: [{text}] in element located by: [{locator}]")
=======
    public static void typeText(By locator, String text) {
        getElement(locator).sendKeys(text);
    }

    public static void enterKey(By locator, Keys key) {
        getElement(locator).sendKeys(key);
    }

    public static void enterKeyCombination(By locator, Keys key1, Keys key2) {
        getElement(locator).sendKeys(Keys.chord(key1, key2));
    }

>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static void clearAndTypeText(By locator, String text) {
        getElement(locator).clear();
        getElement(locator).sendKeys(text);
    }

<<<<<<< HEAD
    @Step("type text: [{text}] in element located by: [{locator}]")
    public static void typeText(By locator, String text) {
        getElement(locator).sendKeys(text);
    }

    @Step("Send key [{key}] to element located by: [{locator}]")
    public static void enterKey(By locator, Keys key) {
        getElement(locator).sendKeys(key);
    }

    @Step("Send key combination [{key1}] + [{key2}] to element located by: [{locator}]")
    public static void enterKeyCombination(By locator, Keys key1, Keys key2) {
        getElement(locator).sendKeys(Keys.chord(key1, key2));
    }

    @Step("Copy text from element located by [{sourceLocator}] and paste into element located by [{targetLocator}]")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static void copyAndPasteText(By sourceLocator, By targetLocator) {
        getElement(sourceLocator).sendKeys(Keys.chord(Keys.CONTROL, "a"));
        getElement(sourceLocator).sendKeys(Keys.chord(Keys.CONTROL, "c"));
        getElement(targetLocator).sendKeys(Keys.chord(Keys.CONTROL, "v"));
    }

<<<<<<< HEAD
    /////////////////////////////////////////////Generic Methods//////////////////////////////////////////////////

    @Step("Upload file located by: [{Locator}] with file path: [{path}]")
=======

    /////////////////////////////////////////////Generic Methods//////////////////////////////////////////////////
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static void uploadFile(By Locator, String path) {
        ElementActions.getElement(Locator).sendKeys(path);
    }

<<<<<<< HEAD
    @Step("Perform basic authentication using Robot with username: [{name}] and password: [{pass}]")
=======
>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
    public static void basicAuthUsingRobot(String name, String pass) throws AWTException {
        Robot robot = new Robot();
        WaitUtils.setImplicitWait(1); // Small wait to allow the popup to appear.

        // Type username
        for (char c : name.toCharArray()) {
            int keyCode = KeyEvent.getExtendedKeyCodeForChar(c);
            robot.keyPress(keyCode);
            robot.keyRelease(keyCode);
        }

        // Press TAB to move to the password field
        robot.keyPress(KeyEvent.VK_TAB);
        robot.keyRelease(KeyEvent.VK_TAB);

        // Type password
        for (char c : pass.toCharArray()) {
            int keyCode = KeyEvent.getExtendedKeyCodeForChar(c);
            robot.keyPress(keyCode);
            robot.keyRelease(keyCode);
        }

        // Press ENTER to submit the credentials
        robot.keyPress(KeyEvent.VK_ENTER);
        robot.keyRelease(KeyEvent.VK_ENTER);
    }
<<<<<<< HEAD
=======

>>>>>>> 6e708bf (Adding Add Polygon Test Cases)
}
