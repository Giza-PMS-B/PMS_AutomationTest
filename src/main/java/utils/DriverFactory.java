package utils;

import io.qameta.allure.Step;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.util.HashMap;
import java.util.Map;

public class DriverFactory {

    private static WebDriver driver;
    private static final int DEFAULT_WIDTH = 1920;
    private static final int DEFAULT_HEIGHT = 1080;

    public static void InitializeDriver() {
        InitializeDriver(System.getProperty("browser"), Boolean.parseBoolean(System.getProperty("headless")), Boolean.parseBoolean(System.getProperty("windowMaximize")));
    }

    public static void InitializeDriver(String browser, boolean headless, boolean maximizeWindow) {
        // Get window size from system property or use defaults
        int windowWidth = DEFAULT_WIDTH;
        int windowHeight = DEFAULT_HEIGHT;
        
        String windowSize = System.getProperty("windowSize");
        if (windowSize != null && !windowSize.isEmpty()) {
            try {
                String[] dimensions = windowSize.split("[xX,]");
                if (dimensions.length == 2) {
                    windowWidth = Integer.parseInt(dimensions[0].trim());
                    windowHeight = Integer.parseInt(dimensions[1].trim());
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid windowSize format, using default: " + DEFAULT_WIDTH + "x" + DEFAULT_HEIGHT);
            }
        }
        
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("profile.managed_default_content_settings.images", 2); // block images
        prefs.put("profile.managed_default_content_settings.ads", 2);    // block ads
        switch (browser.toLowerCase().trim()) {
            case "chrome":
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.setExperimentalOption("prefs", prefs);
                if (headless) chromeOptions.addArguments("--headless=new");
                chromeOptions.addArguments("--window-size=" + windowWidth + "," + windowHeight);
                driver = new ChromeDriver(chromeOptions);
                break;

            case "firefox":
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) firefoxOptions.addArguments("--headless");
                firefoxOptions.addArguments("--width=" + windowWidth);
                firefoxOptions.addArguments("--height=" + windowHeight);
                driver = new FirefoxDriver(firefoxOptions);
                break;

            case "edge":
                EdgeOptions edgeOptions = new EdgeOptions();
                edgeOptions.setExperimentalOption("prefs", prefs);
                if (headless) edgeOptions.addArguments("--headless=new");
                edgeOptions.addArguments("--window-size=" + windowWidth + "," + windowHeight);
                driver = new EdgeDriver(edgeOptions);
                break;

            default:
                throw new IllegalArgumentException("Browser not supported: " + browser);
        }
        
        // Set window size programmatically (works for all browsers, overrides command line args if needed)
        if (maximizeWindow) {
            try {
                driver.manage().window().maximize();
                // Verify maximize worked, especially important in headless mode
                Dimension actualSize = driver.manage().window().getSize();
                // If maximize didn't work (size is still small), set a large size manually
                if (actualSize.getWidth() < 1024 || actualSize.getHeight() < 768) {
                    System.out.println("Maximize may not have worked in headless mode, setting large window size: " + windowWidth + "x" + windowHeight);
                    driver.manage().window().setSize(new Dimension(windowWidth, windowHeight));
                }
            } catch (Exception e) {
                System.out.println("Failed to maximize window, using specified size: " + windowWidth + "x" + windowHeight);
                driver.manage().window().setSize(new Dimension(windowWidth, windowHeight));
            }
        } else {
            driver.manage().window().setSize(new Dimension(windowWidth, windowHeight));
        }
    }

    public static WebDriver getDriver() {
        return driver;
    }

    @Step("Quit the browser")
    public static void quitDriver() {
        driver.quit();
    }
}
