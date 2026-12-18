package com.demo.selenium.pages;

import com.demo.selenium.support.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object for /packages (packages.jsp). Contains locators and UI actions only.
 */
public class PackagesPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By welcomeUser = By.id("welcome-user");
    private final By codeInput = By.id("code");
    private final By nameInput = By.id("name");
    private final By basePriceInput = By.id("basePrice");
    private final By dailySlotsInput = By.id("dailySlots");
    private final By petTypeInput = By.id("petType");
    private final By saveButton = By.id("btn-save");
    private final By searchInput = By.id("search-input");
    private final By searchButton = By.id("btn-search");
    private final By successBanner = By.id("success-msg");
    private final By tableRows = By.cssSelector("#package-table tbody tr");

    public PackagesPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(TestConfig.getTimeoutSeconds()));
    }

    public PackagesPage waitUntilLoaded() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeUser));
        return this;
    }

    public String getWelcomeText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeUser)).getText();
    }

    public void fillAndSavePackage(String code, String name, String basePrice, String dailySlots, String petType) {
        type(codeInput, code);
        type(nameInput, name);
        type(basePriceInput, basePrice);
        type(dailySlotsInput, dailySlots);
        type(petTypeInput, petType);
        driver.findElement(saveButton).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(tableRows));
    }

    public void clickEditForId(String id) {
        By editBtn = By.id("btn-edit-" + id);
        wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
    }

    public void updateNameAndSave(String newName) {
        type(nameInput, newName);
        driver.findElement(saveButton).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(tableRows));
    }

    public void clickDeleteForId(String id) {
        By deleteBtn = By.id("btn-delete-" + id);
        wait.until(ExpectedConditions.elementToBeClickable(deleteBtn)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(successBanner));
    }

    public void search(String keyword) {
        type(searchInput, keyword);
        driver.findElement(searchButton).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("package-table")));
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successBanner)).getText();
    }

    public int getRowCount() {
        return driver.findElements(tableRows).size();
    }

    public boolean hasPackageCode(String code) {
        List<WebElement> rows = driver.findElements(By.cssSelector("#package-table tbody tr[data-package-code='" + code + "']"));
        return !rows.isEmpty();
    }

    public String findPackageIdByCode(String code) {
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#package-table tbody tr[data-package-code='" + code + "']")));
        return row.findElement(By.cssSelector("td:first-child")).getText().trim();
    }

    public String getPackageNameById(String id) {
        List<WebElement> rows = driver.findElements(tableRows);
        for (WebElement row : rows) {
            String rowId = row.findElement(By.cssSelector("td:first-child")).getText().trim();
            if (rowId.equals(id)) {
                return row.findElement(By.cssSelector("td:nth-child(3)")).getText().trim();
            }
        }
        return null;
    }

    private void type(By locator, String value) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        element.clear();
        element.sendKeys(value);
    }
}
