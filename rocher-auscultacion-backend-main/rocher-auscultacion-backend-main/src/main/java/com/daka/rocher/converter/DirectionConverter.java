package com.daka.rocher.converter;

import com.daka.rocher.enums.Direction;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

// Converter for Direction
@Converter(autoApply = true)
public class DirectionConverter implements AttributeConverter<Direction, String> {
    @Override
    public String convertToDatabaseColumn(Direction attribute) {
        return attribute != null ? attribute.getDbValue() : null;
    }

    @Override
    public Direction convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        
        for (Direction direction : Direction.values()) {
            if (direction.getDbValue().equals(dbData)) {
                return direction;
            }
        }
        throw new IllegalArgumentException("Unknown database value: " + dbData);
    }
}