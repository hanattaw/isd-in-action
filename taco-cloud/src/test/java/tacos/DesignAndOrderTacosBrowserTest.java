package tacos;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public class DesignAndOrderTacosBrowserTest {

  private static HtmlUnitDriver browser;

  @LocalServerPort
  private int port;

  @BeforeAll
  public static void setup() {
    browser = new HtmlUnitDriver();
    browser.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
  }

  @AfterAll
  public static void closeBrowser() {
    browser.quit();
  }

  @Test
  public void testDesignATacoPage_HappyPath() {
    openDesignAsNewUser();
    assertDesignPageElements();

    buildAndSubmitATaco("Basic Taco", "FLTO", "GRBF", "CHED", "TMTO", "SLSA");
    clickBuildAnotherTaco();
    buildAndSubmitATaco("Another Taco", "COTO", "CARN", "JACK", "LETC", "SRCR");
    assertThat(browser.findElements(By.cssSelector("tbody tr"))).hasSize(2);

    clickProceedToCheckout();
    fillInAndSubmitOrderForm();
    assertThat(browser.getCurrentUrl()).isEqualTo(homePageUrl());
  }

  @Test
  public void testDesignATacoPage_EmptyOrderInfo() {
    openDesignAsNewUser();
    assertDesignPageElements();

    buildAndSubmitATaco("Basic Taco", "FLTO", "GRBF", "CHED", "TMTO", "SLSA");
    clickProceedToCheckout();
    submitEmptyOrderForm();
    fillInAndSubmitOrderForm();
    assertThat(browser.getCurrentUrl()).isEqualTo(homePageUrl());
  }

  @Test
  public void testDesignATacoPage_InvalidOrderInfo() {
    openDesignAsNewUser();
    assertDesignPageElements();

    buildAndSubmitATaco("Basic Taco", "FLTO", "GRBF", "CHED", "TMTO", "SLSA");
    clickProceedToCheckout();
    submitInvalidOrderForm();
    fillInAndSubmitOrderForm();
    assertThat(browser.getCurrentUrl()).isEqualTo(homePageUrl());
  }

  private void openDesignAsNewUser() {
    browser.manage().deleteAllCookies();
    browser.get(homePageUrl());
    clickDesignATaco();
    assertThat(browser.getCurrentUrl()).isEqualTo(homePageUrl() + "login");

    String username = "browser-" + UUID.randomUUID();
    String password = "browser-test-password";

    browser.get(homePageUrl() + "register");
    WebElement registration = browser.findElement(By.id("registerForm"));
    registration.findElement(By.name("username")).sendKeys(username);
    registration.findElement(By.name("password")).sendKeys(password);
    registration.findElement(By.name("confirm")).sendKeys(password);
    registration.findElement(By.name("fullname")).sendKeys("Browser Test");
    registration.findElement(By.name("street")).sendKeys("1 Main Street");
    registration.findElement(By.name("city")).sendKeys("Test City");
    registration.findElement(By.name("state")).sendKeys("TX");
    registration.findElement(By.name("zip")).sendKeys("12345");
    registration.findElement(By.name("phone")).sendKeys("0800000000");
    registration.submit();

    assertThat(browser.getCurrentUrl()).isEqualTo(homePageUrl() + "login");
    WebElement login = browser.findElement(By.id("loginForm"));
    login.findElement(By.name("username")).sendKeys(username);
    login.findElement(By.name("password")).sendKeys(password);
    login.submit();

    assertThat(browser.getCurrentUrl()).doesNotStartWith(homePageUrl() + "login");
    browser.get(designPageUrl());
  }

  private void buildAndSubmitATaco(String name, String... ingredients) {
    assertDesignPageElements();

    for (String ingredient : ingredients) {
      browser.findElement(By.cssSelector("input[value='" + ingredient + "']")).click();
    }

    browser.findElement(By.cssSelector("input#name")).sendKeys(name);
    browser.findElement(By.id("designForm")).submit();
  }

  private void assertDesignPageElements() {
    assertThat(browser.getCurrentUrl()).isEqualTo(designPageUrl());
    assertThat(browser.findElements(By.className("ingredient-group"))).hasSize(6);

    WebElement wrapGroup = browser.findElement(By.cssSelector("div.ingredient-group#wraps"));
    assertThat(wrapGroup.findElements(By.tagName("div"))).hasSize(3);
    assertIngredient(wrapGroup, 0, "FLTO", "Flour Tortilla");
    assertIngredient(wrapGroup, 1, "COTO", "Corn Tortilla");

    WebElement proteinGroup = browser.findElement(By.cssSelector("div.ingredient-group#proteins"));
    assertThat(proteinGroup.findElements(By.tagName("div"))).hasSize(2);
    assertIngredient(proteinGroup, 0, "GRBF", "Ground Beef");
    assertIngredient(proteinGroup, 1, "CARN", "Carnitas");

    WebElement cheeseGroup = browser.findElement(By.cssSelector("div.ingredient-group#cheeses"));
    assertThat(cheeseGroup.findElements(By.tagName("div"))).hasSize(2);
    assertIngredient(cheeseGroup, 0, "CHED", "Cheddar");
    assertIngredient(cheeseGroup, 1, "JACK", "Monterrey Jack");

    WebElement veggieGroup = browser.findElement(By.cssSelector("div.ingredient-group#veggies"));
    assertThat(veggieGroup.findElements(By.tagName("div"))).hasSize(2);
    assertIngredient(veggieGroup, 0, "TMTO", "Diced Tomatoes");
    assertIngredient(veggieGroup, 1, "LETC", "Lettuce");

    WebElement sauceGroup = browser.findElement(By.cssSelector("div.ingredient-group#sauces"));
    assertThat(sauceGroup.findElements(By.tagName("div"))).hasSize(2);
    assertIngredient(sauceGroup, 0, "SLSA", "Salsa");
    assertIngredient(sauceGroup, 1, "SRCR", "Sour Cream");
  }

  private void fillInAndSubmitOrderForm() {
    assertThat(browser.getCurrentUrl()).startsWith(orderDetailsPageUrl());
    fillField("input#deliveryName", "Ima Hungry");
    fillField("input#deliveryStreet", "1234 Culinary Blvd.");
    fillField("input#deliveryCity", "Foodsville");
    fillField("input#deliveryState", "CO");
    fillField("input#deliveryZip", "81019");
    fillField("input#ccNumber", "4111111111111111");
    fillField("input#ccExpiration", "10/24");
    fillField("input#ccCVV", "123");
    browser.findElement(By.cssSelector("form")).submit();
  }

  private void submitEmptyOrderForm() {
    assertThat(browser.getCurrentUrl()).isEqualTo(currentOrderDetailsPageUrl());
    browser.findElement(By.cssSelector("form")).submit();
    assertThat(browser.getCurrentUrl()).isEqualTo(orderDetailsPageUrl());

    List<String> validationErrors = getValidationErrorTexts();
    assertThat(validationErrors).containsExactlyInAnyOrder(
        "Please correct the problems below and resubmit.",
        "Delivery name is required",
        "Street is required",
        "City is required",
        "State is required",
        "Zip code is required",
        "Not a valid credit card number",
        "Must be formatted MM/YY",
        "Invalid CVV");
  }

  private void submitInvalidOrderForm() {
    assertThat(browser.getCurrentUrl()).startsWith(orderDetailsPageUrl());
    fillField("input#deliveryName", "I");
    fillField("input#deliveryStreet", "1");
    fillField("input#deliveryCity", "F");
    fillField("input#deliveryState", "C");
    fillField("input#deliveryZip", "8");
    fillField("input#ccNumber", "1234432112344322");
    fillField("input#ccExpiration", "14/91");
    fillField("input#ccCVV", "1234");
    browser.findElement(By.cssSelector("form")).submit();
    assertThat(browser.getCurrentUrl()).isEqualTo(orderDetailsPageUrl());

    List<String> validationErrors = getValidationErrorTexts();
    assertThat(validationErrors).containsExactlyInAnyOrder(
        "Please correct the problems below and resubmit.",
        "Not a valid credit card number",
        "Must be formatted MM/YY",
        "Invalid CVV");
  }

  private List<String> getValidationErrorTexts() {
    return browser.findElements(By.className("validationError")).stream()
        .map(WebElement::getText)
        .collect(Collectors.toList());
  }

  private void fillField(String selector, String value) {
    WebElement field = browser.findElement(By.cssSelector(selector));
    field.clear();
    field.sendKeys(value);
  }

  private void assertIngredient(WebElement ingredientGroup,
      int ingredientIndex, String id, String name) {
    List<WebElement> ingredients = ingredientGroup.findElements(By.tagName("div"));
    WebElement ingredient = ingredients.get(ingredientIndex);
    assertThat(ingredient.findElement(By.tagName("input")).getAttribute("value"))
        .isEqualTo(id);
    assertThat(ingredient.findElement(By.tagName("span")).getText())
        .isEqualTo(name);
  }

  private void clickDesignATaco() {
    assertThat(browser.getCurrentUrl()).isEqualTo(homePageUrl());
    browser.findElement(By.id("design")).click();
  }

  private void clickBuildAnotherTaco() {
    assertThat(browser.getCurrentUrl()).isEqualTo(cartPageUrl());
    browser.findElement(By.id("another")).click();
  }

  private void clickProceedToCheckout() {
    assertThat(browser.getCurrentUrl()).isEqualTo(cartPageUrl());
    browser.findElement(By.id("checkout")).click();
  }

  private String designPageUrl() {
    return homePageUrl() + "design";
  }

  private String homePageUrl() {
    return "http://localhost:" + port + "/";
  }

  private String cartPageUrl() {
    return homePageUrl() + "cart";
  }

  private String orderDetailsPageUrl() {
    return homePageUrl() + "orders";
  }

  private String currentOrderDetailsPageUrl() {
    return homePageUrl() + "orders/current";
  }
}