package com.taskflow.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Category {
    GENERAL("General"),
    STUDY("Study"),
    WORK("Work"),
    PERSONAL("Personal");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static Category fromValue(String value) {
        if (value == null || value.isBlank()) return GENERAL;
        for (Category category : values()) {
            if (category.label.equalsIgnoreCase(value.trim()) || category.name().equalsIgnoreCase(value.trim())) {
                return category;
            }
        }
        throw new IllegalArgumentException("Invalid category: " + value + ". Allowed values: General, Study, Work, Personal");
    }
}
