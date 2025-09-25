package config;

import com.microsoft.playwright.*;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

public class BaseClass {

    // These variables will hold our Playwright objects.
    // We declare them here so they are accessible throughout the test suite.
    private static Playwright playwright;
    private static Browser browser;
    protected Page page;

    /**
     * This method runs once before the entire test suite starts.
     * It initializes Playwright and launches a browser instance.
     * We use @BeforeSuite to ensure the browser is only opened once for all tests.
     */
    @BeforeSuite
    public void setupSuite() {
        System.out.println("Setting up Playwright and launching browser...");
        playwright = Playwright.create();
        BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions();
        launchOptions.setHeadless(false); //
        browser = playwright.chromium().launch(launchOptions);
        System.out.println("Browser launched successfully.");
    }

    /**
     * This method runs before each individual test method.
     * It creates a new browser context and a new page for each test.
     * This ensures that each test runs in a clean, isolated environment.
     */
    @BeforeMethod
    public void setupTest() {
        System.out.println("Creating new browser context and page for the test...");
        Browser.NewContextOptions contextOptions = new Browser.NewContextOptions();
//        contextOptions.setViewportSize(1920, 1080); // Set viewport size for consistent testing
        BrowserContext context = browser.newContext(contextOptions);
        this.page = context.newPage();
        System.out.println("New page created.");
    }

    /**
     * This method runs after each individual test method.
     * It closes the page and browser context.
     * Closing the page after each test helps in memory management and ensures isolation.
     * The browser itself remains open for the next test.
     */
    @AfterMethod
    public void tearDownTest() {
        if (page != null) {
            System.out.println("Closing page and context...");
            page.close();
            page = null;
            System.out.println("Page and context closed.");
        }
    }

    /**
     * This method runs once after the entire test suite has finished.
     * It closes the browser and Playwright instance to free up all resources.
     * We use @AfterSuite to make sure this is the last thing that happens.
     */
    @AfterSuite
    public void tearDownSuite() {
        if (browser != null) {
            System.out.println("Closing browser...");
            browser.close();
            browser = null;
        }
        if (playwright != null) {
            System.out.println("Closing Playwright...");
            playwright.close();
            playwright = null;
            System.out.println("Playwright closed successfully. All resources released.");
        }
    }
}
