package com.daka.rocher.mappers;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Component
public class DateMapper {
    public Long asLong(LocalDateTime date) {
        return date == null ? null : date.atZone(ZoneId.systemDefault()).toEpochSecond();
    }

    public LocalDateTime asDate(Long timestamp) {
        return timestamp == null ? null : LocalDateTime.ofInstant(Instant.ofEpochSecond(timestamp), ZoneId.systemDefault());
    }
}

