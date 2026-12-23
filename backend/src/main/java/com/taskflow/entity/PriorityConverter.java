package com.taskflow.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class PriorityConverter implements AttributeConverter<Priority, String> {
    @Override
    public String convertToDatabaseColumn(Priority attribute) {
        return attribute == null ? Priority.MEDIUM.getLabel() : attribute.getLabel();
    }

    @Override
    public Priority convertToEntityAttribute(String dbData) {
        return dbData == null ? Priority.MEDIUM : Priority.fromValue(dbData);
    }
}
