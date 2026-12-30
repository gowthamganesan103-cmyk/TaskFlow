package com.taskflow.dto;

import com.taskflow.entity.Category;
import com.taskflow.entity.Priority;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskRequestValidationTest {

    @Test
    void validatesTaskNameLengthAfterTrimmingWhitespace() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();
            TaskRequest request = new TaskRequest(
                    "  A  ",
                    "  Subject  ",
                    LocalDate.now(),
                    Priority.MEDIUM,
                    Category.STUDY,
                    null
            );

            var violations = validator.validate(request);

            assertTrue(violations.stream()
                    .anyMatch(violation -> violation.getPropertyPath().toString().equals("title")));
            assertEquals("A", request.title());
            assertEquals("Subject", request.subject());
        }
    }

    @Test
    void acceptsTaskNameWhenTrimmedLengthMeetsMinimum() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();
            TaskRequest request = new TaskRequest(
                    "  Task  ",
                    "  Subject  ",
                    LocalDate.now(),
                    Priority.MEDIUM,
                    Category.STUDY,
                    null
            );

            assertFalse(validator.validate(request).stream()
                    .anyMatch(violation -> violation.getPropertyPath().toString().equals("title")));
            assertEquals("Task", request.title());
        }
    }

    @Test
    void appliesSubjectMaximumLengthAfterTrimmingWhitespace() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();
            TaskRequest request = new TaskRequest(
                    "Task",
                    " " + "S".repeat(150) + " ",
                    LocalDate.now(),
                    Priority.MEDIUM,
                    Category.STUDY,
                    null
            );

            assertFalse(validator.validate(request).stream()
                    .anyMatch(violation -> violation.getPropertyPath().toString().equals("subject")));
            assertEquals(150, request.subject().length());
        }
    }
}
