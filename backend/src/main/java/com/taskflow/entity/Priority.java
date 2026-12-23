package com.taskflow.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Priority {
    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3);

    private final String label;
    private final int rank;

    Priority(String label, int rank) {
        this.label = label;
        this.rank = rank;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    public int getRank() {
        return rank;
    }

    @JsonCreator
    public static Priority fromValue(String value) {
        if (value == null) return MEDIUM;
        for (Priority priority : values()) {
            if (priority.label.equalsIgnoreCase(value.trim()) || priority.name().equalsIgnoreCase(value.trim())) {
                return priority;
            }
        }
        throw new IllegalArgumentException("Invalid priority: " + value + ". Allowed values: Low, Medium, High");
    }
}
