package scenario2;

import java.net.MalformedURLException;
import java.time.Duration;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.Parameter;
import org.junit.jupiter.params.ParameterizedClass;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import support.SeleniumPlaygroundTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.openqa.selenium.support.ui.ExpectedConditions.presenceOfElementLocated;
import static org.openqa.selenium.support.ui.ExpectedConditions.urlContains;

@ParameterizedClass(name = "Twitter popup on {0} {1} / {2}")
@MethodSource("support.BrowserOsMatrix#browserOsCombinations")
class Scenario2Test extends SeleniumPlaygroundTest {
  @Parameter(0)
  String browserName;

  @Parameter(1)
  String browserVersion;

  @Parameter(2)
  String platformName;

  @BeforeEach
  void startBrowser() throws MalformedURLException {
    openPlayground(browserName, browserVersion, platformName,
        "Twitter popup - " + browserName + " " + browserVersion + " on " + platformName);
  }

  @Timeout(value = 20, unit = TimeUnit.SECONDS)
  @Test
  void followOnTwitterOpensNewWindowAndQuitClosesAllWindows() {
    dismissCookiePromptIfPresent();

    WebElement windowPopupLink =
        wait.until(presenceOfElementLocated(By.linkText("Window Popup Modal")));
    windowPopupLink.sendKeys(Keys.ENTER);
    wait.until(urlContains("window-popup-modal-demo"));
    wait.until(presenceOfElementLocated(By.cssSelector("main")));

    String originalWindowHandle = driver.getWindowHandle();
    Set<String> originalWindowHandles = driver.getWindowHandles();

    wait.until(presenceOfElementLocated(
        By.xpath("//a[normalize-space()='Follow On Twitter']"))).click();
    new WebDriverWait(driver, Duration.ofSeconds(10))
        .until(currentDriver ->
            currentDriver.getWindowHandles().size() > originalWindowHandles.size());

    Set<String> newWindowHandles = new HashSet<>(driver.getWindowHandles());
    newWindowHandles.removeAll(originalWindowHandles);
    assertEquals(1, newWindowHandles.size(), "The click should open one new window");

    String newWindowHandle = newWindowHandles.iterator().next();
    assertNotEquals(originalWindowHandle, newWindowHandle,
        "The new window should have a different handle ID");

    driver.quit();
    driver = null;
  }
}
