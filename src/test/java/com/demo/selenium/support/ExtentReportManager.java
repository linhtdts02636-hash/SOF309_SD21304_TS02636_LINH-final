package com.demo.selenium.support;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Singleton manager for ExtentReports HTML output.
 */
public final class ExtentReportManager {

    private static ExtentReports extent;

    private ExtentReportManager() {
    }

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            try {
                Path reportDir = Paths.get("target", "extent-reports");
                Files.createDirectories(reportDir);
                ExtentSparkReporter spark = new ExtentSparkReporter(
                        reportDir.resolve("selenium-report.html").toString());
                spark.config().setReportName("Pet Spa Mini — Selenium E2E Report");
                spark.config().setDocumentTitle("SOF309 Selenium Test Report");

                extent = new ExtentReports();
                extent.attachReporter(spark);
                extent.setSystemInfo("Base URL", TestConfig.getBaseUrl());
                extent.setSystemInfo("Headless", String.valueOf(TestConfig.isHeadless()));
            } catch (Exception e) {
                throw new RuntimeException("Failed to initialize ExtentReports", e);
            }
        }
        return extent;
    }
}
