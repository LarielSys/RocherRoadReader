-- 1. Tabla roles
CREATE TABLE roles (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(50) NOT NULL UNIQUE,
    descripcion    VARCHAR(255),
    estado         TINYINT NOT NULL DEFAULT 1,   -- 1 = activo, 0 = inactivo
    created_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 2. Tabla modulos
CREATE TABLE modulos (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(50) NOT NULL UNIQUE,
    descripcion    VARCHAR(255),
    ruta           URL(100),                  -- opcional: endpoint o URL
    estado         TINYINT NOT NULL DEFAULT 1,
    created_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 3. Tabla usuarios
CREATE TABLE usuarios (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(100) NOT NULL,
    email          VARCHAR(100) NOT NULL UNIQUE,
    password_hash  VARCHAR(255) NOT NULL,
    id_rol         INT NOT NULL,
    estado         TINYINT NOT NULL DEFAULT 1,
    created_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (id_rol) REFERENCES roles(id)
);

-- 4. Tabla privilegios
CREATE TABLE privilegios (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    id_rol                  INT NOT NULL,
    id_modulo               INT NOT NULL,
    is_read              TINYINT NOT NULL DEFAULT 0,
    is_create             TINYINT NOT NULL DEFAULT 0,
    is_update        TINYINT NOT NULL DEFAULT 0,
    is_delete          TINYINT NOT NULL DEFAULT 0,
    created_at              DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at              DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_priv_rol FOREIGN KEY (id_rol)    REFERENCES roles(id),
    CONSTRAINT fk_priv_mod FOREIGN KEY (id_modulo) REFERENCES modulos(id),
    UNIQUE (id_rol, id_modulo)
);
