package com.taskflow.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthRequestValidationTest {

    @Test
    void validatesEmailAfterTrimmingSurroundingWhitespace() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();
            AuthRequest request = new AuthRequest("  user@example.com  ", "password");

            assertTrue(validator.validate(request).isEmpty());
            assertEquals("user@example.com", request.email());
        }
    }
}
