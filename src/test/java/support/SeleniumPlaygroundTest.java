package support;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.openqa.selenium.By;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.ie.InternetExplorerOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public abstract class SeleniumPlaygroundTest {
  protected static final String PLAYGROUND_URL =
      "https://www.testmuai.com/selenium-playground/";

  private static final String DEFAULT_HUB_URL = "https://hub.lambdatest.com/wd/hub";
  private static final Duration WAIT_TIMEOUT = Duration.ofSeconds(15);
  private static final By ALLOW_ALL_BUTTON = By.xpath("//button[normalize-space()='Allow all']");

  protected WebDriver driver;
  protected WebDriverWait wait;

  protected void openPlayground(
      String browserName, String browserVersion, String platformName, String testName)
      throws MalformedURLException {
    MutableCapabilities capabilities = browserCapabilities(browserName);
    capabilities.setCapability("browserVersion", browserVersion);
    capabilities.setCapability("platformName", platformName);

    HashMap<String, Object> testMuOptions = new HashMap<>();
    testMuOptions.put("username", requiredEnvironmentVariable("LT_USERNAME"));
    testMuOptions.put("accessKey", requiredEnvironmentVariable("LT_ACCESS_KEY"));
    testMuOptions.put("build", "junitcert");
    testMuOptions.put("name", testName);
    testMuOptions.put("network", true);
    testMuOptions.put("video", true);
    testMuOptions.put("visual", true);
    testMuOptions.put("console", true);
    capabilities.setCapability("LT:Options", testMuOptions);

    String hubUrl = System.getenv().getOrDefault("LT_HUB_URL", DEFAULT_HUB_URL);
    driver = new RemoteWebDriver(URI.create(hubUrl).toURL(), capabilities);
    driver.manage().timeouts().pageLoadTimeout(WAIT_TIMEOUT);
    wait = new WebDriverWait(driver, WAIT_TIMEOUT);
    driver.get(PLAYGROUND_URL);
    wait.until(ExpectedConditions.presenceOfElementLocated(
        By.linkText("Radio Buttons Demo")));
    wait.until(ExpectedConditions.presenceOfElementLocated(
        By.linkText("Window Popup Modal")));
  }

  @AfterEach
  protected void closeBrowser() {
    if (driver != null) {
      driver.quit();
    }
  }

  protected void dismissCookiePromptIfPresent() {
    List<WebElement> buttons = driver.findElements(ALLOW_ALL_BUTTON);
    for (WebElement button : buttons) {
      if (button.isDisplayed()) {
        wait.until(ExpectedConditions.elementToBeClickable(button)).click();
        return;
      }
    }
  }

  private static String requiredEnvironmentVariable(String name) {
    String value = System.getenv(name);
    if (value == null || value.isBlank()) {
      throw new IllegalStateException(
          "Set the " + name + " environment variable to run TestMu AI browser tests.");
    }
    return value;
  }

  private static MutableCapabilities browserCapabilities(String browserName) {
    MutableCapabilities capabilities = switch (browserName) {
      case "Chrome" -> new ChromeOptions();
      case "Firefox" -> new FirefoxOptions();
      case "MicrosoftEdge" -> new EdgeOptions();
      case "Internet Explorer" -> new InternetExplorerOptions();
      default -> throw new IllegalArgumentException("Unsupported browser: " + browserName);
    };
    capabilities.setCapability("browserName", browserName);
    return capabilities;
  }
}
