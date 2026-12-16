CREATE TABLE IF NOT EXISTS tipo_zapatilla (
    id_tipo INTEGER PRIMARY KEY,
    nombre  TEXT    NOT NULL UNIQUE
);

INSERT OR IGNORE INTO tipo_zapatilla (id_tipo, nombre) VALUES (1, 'Normal'), (2, 'Deportiva');

CREATE TABLE IF NOT EXISTS estado_pedido (
    id_estado INTEGER PRIMARY KEY,
    nombre    TEXT    NOT NULL UNIQUE
);

INSERT OR IGNORE INTO estado_pedido (id_estado, nombre) VALUES (1, 'Reservada'), (2, 'Pagada'), (3, 'Entregada');

CREATE TABLE IF NOT EXISTS cliente (
    id_cliente INTEGER PRIMARY KEY AUTOINCREMENT,
    rut        TEXT    NOT NULL UNIQUE,
    nombre     TEXT    NOT NULL CHECK (length(trim(nombre)) >= 3),
    telefono   TEXT    NOT NULL CHECK (length(telefono) = 9)
);

CREATE TABLE IF NOT EXISTS zapatilla (
    codigo      TEXT    PRIMARY KEY CHECK (codigo GLOB 'Z[ND]-[0-9][0-9][0-9][0-9]'),
    id_tipo     INTEGER NOT NULL REFERENCES tipo_zapatilla (id_tipo),
    id_estado   INTEGER NOT NULL DEFAULT 1 REFERENCES estado_pedido (id_estado),
    id_cliente  INTEGER NOT NULL REFERENCES cliente (id_cliente),
    marca       TEXT    NOT NULL CHECK (length(trim(marca)) > 0),
    modelo      TEXT    NOT NULL CHECK (length(trim(modelo)) > 0),
    talla       INTEGER NOT NULL CHECK (talla BETWEEN 34 AND 46),
    precio_base INTEGER NOT NULL CHECK (precio_base BETWEEN 15000 AND 250000),
    imagen      BLOB    NOT NULL
);
