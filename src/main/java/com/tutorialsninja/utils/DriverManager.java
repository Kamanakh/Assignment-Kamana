package com.tutorialsninja.utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * WebDriver management utility using Java 17+ features
 */
public class DriverManager {
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
    private static final String DEFAULT_BROWSER = "chrome";
    private static final int IMPLICIT_WAIT_SECONDS = 10;

    /**
     * Browser types enumeration
     */
    public enum BrowserType {
        CHROME,
        FIREFOX,
        EDGE
    }

    /**
     * Initialize WebDriver based on browser type using enhanced switch with yield
     */
    public static void initializeDriver(BrowserType browserType) {
        if (driverThreadLocal.get() != null) {
            return; // Driver already initialized for this thread
        }

        WebDriver driver = switch (browserType) {
            case CHROME -> {
                WebDriverManager.chromedriver().setup();
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--start-maximized");
                options.addArguments("--disable-blink-features=AutomationControlled");
                options.addArguments("--remote-allow-origins=*");
                yield new ChromeDriver(options);
            }
            case FIREFOX -> {
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions options = new FirefoxOptions();
                options.addArguments("--start-maximized");
                yield new FirefoxDriver(options);
            }
            case EDGE -> {
                WebDriverManager.edgedriver().setup();
                EdgeOptions options = new EdgeOptions();
                options.addArguments("--start-maximized");
                yield new EdgeDriver(options);
            }
        };

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(IMPLICIT_WAIT_SECONDS));
        driver.manage().window().maximize();
        driverThreadLocal.set(driver);
    }

    /**
     * Initialize driver with default browser (Chrome)
     */
    public static void initializeDriver() {
        String browser = System.getProperty("browser", DEFAULT_BROWSER);
        BrowserType browserType = switch (browser.toLowerCase()) {
            case "firefox" -> BrowserType.FIREFOX;
            case "edge" -> BrowserType.EDGE;
            default -> BrowserType.CHROME;
        };
        initializeDriver(browserType);
    }

    /**
     * Get the current WebDriver instance
     */
    public static WebDriver getDriver() {
        if (driverThreadLocal.get() == null) {
            initializeDriver();
        }
        return driverThreadLocal.get();
    }

    /**
     * Quit the WebDriver and clean up
     */
    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception e) {
                System.err.println("Error quitting driver: " + e.getMessage());
            } finally {
                driverThreadLocal.remove();
            }
        }
    }

    /**
     * Check if driver is initialized
     */
    public static boolean isDriverInitialized() {
        return driverThreadLocal.get() != null;
    }
}
