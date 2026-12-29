package scenario1;

import java.net.MalformedURLException;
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
import support.SeleniumPlaygroundTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.openqa.selenium.support.ui.ExpectedConditions.presenceOfElementLocated;
import static org.openqa.selenium.support.ui.ExpectedConditions.urlContains;

@ParameterizedClass(name = "Female radio selection on {0} {1} / {2}")
@MethodSource("support.BrowserOsMatrix#browserOsCombinations")
class ScenarioTest extends SeleniumPlaygroundTest {
  private static final String EXPECTED_MESSAGE = "Radio button 'Female' is checked";

  @Parameter(0)
  String browserName;

  @Parameter(1)
  String browserVersion;

  @Parameter(2)
  String platformName;

  @BeforeEach
  void startBrowser() throws MalformedURLException {
    openPlayground(browserName, browserVersion, platformName,
        "Radio selection - " + browserName + " " + browserVersion + " on " + platformName);
  }

  @Timeout(value = 20, unit = TimeUnit.SECONDS)
  @Test
  void selectingFemaleDisplaysCheckedMessage() {
    dismissCookiePromptIfPresent();

    WebElement radioButtonsLink =
        wait.until(presenceOfElementLocated(By.linkText("Radio Buttons Demo")));
    radioButtonsLink.sendKeys(Keys.ENTER);
    wait.until(urlContains("radiobutton-demo"));

    WebElement femaleRadio = wait.until(presenceOfElementLocated(
        By.cssSelector("input[name='optradio'][value='Female']")));
    femaleRadio.click();

    wait.until(presenceOfElementLocated(
        By.xpath("//button[normalize-space()='Get value']"))).click();

    WebElement result = wait.until(presenceOfElementLocated(
        By.xpath("//p[normalize-space()=\"Radio button 'Female' is checked\"]")));
    assertEquals(EXPECTED_MESSAGE, result.getText().trim());
  }
}
