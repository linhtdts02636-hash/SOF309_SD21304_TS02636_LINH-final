package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.PackagesPage;
import com.demo.selenium.support.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Selenium E2E tests for user login flow (/login).
 */
public class TC10_LoginFlowTest extends BaseTest {

    @Test(description = "TC_SE_03: Login with valid admin credentials redirects to /packages")
    public void shouldLoginSuccessfullyAsAdmin() {
        // Arrange
        LoginPage loginPage = new LoginPage(driver).open();

        // Act: authenticate with seeded admin account
        loginPage.loginAs("admin", "Admin123");
        PackagesPage packagesPage = new PackagesPage(driver).waitUntilLoaded();
        captureStepScreenshot("TC_SE_03_login_success");

        // Assert: welcome banner displays logged-in username
        Assert.assertTrue(packagesPage.getWelcomeText().contains("admin"),
                "Welcome header should contain username 'admin'");
    }

    @Test(description = "TC_SE_04: Login with locked account shows locked error message")
    public void shouldShowLockedErrorForLockedAccount() {
        // Arrange
        LoginPage loginPage = new LoginPage(driver).open();

        // Act
        loginPage.loginAs("locked", "Locked123");
        captureStepScreenshot("TC_SE_04_login_locked");

        // Assert: remains on /login and shows locked message (BR-AUTH-04)
        Assert.assertTrue(loginPage.isAtLoginPage(), "Locked user should remain on /login");
        Assert.assertTrue(loginPage.getErrorMessage().contains("khóa"),
                "Error banner should report locked account");
    }

    @Test(description = "TC_SE_05: Login with wrong password shows invalid credentials error")
    public void shouldShowErrorForWrongPassword() {
        // Arrange
        LoginPage loginPage = new LoginPage(driver).open();

        // Act
        loginPage.loginAs("admin", "WrongPass1");
        captureStepScreenshot("TC_SE_05_login_wrong_pass");

        // Assert
        Assert.assertTrue(loginPage.isAtLoginPage(), "Invalid credentials should remain on /login");
        Assert.assertTrue(loginPage.getErrorMessage().contains("không đúng"),
                "Error banner should indicate invalid username or password");
    }
}
