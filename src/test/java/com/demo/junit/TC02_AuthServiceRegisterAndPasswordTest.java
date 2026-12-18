package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for AuthService.isValidPassword and AuthService.register (BR-AUTH-02, BR-AUTH-03).
 */
class TC02_AuthServiceRegisterAndPasswordTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        // Reset in-memory DataStore so registration tests start with clean seed data
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @ParameterizedTest(name = "TC_JU_05a: Valid password boundary [{0}]")
    @ValueSource(strings = {
            "Abc123",
            "a1bbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
    })
    void shouldAcceptValidPasswordBoundaries(String password) {
        // Assert: 6-char and 32-char alphanumeric passwords without spaces are valid (BR-AUTH-02)
        assertTrue(authService.isValidPassword(password));
    }

    @ParameterizedTest(name = "TC_JU_05b: Invalid password [{0}]")
    @NullAndEmptySource
    @ValueSource(strings = {
            "Abc12",
            "a1bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",
            "Abc 123",
            "Abcdef",
            "123456"
    })
    void shouldRejectInvalidPasswords(String password) {
        // Assert: null, <6 chars, >32 chars, whitespace, or missing letter/digit must fail
        assertFalse(authService.isValidPassword(password));
    }

    @Test
    @DisplayName("TC_JU_06: Valid registration should assign USER role and persist user")
    void shouldRegisterNewUserSuccessfully() {
        // Act: register a new user with valid trimmed fields
        User created = authService.register(" new_user01 ", " new01@petspa.vn ", "Pass1234", "Pass1234");

        // Assert: BR-AUTH-03 assigns role=USER, active=true, and saves in DataStore
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("new_user01", created.getUsername());
        assertEquals("new01@petspa.vn", created.getEmail());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());
        assertNotNull(DataStore.getInstance().findUserByUsername("new_user01"));
    }

    @Test
    @DisplayName("TC_JU_07: Invalid or duplicate registration fields should throw IllegalArgumentException")
    void shouldRejectInvalidOrDuplicateRegistrationInputs() {
        // Assert each BR-AUTH-03 validation rule rejects bad inputs with IllegalArgumentException
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> authService.register("ab", "u1@petspa.vn", "Pass1234", "Pass1234")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> authService.register("user@bad", "u2@petspa.vn", "Pass1234", "Pass1234")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> authService.register("admin", "u3@petspa.vn", "Pass1234", "Pass1234")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> authService.register("valid_u4", "invalid-email", "Pass1234", "Pass1234")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> authService.register("valid_u5", "admin@petspa.vn", "Pass1234", "Pass1234")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> authService.register("valid_u6", "u6@petspa.vn", "Pass1234", "Mismatch1"))
        );
    }
}
