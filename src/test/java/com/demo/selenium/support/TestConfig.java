package com.demo.selenium.support;

/**
 * Centralized configuration for Selenium UI tests using system properties and environment variables.
 */
public final class TestConfig {

    private TestConfig() {
    }

    public static String getBaseUrl() {
        String prop = System.getProperty("baseUrl");
        if (prop != null && !prop.isBlank()) {
            return prop.trim();
        }
        String env = System.getenv("BASE_URL");
        return (env != null && !env.isBlank()) ? env.trim() : "http://localhost:8080";
    }

    public static boolean isHeadless() {
        String prop = System.getProperty("headless");
        if (prop != null && !prop.isBlank()) {
            return Boolean.parseBoolean(prop.trim());
        }
        String env = System.getenv("HEADLESS");
        if (env != null && !env.isBlank()) {
            return Boolean.parseBoolean(env.trim());
        }
        // Automatically enable headless mode when running on GitHub Actions CI
        return "true".equalsIgnoreCase(System.getenv("CI"));
    }

    public static int getTimeoutSeconds() {
        return Integer.parseInt(System.getProperty("timeoutSeconds", "10"));
    }
}
