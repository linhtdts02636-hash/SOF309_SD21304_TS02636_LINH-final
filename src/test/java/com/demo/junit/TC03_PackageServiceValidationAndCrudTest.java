package com.demo.junit;

import com.demo.model.PetPackage;
import com.demo.repository.DataStore;
import com.demo.service.PackageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PackageService CRUD, search, and boundary validations (BR-PKG-02 to BR-PKG-07).
 */
class TC03_PackageServiceValidationAndCrudTest {

    private PackageService packageService;

    @BeforeEach
    void setUp() {
        // Reset seed packages (PK-001 .. PK-005) before each test
        DataStore.getInstance().reset();
        packageService = new PackageService();
    }

    @Test
    @DisplayName("TC_JU_08: Create package should trim fields and uppercase code")
    void shouldCreatePackageAndNormalizeCode() {
        // Act: create package with lowercase/padded code and padded text fields
        PetPackage created = packageService.create(" pk-099 ", "  Tắm Thư Giãn  ", 250_000, 15, " Chó ");

        // Assert: BR-PKG-02/03/06 normalization rules applied
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("PK-099", created.getCode());
        assertEquals("Tắm Thư Giãn", created.getName());
        assertEquals(250_000, created.getBasePrice());
        assertEquals(15, created.getDailySlots());
        assertEquals("Chó", created.getPetType());
    }

    @ParameterizedTest(name = "TC_JU_09: Invalid or duplicate code [{0}] should throw IllegalArgumentException")
    @ValueSource(strings = {"pk-001", "PK", "PK_001", "", "   ", "ABCDEFGHIJKLMNOP"})
    void shouldRejectInvalidOrDuplicatePackageCode(String code) {
        // Assert: duplicate (case-insensitive) or regex-violating codes are rejected per BR-PKG-02
        assertThrows(IllegalArgumentException.class,
                () -> packageService.create(code, "Gói Hợp Lệ", 150_000, 5, "Mèo"));
    }

    @Test
    @DisplayName("TC_JU_10: Boundary values for basePrice, dailySlots, name, and petType")
    void shouldValidateFieldBoundariesOnCreate() {
        String name100 = "A".repeat(100);
        String pet40 = "B".repeat(40);

        // Assert valid lower & upper boundaries succeed (BR-PKG-03..06)
        assertDoesNotThrow(() -> packageService.create("PK-MIN", "AB", 1, 0, "CD"));
        assertDoesNotThrow(() -> packageService.create("PK-MAX", name100, 20_000_000, 100, pet40));

        // Assert out-of-range values throw IllegalArgumentException
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> packageService.create("PK-E1", "Gói Test", 0, 5, "Chó")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> packageService.create("PK-E2", "Gói Test", 20_000_001, 5, "Chó")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> packageService.create("PK-E3", "Gói Test", 100_000, -1, "Chó")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> packageService.create("PK-E4", "Gói Test", 100_000, 101, "Chó")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> packageService.create("PK-E5", "A", 100_000, 5, "Chó")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> packageService.create("PK-E6", "Gói Test", 100_000, 5, "C"))
        );
    }

    @Test
    @DisplayName("TC_JU_11: Update package keeping same code succeeds; missing ID throws")
    void shouldUpdateExistingPackageAndRejectMissingId() {
        // Act: update package id=1 while keeping its own code PK-001 (BR-PKG-02)
        PetPackage updated = packageService.update(1, "PK-001", "Tắm Cơ Bản Plus", 180_000, 12, "Chó nhỏ");

        // Assert: updated fields persisted and nonexistent ID throws IllegalArgumentException
        assertEquals("Tắm Cơ Bản Plus", updated.getName());
        assertEquals(180_000, updated.getBasePrice());
        assertThrows(IllegalArgumentException.class,
                () -> packageService.update(9999, "PK-999", "Không tồn tại", 100_000, 1, "Mèo"));
    }

    @Test
    @DisplayName("TC_JU_12: Search by keyword and delete existing vs missing package")
    void shouldSearchAndDeletePackagesCorrectly() {
        // Act & Assert: empty search returns all 5 seeded packages
        assertEquals(5, packageService.search(null).size());
        assertEquals(5, packageService.search("   ").size());

        // Act & Assert: keyword search matches case-insensitively across code/name/petType
        List<PetPackage> catPackages = packageService.search("mèo");
        assertFalse(catPackages.isEmpty());
        assertTrue(catPackages.stream().allMatch(p ->
                p.getCode().toLowerCase().contains("mèo")
                        || p.getName().toLowerCase().contains("mèo")
                        || p.getPetType().toLowerCase().contains("mèo")));

        // Act & Assert: deleting id=1 reduces count; deleting missing id=9999 throws
        packageService.delete(1);
        assertNull(packageService.findById(1));
        assertThrows(IllegalArgumentException.class, () -> packageService.delete(9999));
    }
}
