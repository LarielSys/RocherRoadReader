package com.daka.rocher.utils;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@Builder
@ToString
public class PhotoReport {
    Long number;
    ExcelCell ubicacion;
    ExcelCell descripcion;
    ExcelCell latitud;
    ExcelCell longitud;
    ExcelCell fotografia;
}
