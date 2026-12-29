package com.phuclong.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class IceLevelConverter implements AttributeConverter<Integer, String> {
    @Override
    public String convertToDatabaseColumn(Integer level) {
        if (level == null) return null;
        return switch (level) {
            case 0 -> "NONE";
            case 30 -> "LESS";
            case 50 -> "NORMAL";
            case 100 -> "MORE";
            default -> throw new IllegalArgumentException("Mức đá phải là 0, 30, 50 hoặc 100");
        };
    }

    @Override
    public Integer convertToEntityAttribute(String level) {
        if (level == null) return null;
        return switch (level) {
            case "NONE" -> 0;
            case "LESS" -> 30;
            case "NORMAL" -> 50;
            case "MORE" -> 100;
            default -> throw new IllegalArgumentException("Mức đá không hợp lệ: " + level);
        };
    }
}
