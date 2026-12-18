package com.demo.junit;

import com.demo.repository.DataStore;
import com.demo.service.SpaBillService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for SpaBillService.calculateBill covering BR-SPA-01 to BR-SPA-04.
 */
class TC04_SpaBillServiceCalculationTest {

    private SpaBillService spaBillService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        spaBillService = new SpaBillService();
    }

    @ParameterizedTest(name = "TC_JU_13: basePrice={0}, pets={1} -> expected total={2}")
    @CsvSource({
            "100000, 1, 100000",
            "100000, 2, 180000",
            "100000, 4, 360000",
            "100000, 5, 425000",
            "100000, 20, 1700000"
    })
    void shouldApplyGroupDiscountTiersAccurately(double basePrice, int petsCount, double expectedTotal) {
        // Act: calculate bill without member code to verify group tiers (0%, 10%, 15%)
        double total = spaBillService.calculateBill(basePrice, petsCount, null);

        // Assert: matches BR-SPA-02 tier rules
        assertEquals(expectedTotal, total);
    }

    @Test
    @DisplayName("TC_JU_14: Invalid basePrice, petsCount, or memberCode should throw IllegalArgumentException")
    void shouldThrowForInvalidBillInputs() {
        // Assert BR-SPA-01 and BR-SPA-03 validation errors
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> spaBillService.calculateBill(0, 1, null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> spaBillService.calculateBill(100_000, 0, null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> spaBillService.calculateBill(100_000, 21, null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> spaBillService.calculateBill(100_000, 1, "INVALID_CODE"))
        );
    }

    @Test
    @DisplayName("TC_JU_15: PAW15 must check threshold on afterGroup (< 600k means no extra discount) [Exposes Seeded Bug #1]")
    void shouldNotApplyPaw15WhenAfterGroupIsBelowThreshold() {
        // Arrange: subtotal = 210,000 * 3 = 630,000 (>= 600k), but afterGroup = 567,000 (< 600k)
        double basePrice = 210_000;
        int petsCount = 3;

        // Act
        double actualTotal = spaBillService.calculateBill(basePrice, petsCount, "PAW15");

        // Assert: BR-SPA-03 requires afterGroup >= 600,000, so PAW15 must NOT apply (expected 567,000)
        assertEquals(567_000, actualTotal,
                "BR-SPA-03: PAW15 eligibility must be evaluated on afterGroup (567,000 < 600,000)");
    }

    @Test
    @DisplayName("TC_JU_16: PAW15 and VIPPET25 should apply percentage and enforce maximum discount caps")
    void shouldApplyMemberDiscountsWithMaxCaps() {
        // PAW15 eligible: afterGroup = 500,000 * 5 * 0.85 = 2,125,000; 15% = 318,750 -> capped at 300,000
        double paw15Capped = spaBillService.calculateBill(500_000, 5, " paw15 ");
        assertEquals(1_825_000, paw15Capped);

        // VIPPET25 uncapped: afterGroup = 100,000; 25% = 25,000 -> total 75,000
        double vipUncapped = spaBillService.calculateBill(100_000, 1, "VIPPET25");
        assertEquals(75_000, vipUncapped);

        // VIPPET25 capped: afterGroup = 600,000 * 5 * 0.85 = 2,550,000; 25% = 637,500 -> capped at 600,000
        double vipCapped = spaBillService.calculateBill(600_000, 5, "VIPPET25");
        assertEquals(1_950_000, vipCapped);
    }
}
