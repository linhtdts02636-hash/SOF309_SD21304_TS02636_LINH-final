package com.demo.selenium.support;

import com.aventstack.extentreports.ExtentTest;
import org.openqa.selenium.WebDriver;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

import java.net.HttpURLConnection;
import java.net.URI;

/**
 * Base class for Selenium tests handling server availability check, WebDriver lifecycle, and screenshots.
 */
@Listeners(TestListener.class)
public abstract class BaseTest {

    protected WebDriver driver;

    public WebDriver getDriver() {
        return driver;
    }

    @BeforeMethod(alwaysRun = true)
    public void setUpDriver() {
        // Skip gracefully when local AppServer is not running
        if (!isServerReachable(TestConfig.getBaseUrl() + "/login")) {
            throw new SkipException("AppServer is not reachable at " + TestConfig.getBaseUrl());
        }
        driver = DriverFactory.createDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    protected void captureStepScreenshot(String label) {
        if (driver == null) {
            return;
        }
        String path = TestListener.saveScreenshot(driver, label);
        ExtentTest test = TestListener.getCurrentTest();
        if (test != null && path != null) {
            test.info("Screenshot: " + label).addScreenCaptureFromPath(path);
        }
    }

    private boolean isServerReachable(String targetUrl) {
        try {
            HttpURLConnection conn = (HttpURLConnection) URI.create(targetUrl).toURL().openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(2000);
            conn.setReadTimeout(2000);
            int code = conn.getResponseCode();
            return code >= 200 && code < 500;
        } catch (Exception e) {
            return false;
        }
    }
}
