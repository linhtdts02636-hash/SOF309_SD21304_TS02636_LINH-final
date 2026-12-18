package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for AuthService.login covering BR-AUTH-01.
 */
class TC01_AuthServiceLoginTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        // Reset in-memory DataStore before each test to ensure isolation
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @ParameterizedTest(name = "TC_JU_01: Valid login for {0} should return role {2}")
    @CsvSource({
            "admin, Admin123, ADMIN",
            "staff, Staff123, USER",
            "' admin ', Admin123, ADMIN"
    })
    void shouldLoginSuccessfullyWithValidCredentials(String username, String password, String expectedRole) {
        // Act: authenticate with seeded active credentials
        User user = authService.login(username, password);

        // Assert: returned user matches expected identity and role (BR-AUTH-01)
        assertNotNull(user, "Valid credentials should return a User object");
        assertEquals(username.trim(), user.getUsername());
        assertEquals(expectedRole, user.getRole());
        assertTrue(user.isActive());
    }

    @ParameterizedTest(name = "TC_JU_02: Invalid credentials ({0}) should return null")
    @CsvSource({
            "admin, Wrong123",
            "unknownUser, Admin123",
            "staff, staff123"
    })
    void shouldReturnNullForWrongPasswordOrUnknownUser(String username, String password) {
        // Act: attempt login with incorrect password or nonexistent user
        User user = authService.login(username, password);

        // Assert: BR-AUTH-01 requires null when user is missing or password mismatches
        assertNull(user);
    }

    @Test
    @DisplayName("TC_JU_03: Null or blank username/password should return null")
    void shouldReturnNullWhenUsernameOrPasswordIsNullOrEmpty() {
        // Assert all null/blank input combinations return null without throwing
        assertAll(
                () -> assertNull(authService.login(null, "Admin123")),
                () -> assertNull(authService.login("", "Admin123")),
                () -> assertNull(authService.login("   ", "Admin123")),
                () -> assertNull(authService.login("admin", null)),
                () -> assertNull(authService.login("admin", ""))
        );
    }

    @Test
    @DisplayName("TC_JU_04: Locked account should throw IllegalStateException")
    void shouldThrowIllegalStateExceptionWhenAccountIsLocked() {
        // Act & Assert: locked account must throw IllegalStateException per BR-AUTH-01
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login("locked", "Locked123")
        );
        assertTrue(ex.getMessage().contains("khóa"), "Exception message should indicate locked status");
    }
}
