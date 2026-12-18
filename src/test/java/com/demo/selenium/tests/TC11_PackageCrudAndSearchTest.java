package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.PackagesPage;
import com.demo.selenium.support.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Selenium E2E tests for Package CRUD and Search flows (/packages).
 */
public class TC11_PackageCrudAndSearchTest extends BaseTest {

    private PackagesPage loginAsAdminAndOpenPackages() {
        new LoginPage(driver).open().loginAs("admin", "Admin123");
        return new PackagesPage(driver).waitUntilLoaded();
    }

    private String generateUniquePackageCode() {
        // Format PK-<6 digits> matches ^[A-Z0-9-]{3,15}$
        long suffix = System.currentTimeMillis() % 1_000_000;
        return String.format("PK-%06d", suffix);
    }

    @Test(description = "TC_SE_06: Create new spa package and verify it appears in table")
    public void shouldCreateNewPackageSuccessfully() {
        // Arrange
        PackagesPage packagesPage = loginAsAdminAndOpenPackages();
        String code = generateUniquePackageCode();

        // Act
        packagesPage.fillAndSavePackage(code, "Spa Thư Giãn " + code, "350000", "10", "Chó & Mèo");
        captureStepScreenshot("TC_SE_06_create_package");

        // Assert
        Assert.assertTrue(packagesPage.getSuccessMessage().contains("Thêm gói"),
                "Success banner should confirm package creation");
        Assert.assertTrue(packagesPage.hasPackageCode(code),
                "Newly created package code should appear in #package-table");
    }

    @Test(description = "TC_SE_07: Search packages by keyword filters table rows")
    public void shouldSearchPackagesByKeyword() {
        // Arrange
        PackagesPage packagesPage = loginAsAdminAndOpenPackages();

        // Act: search for seeded package PK-001
        packagesPage.search("PK-001");
        captureStepScreenshot("TC_SE_07_search_package");

        // Assert
        Assert.assertTrue(packagesPage.hasPackageCode("PK-001"), "Search should return PK-001");
        Assert.assertEquals(packagesPage.getRowCount(), 1, "Search for unique code PK-001 should yield 1 row");
    }

    @Test(description = "TC_SE_08: Edit existing package must update record without creating duplicate [Exposes Seeded Bug #3]")
    public void shouldUpdateExistingPackageWithoutDuplication() {
        // Arrange: create a dedicated package first so seed data stays intact
        PackagesPage packagesPage = loginAsAdminAndOpenPackages();
        String code = generateUniquePackageCode();
        packagesPage.fillAndSavePackage(code, "Gói Gốc " + code, "200000", "5", "Mèo");
        String targetId = packagesPage.findPackageIdByCode(code);
        int countBeforeEdit = packagesPage.getRowCount();

        // Act: click Edit on targetId and save updated name
        packagesPage.clickEditForId(targetId);
        String updatedName = "Gói Đã Sửa " + code;
        packagesPage.updateNameAndSave(updatedName);
        captureStepScreenshot("TC_SE_08_update_package");

        // Assert: BR-PKG-07 requires updating the same record (row count unchanged, name updated)
        Assert.assertEquals(packagesPage.getRowCount(), countBeforeEdit,
                "Updating an existing package must not insert a new row");
        Assert.assertEquals(packagesPage.getPackageNameById(targetId), updatedName,
                "Target package row should display the updated name");
    }

    @Test(description = "TC_SE_09: Delete created package removes it from table")
    public void shouldDeletePackageSuccessfully() {
        // Arrange: create a temporary package to delete
        PackagesPage packagesPage = loginAsAdminAndOpenPackages();
        String code = generateUniquePackageCode();
        packagesPage.fillAndSavePackage(code, "Gói Xóa " + code, "150000", "4", "Chó");
        String targetId = packagesPage.findPackageIdByCode(code);

        // Act
        packagesPage.clickDeleteForId(targetId);
        captureStepScreenshot("TC_SE_09_delete_package");

        // Assert
        Assert.assertTrue(packagesPage.getSuccessMessage().contains("xóa"),
                "Success banner should confirm deletion");
        Assert.assertFalse(packagesPage.hasPackageCode(code),
                "Deleted package should no longer appear in #package-table");
    }
}
