package com.demo.selenium.support;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * TestNG listener that records ExtentReport entries and captures failure screenshots.
 */
public class TestListener implements ITestListener {

    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    public static ExtentTest getCurrentTest() {
        return CURRENT_TEST.get();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String name = result.getMethod().getMethodName();
        String desc = result.getMethod().getDescription();
        ExtentTest test = ExtentReportManager.getInstance()
                .createTest(desc != null && !desc.isBlank() ? desc : name);
        CURRENT_TEST.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.log(Status.PASS, "Test passed");
        }
        CURRENT_TEST.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.fail(result.getThrowable());
            Object instance = result.getInstance();
            if (instance instanceof BaseTest baseTest && baseTest.getDriver() != null) {
                String path = saveScreenshot(baseTest.getDriver(), result.getMethod().getMethodName() + "_FAIL");
                if (path != null) {
                    test.addScreenCaptureFromPath(path);
                }
            }
        }
        CURRENT_TEST.remove();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.log(Status.SKIP, result.getThrowable() != null ? result.getThrowable().getMessage() : "Skipped");
        }
        CURRENT_TEST.remove();
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentReportManager.getInstance().flush();
    }

    public static String saveScreenshot(WebDriver driver, String fileNamePrefix) {
        try {
            Path dir = Paths.get("target", "extent-reports", "screenshots");
            Files.createDirectories(dir);
            String fileName = fileNamePrefix + "_" + System.currentTimeMillis() + ".png";
            Path target = dir.resolve(fileName);
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Files.write(target, png);
            // Return relative path from target/extent-reports/selenium-report.html
            return "screenshots/" + fileName;
        } catch (IOException e) {
            return null;
        }
    }
}
