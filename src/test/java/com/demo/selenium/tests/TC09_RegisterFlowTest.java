package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import com.demo.selenium.support.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Selenium E2E tests for user registration flow (/register).
 */
public class TC09_RegisterFlowTest extends BaseTest {

    @Test(description = "TC_SE_01: Register new user with unique timestamped username and email")
    public void shouldRegisterSuccessfullyWithValidData() {
        // Arrange: generate unique username/email so repeated runs never collide
        String suffix = String.valueOf(System.currentTimeMillis() % 1_000_000);
        String username = "user_" + suffix;
        String email = username + "@petspa.vn";

        RegisterPage registerPage = new RegisterPage(driver).open();

        // Act: submit valid registration form
        registerPage.register(username, email, "Pass1234", "Pass1234");
        captureStepScreenshot("TC_SE_01_after_register");

        // Assert: redirected to /login?registered=true with success banner
        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(loginPage.isAtLoginPage(), "Should redirect to /login after registration");
        Assert.assertTrue(loginPage.getSuccessMessage().contains("Đăng ký tài khoản thành công"),
                "Success message should be displayed on login page");
    }

    @Test(description = "TC_SE_02: Register with mismatched confirmPassword shows error on /register")
    public void shouldShowErrorWhenConfirmPasswordDoesNotMatch() {
        // Arrange
        String suffix = String.valueOf(System.currentTimeMillis() % 1_000_000);
        RegisterPage registerPage = new RegisterPage(driver).open();

        // Act: submit form with mismatched confirmPassword
        registerPage.register("bad_" + suffix, "bad_" + suffix + "@petspa.vn", "Pass1234", "Wrong999");
        captureStepScreenshot("TC_SE_02_register_mismatch");

        // Assert: stays on /register and displays password mismatch error
        Assert.assertTrue(registerPage.isAtRegisterPage(), "Should stay on /register on validation error");
        Assert.assertTrue(registerPage.getErrorMessage().contains("không khớp"),
                "Error message should indicate confirmPassword mismatch");
    }
}
