DROP DATABASE IF EXISTS rutalimpia;
CREATE DATABASE rutalimpia
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE rutalimpia;

CREATE TABLE contratante (
                             id INT AUTO_INCREMENT PRIMARY KEY,
                             codigo VARCHAR(8) NOT NULL UNIQUE,
                             nombre VARCHAR(120) NOT NULL,
                             correo VARCHAR(120) NOT NULL,
                             CONSTRAINT ck_contratante_codigo CHECK (codigo REGEXP '^ENT-[0-9]{4}$'),
    CONSTRAINT ck_contratante_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
    CONSTRAINT ck_contratante_correo CHECK (correo REGEXP '^[A-Za-z0-9._+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$')
);

CREATE TABLE tipo_orden (
                            id INT AUTO_INCREMENT PRIMARY KEY,
                            nombre VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE orden_limpieza (
                                id INT AUTO_INCREMENT PRIMARY KEY,
                                tipo_id INT NOT NULL,
                                codigo VARCHAR(8) NOT NULL UNIQUE,
                                descripcion VARCHAR(255) NOT NULL,
                                cantidad_visitas INT NOT NULL,
                                estado VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
                                contratante_id INT NOT NULL,
                                metros_cuadrados INT NULL,
                                acceso VARCHAR(20) NULL,
                                material VARCHAR(20) NULL,
                                tratamiento VARCHAR(20) NULL,

                                CONSTRAINT fk_orden_tipo FOREIGN KEY (tipo_id) REFERENCES tipo_orden(id),
                                CONSTRAINT fk_orden_contratante FOREIGN KEY (contratante_id) REFERENCES contratante(id),
                                CONSTRAINT ck_orden_codigo CHECK (codigo REGEXP '^LIM-[0-9]{4}$'),
    CONSTRAINT ck_orden_descripcion CHECK (CHAR_LENGTH(TRIM(descripcion)) > 0),
    CONSTRAINT ck_orden_visitas CHECK (cantidad_visitas BETWEEN 1 AND 100),
    CONSTRAINT ck_orden_estado CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada')),
    CONSTRAINT ck_orden_metros CHECK (metros_cuadrados IS NULL OR (metros_cuadrados BETWEEN 1 AND 500)),
    CONSTRAINT ck_orden_acceso CHECK (acceso IS NULL OR acceso IN ('Normal', 'Especial')),
    CONSTRAINT ck_orden_material CHECK (material IS NULL OR material IN ('Tela', 'Cuero')),
    CONSTRAINT ck_orden_tratamiento CHECK (tratamiento IS NULL OR tratamiento IN ('Normal', 'Profundo')),
    CONSTRAINT ck_orden_subtipo CHECK (
        (tipo_id = 1 AND metros_cuadrados IS NOT NULL AND acceso IS NOT NULL
            AND material IS NULL AND tratamiento IS NULL)
        OR
        (tipo_id = 2 AND material IS NOT NULL AND tratamiento IS NOT NULL
            AND metros_cuadrados IS NULL AND acceso IS NULL)
    )
);

INSERT INTO tipo_orden (id, nombre) VALUES
                                        (1, 'LimpiezaVidrios'),
                                        (2, 'LimpiezaTapices');

INSERT INTO contratante (codigo, nombre, correo) VALUES
                                                     ('ENT-0001', 'Edificio Mirador del Parque', 'administracion@miradorparque.cl'),
                                                     ('ENT-0002', 'Hotel Costa Pacífico', 'operaciones@costapacifico.cl'),
                                                     ('ENT-0003', 'Clínica Dental San Martín', 'contacto@clinicasanmartin.cl');

INSERT INTO orden_limpieza (
    tipo_id, codigo, descripcion, cantidad_visitas, estado, contratante_id,
    metros_cuadrados, acceso, material, tratamiento
) VALUES
      (1, 'LIM-0001', 'Limpieza fachada vidriada acceso principal', 2, 'Pendiente', 1, 10, 'Especial', NULL, NULL),
      (2, 'LIM-0002', 'Limpieza sillones ejecutivos sala de espera', 3, 'En proceso', 2, NULL, NULL, 'Cuero', 'Profundo'),
      (1, 'LIM-0003', 'Ventanales interiores segundo piso', 1, 'Finalizada', 1, 25, 'Normal', NULL, NULL),
      (2, 'LIM-0004', 'Butacas auditorio y alfombra recepción', 2, 'Pendiente', 3, NULL, NULL, 'Tela', 'Normal');