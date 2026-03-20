package com.daka.rocher.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
public abstract class BaseDTO {
    private Long id;
    private Long createdAt;
    private Long updatedAt;
}