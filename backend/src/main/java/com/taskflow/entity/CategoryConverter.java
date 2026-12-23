package com.taskflow.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class CategoryConverter implements AttributeConverter<Category, String> {
    @Override
    public String convertToDatabaseColumn(Category attribute) {
        return attribute == null ? Category.GENERAL.getLabel() : attribute.getLabel();
    }

    @Override
    public Category convertToEntityAttribute(String dbData) {
        return dbData == null ? Category.GENERAL : Category.fromValue(dbData);
    }
}
