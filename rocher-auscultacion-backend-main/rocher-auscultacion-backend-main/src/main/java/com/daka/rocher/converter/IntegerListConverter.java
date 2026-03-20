package com.daka.rocher.converter;

import jakarta.persistence.AttributeConverter;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class IntegerListConverter implements AttributeConverter<List<Integer>, String> {
    private static final String SPLIT_CHAR = ",";
    
    @Override
    public String convertToDatabaseColumn(List<Integer> attribute) {
        return attribute == null ? null : 
            attribute.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(SPLIT_CHAR));
    }

    @Override
    public List<Integer> convertToEntityAttribute(String dbData) {
        return dbData == null ? Collections.emptyList() :
            Arrays.stream(dbData.split(SPLIT_CHAR))
                  .map(Integer::valueOf)
                  .collect(Collectors.toList());
    }
}