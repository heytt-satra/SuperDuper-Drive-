package com.udacity.jwdnd.course1.cloudstorage;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.io.File;
import java.time.Duration;
import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CloudStorageApplicationTests {

    @LocalServerPort
    private int port;

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeAll
    static void beforeAll() {
        WebDriverManager.chromedriver().setup();
    }

    @BeforeEach
    public void beforeEach() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--window-size=1400,1200");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        this.driver = new ChromeDriver(options);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    @AfterEach
    public void afterEach() {
        if (this.driver != null) {
            this.driver.quit();
        }
    }

    private String getBaseUrl() {
        return "http://localhost:" + this.port;
    }

    private String uniqueUser(String prefix) {
        return prefix + System.nanoTime();
    }

    @Test
    public void getLoginPage() {
        driver.get(getBaseUrl() + "/login");
        Assertions.assertEquals("Login", driver.getTitle());
    }

    /**
     * PLEASE DO NOT DELETE THIS method.
     * Helper method for Udacity-supplied sanity checks.
     **/
    private void doMockSignUp(String firstName, String lastName, String userName, String password) {
        driver.get(getBaseUrl() + "/signup");
        wait.until(ExpectedConditions.titleContains("Sign Up"));

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inputFirstName")));
        WebElement inputFirstName = driver.findElement(By.id("inputFirstName"));
        inputFirstName.click();
        inputFirstName.sendKeys(firstName);

        WebElement inputLastName = driver.findElement(By.id("inputLastName"));
        inputLastName.click();
        inputLastName.sendKeys(lastName);

        WebElement inputUsername = driver.findElement(By.id("inputUsername"));
        inputUsername.click();
        inputUsername.sendKeys(userName);

        WebElement inputPassword = driver.findElement(By.id("inputPassword"));
        inputPassword.click();
        inputPassword.sendKeys(password);

        WebElement buttonSignUp = driver.findElement(By.id("buttonSignUp"));
        buttonSignUp.click();

        wait.until(ExpectedConditions.urlContains("/login"));
        Assertions.assertTrue(driver.findElement(By.id("success-msg")).getText().contains("You successfully signed up!"));
    }

    /**
     * PLEASE DO NOT DELETE THIS method.
     * Helper method for Udacity-supplied sanity checks.
     **/
    private void doLogIn(String userName, String password) {
        driver.get(getBaseUrl() + "/login");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inputUsername")));
        WebElement loginUserName = driver.findElement(By.id("inputUsername"));
        loginUserName.click();
        loginUserName.sendKeys(userName);

        WebElement loginPassword = driver.findElement(By.id("inputPassword"));
        loginPassword.click();
        loginPassword.sendKeys(password);

        WebElement loginButton = driver.findElement(By.id("login-button"));
        loginButton.click();

        wait.until(ExpectedConditions.titleContains("Home"));
    }

    private void clickTab(String tabId) {
        WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(By.id(tabId)));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", tab);
    }

    private void submitHiddenButton(String id) {
        ((JavascriptExecutor) driver).executeScript("document.getElementById(arguments[0]).click();", id);
    }

    private void continueFromResult() {
        wait.until(ExpectedConditions.titleContains("Result"));
        wait.until(ExpectedConditions.elementToBeClickable(By.id("continue-link"))).click();
        wait.until(ExpectedConditions.titleContains("Home"));
    }

    private List<WebElement> noteRows() {
        return driver.findElements(By.cssSelector("#noteTable tbody tr"));
    }

    private List<WebElement> credentialRows() {
        return driver.findElements(By.cssSelector("#credentialTable tbody tr"));
    }

    @Test
    public void testUnauthorizedUserCanAccessOnlyLoginAndSignup() {
        driver.get(getBaseUrl() + "/home");
        wait.until(ExpectedConditions.urlContains("/login"));
        Assertions.assertTrue(driver.getCurrentUrl().contains("/login"));

        driver.get(getBaseUrl() + "/login");
        wait.until(ExpectedConditions.titleContains("Login"));

        driver.get(getBaseUrl() + "/signup");
        wait.until(ExpectedConditions.titleContains("Sign Up"));
    }

    @Test
    public void testSignupLoginAndLogoutFlow() {
        String username = uniqueUser("user");
        String password = "password123";

        doMockSignUp("Flow", "Test", username, password);
        doLogIn(username, password);
        Assertions.assertEquals("Home", driver.getTitle());

        wait.until(ExpectedConditions.elementToBeClickable(By.id("logout-button"))).click();
        wait.until(ExpectedConditions.urlContains("/login"));

        driver.get(getBaseUrl() + "/home");
        wait.until(ExpectedConditions.urlContains("/login"));
        Assertions.assertTrue(driver.getCurrentUrl().contains("/login"));
    }

    /**
     * PLEASE DO NOT DELETE THIS TEST. You may modify this test to work with the
     * rest of your code.
     */
    @Test
    public void testRedirection() {
        doMockSignUp("Redirection", "Test", uniqueUser("RT"), "123");
        Assertions.assertTrue(driver.getCurrentUrl().contains("/login"));
    }

    /**
     * PLEASE DO NOT DELETE THIS TEST. You may modify this test to work with the
     * rest of your code.
     */
    @Test
    public void testBadUrl() {
        String username = uniqueUser("UT");
        doMockSignUp("URL", "Test", username, "123");
        doLogIn(username, "123");

        driver.get(getBaseUrl() + "/some-random-page");
        Assertions.assertFalse(driver.getPageSource().contains("Whitelabel Error Page"));
    }

    /**
     * PLEASE DO NOT DELETE THIS TEST. You may modify this test to work with the
     * rest of your code.
     */
    @Test
    public void testLargeUpload() {
        String username = uniqueUser("LFT");
        doMockSignUp("Large", "File", username, "123");
        doLogIn(username, "123");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("fileUpload")));
        WebElement fileSelectButton = driver.findElement(By.id("fileUpload"));
        fileSelectButton.sendKeys(new File("upload5m.zip").getAbsolutePath());

        WebElement uploadButton = driver.findElement(By.id("uploadButton"));
        uploadButton.click();

        wait.until(ExpectedConditions.titleContains("Result"));
        Assertions.assertFalse(driver.getPageSource().contains("HTTP Status 403"));
        Assertions.assertFalse(driver.getPageSource().contains("Whitelabel Error Page"));
    }

    @Test
    public void testCreateEditDeleteNote() {
        String username = uniqueUser("NOTE");
        String password = "password123";
        doMockSignUp("Note", "User", username, password);
        doLogIn(username, password);

        clickTab("nav-notes-tab");
        wait.until(ExpectedConditions.elementToBeClickable(By.id("add-note-button"))).click();

        String title = "First Title";
        String description = "First Description";

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("note-title")));
        driver.findElement(By.id("note-title")).sendKeys(title);
        driver.findElement(By.id("note-description")).sendKeys(description);
        submitHiddenButton("noteSubmit");
        continueFromResult();

        clickTab("nav-notes-tab");
        List<WebElement> rows = noteRows();
        Assertions.assertEquals(1, rows.size());
        Assertions.assertEquals(title, rows.get(0).findElement(By.cssSelector("th")).getText());
        Assertions.assertEquals(description, rows.get(0).findElement(By.cssSelector("td:last-child")).getText());

        rows.get(0).findElement(By.className("note-edit")).click();
        WebElement noteTitleInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("note-title")));
        noteTitleInput.clear();
        noteTitleInput.sendKeys("Updated Title");
        WebElement noteDescriptionInput = driver.findElement(By.id("note-description"));
        noteDescriptionInput.clear();
        noteDescriptionInput.sendKeys("Updated Description");
        submitHiddenButton("noteSubmit");
        continueFromResult();

        clickTab("nav-notes-tab");
        rows = noteRows();
        Assertions.assertEquals(1, rows.size());
        Assertions.assertEquals("Updated Title", rows.get(0).findElement(By.cssSelector("th")).getText());
        Assertions.assertEquals("Updated Description", rows.get(0).findElement(By.cssSelector("td:last-child")).getText());

        rows.get(0).findElement(By.className("note-delete")).click();
        continueFromResult();

        clickTab("nav-notes-tab");
        Assertions.assertTrue(noteRows().isEmpty());
    }

    @Test
    public void testCreateEditDeleteCredential() {
        String username = uniqueUser("CREDS");
        String password = "password123";
        doMockSignUp("Credential", "User", username, password);
        doLogIn(username, password);

        clickTab("nav-credentials-tab");
        wait.until(ExpectedConditions.elementToBeClickable(By.id("add-credential-button"))).click();

        String url = "https://example.com";
        String credentialUsername = "example-user";
        String credentialPassword = "top-secret";

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("credential-url")));
        driver.findElement(By.id("credential-url")).sendKeys(url);
        driver.findElement(By.id("credential-username")).sendKeys(credentialUsername);
        driver.findElement(By.id("credential-password")).sendKeys(credentialPassword);
        submitHiddenButton("credentialSubmit");
        continueFromResult();

        clickTab("nav-credentials-tab");
        List<WebElement> rows = credentialRows();
        Assertions.assertEquals(1, rows.size());
        Assertions.assertEquals(url, rows.get(0).findElement(By.cssSelector("th")).getText());
        Assertions.assertEquals(credentialUsername, rows.get(0).findElement(By.cssSelector("td:nth-child(3)")).getText());
        String encryptedPassword = rows.get(0).findElement(By.cssSelector("td:last-child")).getText();
        Assertions.assertNotEquals(credentialPassword, encryptedPassword);

        rows.get(0).findElement(By.className("credential-edit")).click();
        WebElement credentialPasswordInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("credential-password")));
        Assertions.assertEquals(credentialPassword, credentialPasswordInput.getAttribute("value"));

        WebElement credentialUrlInput = driver.findElement(By.id("credential-url"));
        credentialUrlInput.clear();
        credentialUrlInput.sendKeys("https://updated.example.com");

        WebElement credentialUsernameInput = driver.findElement(By.id("credential-username"));
        credentialUsernameInput.clear();
        credentialUsernameInput.sendKeys("updated-user");

        credentialPasswordInput.clear();
        credentialPasswordInput.sendKeys("new-secret");

        submitHiddenButton("credentialSubmit");
        continueFromResult();

        clickTab("nav-credentials-tab");
        rows = credentialRows();
        Assertions.assertEquals(1, rows.size());
        Assertions.assertEquals("https://updated.example.com", rows.get(0).findElement(By.cssSelector("th")).getText());
        Assertions.assertEquals("updated-user", rows.get(0).findElement(By.cssSelector("td:nth-child(3)")).getText());
        Assertions.assertNotEquals("new-secret", rows.get(0).findElement(By.cssSelector("td:last-child")).getText());

        rows.get(0).findElement(By.className("credential-delete")).click();
        continueFromResult();

        clickTab("nav-credentials-tab");
        Assertions.assertTrue(credentialRows().isEmpty());
    }
}
