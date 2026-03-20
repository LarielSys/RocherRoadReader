ALTER TABLE
    rocher.proyectos
ADD
    ia_analisis_completado TINYINT DEFAULT 0 NULL;

ALTER TABLE
    rocher.bitacora_carga
ADD
    isDownloaded TINYINT DEFAULT 0 NULL;

ALTER TABLE
    rocher.bitacora_carga
ADD
    ia_poligon TEXT NULL;

ALTER TABLE
    rocher.bitacora_carga
ADD
    ancho_carril varchar(5) NULL;