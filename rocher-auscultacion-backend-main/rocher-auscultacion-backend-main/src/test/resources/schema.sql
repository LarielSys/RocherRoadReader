CREATE TABLE BITACORA_AUDITORIA (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    accion VARCHAR(255),
    usuario_id_afectado BIGINT,
    creado TIMESTAMP,
    descripcion VARCHAR(255),
    timestamp TIMESTAMP,
    actualizado TIMESTAMP,
    usuario VARCHAR(255)
);