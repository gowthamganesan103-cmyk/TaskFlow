package com.taskflow.dto;

import com.taskflow.entity.Category;
import com.taskflow.entity.Priority;
import com.taskflow.entity.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskRequest(
        @NotBlank(message = "Task name is required.")
        @Size(min = 3, max = 200, message = "Task name must be between 3 and 200 characters.")
        String title,

        @NotBlank(message = "Subject is required.")
        @Size(max = 150, message = "Subject must not exceed 150 characters.")
        String subject,

        @NotNull(message = "Due date is required.")
        LocalDate dueDate,

        @NotNull(message = "Priority is required.")
        Priority priority,

        @NotNull(message = "Category is required.")
        Category category,

        TaskStatus status
) {
    public TaskRequest {
        if (title != null) {
            title = title.trim();
        }
        if (subject != null) {
            subject = subject.trim();
        }
    }
}
