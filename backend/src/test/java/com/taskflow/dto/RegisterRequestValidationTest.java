package com.taskflow.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegisterRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsOptionalAccountTypeWithinColumnLimit() {
        RegisterRequest request = new RegisterRequest(
                "Jane Doe",
                "jane@example.com",
                "password123",
                "a".repeat(60)
        );

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void rejectsAccountTypeLongerThanColumnLimit() {
        RegisterRequest request = new RegisterRequest(
                "Jane Doe",
                "jane@example.com",
                "password123",
                "a".repeat(61)
        );

        assertFalse(validator.validate(request).isEmpty());
    }
}
