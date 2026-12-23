package com.taskflow.dto;

import com.taskflow.entity.Category;
import com.taskflow.entity.Priority;
import com.taskflow.entity.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse(
        Long id,
        String title,
        String subject,
        LocalDate dueDate,
        Priority priority,
        Category category,
        TaskStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long userId
) {}
