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
        
        // For maximize in headless mode, use a large explicit size instead of maximize()
        // In headless mode, maximize() doesn't work reliably, so we use explicit large size
        if (maximizeWindow && headless) {
            // Use a very large size for headless mode to ensure all elements are visible
            // Minimum 1920x1080, but prefer larger if specified
            windowWidth = Math.max(windowWidth, 1920);
            windowHeight = Math.max(windowHeight, 1080);
            System.out.println("Headless mode with maximize: Using explicit large window size: " + windowWidth + "x" + windowHeight);
        } else if (headless && !maximizeWindow) {
            // Even without maximize, ensure headless mode has reasonable size
            windowWidth = Math.max(windowWidth, 1280);
            windowHeight = Math.max(windowHeight, 720);
        }
        
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("profile.managed_default_content_settings.images", 2); // block images
        prefs.put("profile.managed_default_content_settings.ads", 2);    // block ads
        switch (browser.toLowerCase().trim()) {
            case "chrome":
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.setExperimentalOption("prefs", prefs);
                if (headless) {
                    chromeOptions.addArguments("--headless=new");
                    // For headless Chrome, ensure large viewport
                    chromeOptions.addArguments("--window-size=" + windowWidth + "," + windowHeight);
                    chromeOptions.addArguments("--disable-gpu");
                    chromeOptions.addArguments("--no-sandbox");
                } else {
                    chromeOptions.addArguments("--window-size=" + windowWidth + "," + windowHeight);
                }
                driver = new ChromeDriver(chromeOptions);
                break;

            case "firefox":
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) {
                    firefoxOptions.addArguments("--headless");
                    firefoxOptions.addArguments("--width=" + windowWidth);
                    firefoxOptions.addArguments("--height=" + windowHeight);
                } else {
                    firefoxOptions.addArguments("--width=" + windowWidth);
                    firefoxOptions.addArguments("--height=" + windowHeight);
                }
                driver = new FirefoxDriver(firefoxOptions);
                break;

            case "edge":
                EdgeOptions edgeOptions = new EdgeOptions();
                edgeOptions.setExperimentalOption("prefs", prefs);
                if (headless) {
                    edgeOptions.addArguments("--headless=new");
                    edgeOptions.addArguments("--window-size=" + windowWidth + "," + windowHeight);
                    edgeOptions.addArguments("--disable-gpu");
                    edgeOptions.addArguments("--no-sandbox");
                } else {
                    edgeOptions.addArguments("--window-size=" + windowWidth + "," + windowHeight);
                }
                driver = new EdgeDriver(edgeOptions);
                break;

            default:
                throw new IllegalArgumentException("Browser not supported: " + browser);
        }
        
        // Set window size programmatically (works for all browsers, ensures size is correct)
        // In headless mode with maximize, we already set a large size, but verify it's applied
        if (maximizeWindow && !headless) {
            // Only try maximize() in non-headless mode
            try {
                driver.manage().window().maximize();
                System.out.println("Window maximized successfully");
            } catch (Exception e) {
                System.out.println("Failed to maximize window, using specified size: " + windowWidth + "x" + windowHeight);
                driver.manage().window().setSize(new Dimension(windowWidth, windowHeight));
            }
        } else {
            // For headless mode or when not maximizing, set explicit size
            driver.manage().window().setSize(new Dimension(windowWidth, windowHeight));
            Dimension actualSize = driver.manage().window().getSize();
            System.out.println("Window size set to: " + actualSize.getWidth() + "x" + actualSize.getHeight());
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
