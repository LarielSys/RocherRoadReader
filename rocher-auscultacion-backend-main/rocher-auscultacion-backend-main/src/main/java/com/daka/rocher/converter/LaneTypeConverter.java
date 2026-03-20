package com.daka.rocher.converter;

import com.daka.rocher.enums.LaneType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class LaneTypeConverter implements AttributeConverter<LaneType, String> {
    @Override
    public String convertToDatabaseColumn(LaneType attribute) {
        return attribute != null ? attribute.getDbValue() : null;
    }

    @Override
    public LaneType convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;

        for (LaneType type : LaneType.values()) {
            if (type.getDbValue().equals(dbData)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown database value: " + dbData);
    }
}