-- ============================================================
-- DonaTrack · Script DDL y Carga de Datos de Prueba (MySQL / JPA)
-- Estandarizado 100% en minúsculas y snake_case
-- ============================================================

CREATE DATABASE IF NOT EXISTS donatrack DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE donatrack;

SET FOREIGN_KEY_CHECKS = 0;

-- 1. DROP CLEAN DE TABLAS DEL DOMINIO
DROP TABLE IF EXISTS estado_entrega_fotos;
DROP TABLE IF EXISTS estado_entrega_donacion_segmentada;
DROP TABLE IF EXISTS estado_donacion_segmentada;
DROP TABLE IF EXISTS donacion_segmentada_item_donacion;
DROP TABLE IF EXISTS item_donacion;
DROP TABLE IF EXISTS donacion_segmentada;
DROP TABLE IF EXISTS donacion;
DROP TABLE IF EXISTS estado_necesidad;
DROP TABLE IF EXISTS necesidad;
DROP TABLE IF EXISTS estado_solicitud;
DROP TABLE IF EXISTS solicitud;
DROP TABLE IF EXISTS representante;
DROP TABLE IF EXISTS contacto;
DROP TABLE IF EXISTS entidad_beneficiaria;
DROP TABLE IF EXISTS donante;
DROP TABLE IF EXISTS bien;
DROP TABLE IF EXISTS subcategoria;
DROP TABLE IF EXISTS categoria;

-- 2. CREACIÓN DE TABLAS (DDL COMPLETO EN SNAKE_CASE)

CREATE TABLE categoria (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           nombre VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE subcategoria (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              nombre VARCHAR(255) NOT NULL,
                              categoria_id BIGINT NOT NULL,
                              unidad VARCHAR(50),
                              CONSTRAINT fk_subcategoria_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE bien (
                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                      subcategoria_id BIGINT NOT NULL,
                      descripcion VARCHAR(255) NOT NULL,
                      tipo_bien VARCHAR(50) NOT NULL,
                      CONSTRAINT fk_bien_subcategoria FOREIGN KEY (subcategoria_id) REFERENCES subcategoria (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE donante (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                         nombre_o_razon_social VARCHAR(255),
                         documento_o_cuil BIGINT,
                         tipo_donante VARCHAR(50),
                         fecha_registro DATE,
                         fecha_nacimiento DATE,
                         genero CHAR(1),
                         direccion VARCHAR(255),
                         tipo_juridico VARCHAR(50),
                         rubro VARCHAR(255),
                         INDEX idx_donante_documento (documento_o_cuil),
                         FULLTEXT INDEX idx_donante_nombre (nombre_o_razon_social)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE entidad_beneficiaria (
                                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                      razon_social VARCHAR(255),
                                      direccion VARCHAR(255),
                                      telefono VARCHAR(50),
                                      latitud DOUBLE,
                                      longitud DOUBLE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE contacto (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          contacto VARCHAR(255),
                          tipo_contacto_enum VARCHAR(50),
                          preferido BOOLEAN DEFAULT FALSE,
                          donante_id BIGINT,
                          representante_id BIGINT,
                          CONSTRAINT fk_contacto_donante FOREIGN KEY (donante_id) REFERENCES donante (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE representante (
                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                               nombre VARCHAR(255),
                               donante_id BIGINT,
                               entidad_beneficiaria_id BIGINT,
                               CONSTRAINT fk_representante_donante FOREIGN KEY (donante_id) REFERENCES donante (id),
                               CONSTRAINT fk_representante_entidad FOREIGN KEY (entidad_beneficiaria_id) REFERENCES entidad_beneficiaria (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE donacion (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          donante_id BIGINT NOT NULL,
                          fecha_registro DATE,
                          descripcion VARCHAR(255),
                          CONSTRAINT fk_donacion_donante FOREIGN KEY (donante_id) REFERENCES donante (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE item_donacion (
                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                               bien_id BIGINT NOT NULL,
                               cantidad DOUBLE,
                               usado BOOLEAN DEFAULT FALSE,
                               fecha_vencimiento DATE,
                               path_foto VARCHAR(500),
                               donacion_id BIGINT,
                               CONSTRAINT fk_itemdonacion_bien FOREIGN KEY (bien_id) REFERENCES bien (id),
                               CONSTRAINT fk_itemdonacion_donacion FOREIGN KEY (donacion_id) REFERENCES donacion (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE donacion_segmentada (
                                     id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     donacion_id BIGINT,
                                     subcategoria_id BIGINT,
                                     donante_id BIGINT,
                                     estado_actual VARCHAR(50),
                                     unidad VARCHAR(50),
                                     cantidad DOUBLE,
                                     peso DOUBLE,
                                     alto_m DOUBLE,
                                     ancho_m DOUBLE,
                                     profundidad_m DOUBLE,
                                     fecha_registro DATE,
                                     CONSTRAINT fk_donacionsegmentada_donacion FOREIGN KEY (donacion_id) REFERENCES donacion (id),
                                     CONSTRAINT fk_donacionsegmentada_subcategoria FOREIGN KEY (subcategoria_id) REFERENCES subcategoria (id),
                                     CONSTRAINT fk_donacionsegmentada_donante FOREIGN KEY (donante_id) REFERENCES donante (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE donacion_segmentada_item_donacion (
                                                   donacion_segmentada_id BIGINT NOT NULL,
                                                   item_donacion_id BIGINT NOT NULL,
                                                   PRIMARY KEY (donacion_segmentada_id, item_donacion_id),
                                                   CONSTRAINT fk_dsid_donacionsegmentada FOREIGN KEY (donacion_segmentada_id) REFERENCES donacion_segmentada (id),
                                                   CONSTRAINT fk_dsid_itemdonacion FOREIGN KEY (item_donacion_id) REFERENCES item_donacion (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE estado_donacion_segmentada (
                                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                            estado VARCHAR(50),
                                            timestamp DATETIME,
                                            descripcion VARCHAR(255),
                                            donacion_segmentada_id BIGINT,
                                            CONSTRAINT fk_estadods_donacionsegmentada FOREIGN KEY (donacion_segmentada_id) REFERENCES donacion_segmentada (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE estado_entrega_donacion_segmentada (
                                                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                                    id_camion BIGINT,
                                                    estado VARCHAR(50),
                                                    descripcion VARCHAR(255),
                                                    persona_que_recibio VARCHAR(255),
                                                    timestamp DATETIME,
                                                    donacion_segmentada_id BIGINT,
                                                    CONSTRAINT fk_estadoentrega_donacionsegmentada FOREIGN KEY (donacion_segmentada_id) REFERENCES donacion_segmentada (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE estado_entrega_fotos (
                                      estado_entrega_id BIGINT NOT NULL,
                                      foto_url VARCHAR(500),
                                      CONSTRAINT fk_estadoentrega_fotos FOREIGN KEY (estado_entrega_id) REFERENCES estado_entrega_donacion_segmentada (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE solicitud (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           fecha_registro DATE,
                           entidad_beneficiaria_id BIGINT,
                           tipo_solicitud VARCHAR(50),
                           tipo_estado_solicitud VARCHAR(50),
                           tipo_plazo_solicitud VARCHAR(50),
                           CONSTRAINT fk_solicitud_entidad FOREIGN KEY (entidad_beneficiaria_id) REFERENCES entidad_beneficiaria (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE estado_solicitud (
                                  id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                  timestamp DATETIME,
                                  tipo_estado_solicitud VARCHAR(50),
                                  descripcion VARCHAR(255),
                                  solicitud_id BIGINT,
                                  CONSTRAINT fk_estadosolicitud_solicitud FOREIGN KEY (solicitud_id) REFERENCES solicitud (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE necesidad (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           descripcion VARCHAR(255),
                           cantidad DOUBLE,
                           unidad VARCHAR(50),
                           tipo_estado_necesidad VARCHAR(50),
                           estado_actual VARCHAR(50),
                           cantidad_cubierta DOUBLE DEFAULT 0,
                           fecha_inicio_periodo DATE,
                           fecha_registro DATE,
                           subcategoria_id BIGINT,
                           solicitud_id BIGINT,
                           CONSTRAINT fk_necesidad_subcategoria FOREIGN KEY (subcategoria_id) REFERENCES subcategoria (id),
                           CONSTRAINT fk_necesidad_solicitud FOREIGN KEY (solicitud_id) REFERENCES solicitud (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE estado_necesidad (
                                  id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                  timestamp DATETIME,
                                  tipo_estado_necesidad VARCHAR(50),
                                  descripcion VARCHAR(255),
                                  necesidad_id BIGINT,
                                  CONSTRAINT fk_estonecesidad_necesidad FOREIGN KEY (necesidad_id) REFERENCES necesidad (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- 3. INSERCIÓN DE DATOS INICIALES

INSERT INTO categoria (id, nombre) VALUES
                                       (1, 'Alimentos no perecederos'),
                                       (2, 'Ropa y Calzado'),
                                       (3, 'Mobiliario y Equipamiento'),
                                       (4, 'Insumos Médicos y Sanitarios'),
                                       (5, 'Artículos de Higiene');

INSERT INTO subcategoria (id, nombre, categoria_id, unidad) VALUES
                                                                (1, 'Fideos y Pastas Secas', 1, 'UNIDADES'),
                                                                (2, 'Camperas de Abrigo', 2, 'UNIDADES'),
                                                                (3, 'Sillas y Mesas Escolares', 3, 'UNIDADES'),
                                                                (4, 'Botiquines de Primeros Auxilios', 4, 'UNIDADES'),
                                                                (5, 'Kits de Higiene Personal', 5, 'UNIDADES');

INSERT INTO bien (id, subcategoria_id, descripcion, tipo_bien) VALUES
                                                                   (1, 1, 'Paquetes de fideos tallarines 500g', 'PERECEDERO'),
                                                                   (2, 2, 'Camperas talle M/L para adulto', 'ESTADO_USO'),
                                                                   (3, 3, 'Sillas reforzadas para aula', 'NORMAL'),
                                                                   (4, 4, 'Cajas de botiquines y gasas estériles', 'PERECEDERO'),
                                                                   (5, 5, 'Kits de higiene y cuidado personal', 'NORMAL');

INSERT INTO donante (id, nombre_o_razon_social, documento_o_cuil, tipo_donante, fecha_registro, fecha_nacimiento, genero, direccion, tipo_juridico, rubro) VALUES
                                                                                                                                                               (1, 'Molinos Río de la Plata S.A.', 30500123456, 'JURIDICO', CURDATE(), NULL, NULL, 'Av. Paseo Colón 746, CABA', 'EMPRESA', 'Alimenticio'),
                                                                                                                                                               (2, 'Textil San Martín SRL', 30708912345, 'JURIDICO', CURDATE(), NULL, NULL, 'San Martín 1420, CABA', 'EMPRESA', 'Textil'),
                                                                                                                                                               (3, 'Carlos Alberto Pérez', 20283456789, 'HUMANO', CURDATE(), '1982-05-14', 'M', 'Av. Rivadavia 4520, CABA', NULL, NULL),
                                                                                                                                                               (4, 'Farmacéutica Belgrano', 30651239874, 'JURIDICO', CURDATE(), NULL, NULL, 'Av. Cabildo 2230, CABA', 'EMPRESA', 'Salud'),
                                                                                                                                                               (5, 'María Laura Gómez', 27329876541, 'HUMANO', CURDATE(), '1990-11-23', 'F', 'Calle 12 N° 450, La Plata', NULL, NULL);

INSERT INTO entidad_beneficiaria (id, razon_social, direccion, telefono, latitud, longitud) VALUES
                                                                                                (1, 'Comedor Infantil Escobar Sonrisas', 'Calle Los Jazmines 340, Belén de Escobar', '011-4792-1234', -34.3480, -58.7910),
                                                                                                (2, 'Hogar de Niños San Martín', 'Av. San Martín 1820, San Martín', '011-4755-5678', -34.5789, -58.5320),
                                                                                                (3, 'Escuela Rural N°10 La Esperanza', 'Ruta 8 Km 65, Exaltación de la Cruz', '02323-491200', -34.3310, -59.0830),
                                                                                                (4, 'Centro Comunitario Esperanza Barrial', 'Av. Perón 3200, La Matanza', '011-4696-8800', -34.7210, -58.5620);

INSERT INTO donacion (id, donante_id, fecha_registro, descripcion) VALUES
                                                                       (1, 1, CURDATE(), 'Donación de alimentos para comedores comunitarios'),
                                                                       (2, 2, CURDATE(), 'Donación de ropa de abrigo para campaña de invierno'),
                                                                       (3, 3, CURDATE(), 'Donación de mobiliario para escuelas rurales'),
                                                                       (4, 4, CURDATE(), 'Donación de insumos médicos de primeros auxilios'),
                                                                       (5, 5, CURDATE(), 'Donación de artículos de higiene personal');

INSERT INTO item_donacion (id, bien_id, cantidad, usado, fecha_vencimiento, path_foto, donacion_id) VALUES
                                                                                                        (1, 1, 120.0, 0, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '/img/donaciones/fideos.jpg', 1),
                                                                                                        (2, 2, 80.0, 1, NULL, '/img/donaciones/camperas.jpg', 2),
                                                                                                        (3, 3, 45.0, 0, NULL, '/img/donaciones/sillas.jpg', 3),
                                                                                                        (4, 4, 30.0, 0, DATE_ADD(CURDATE(), INTERVAL 2 YEAR), '/img/donaciones/botiquines.jpg', 4),
                                                                                                        (5, 5, 25.0, 0, NULL, '/img/donaciones/higiene.jpg', 5);

INSERT INTO donacion_segmentada (id, donacion_id, subcategoria_id, donante_id, estado_actual, unidad, cantidad, peso, alto_m, ancho_m, profundidad_m, fecha_registro) VALUES
                                                                                                                                                                          (1, 1, 1, 1, 'ENTREGADA', 'UNIDADES', 120.0, 15.0, 0.5, 0.4, 0.3, CURDATE()),
                                                                                                                                                                          (2, 2, 2, 2, 'ENTREGADA', 'UNIDADES', 80.0, 25.0, 0.8, 0.6, 0.4, CURDATE()),
                                                                                                                                                                          (3, 3, 3, 3, 'ENTREGADA', 'UNIDADES', 45.0, 60.0, 1.2, 0.8, 0.6, CURDATE()),
                                                                                                                                                                          (4, 4, 4, 4, 'ENTREGADA', 'UNIDADES', 30.0, 10.0, 0.4, 0.3, 0.2, CURDATE()),
                                                                                                                                                                          (5, 5, 5, 5, 'ENTREGADA', 'UNIDADES', 25.0, 8.0, 0.3, 0.3, 0.2, CURDATE());

INSERT INTO donacion_segmentada_item_donacion (donacion_segmentada_id, item_donacion_id) VALUES
                                                                                             (1, 1),
                                                                                             (2, 2),
                                                                                             (3, 3),
                                                                                             (4, 4),
                                                                                             (5, 5);

INSERT INTO estado_donacion_segmentada (id, estado, timestamp, descripcion, donacion_segmentada_id) VALUES
                                                                                                        (1, 'ENTREGADA', NOW(), 'Donación entregada a la entidad beneficiaria', 1),
                                                                                                        (2, 'ENTREGADA', NOW(), 'Donación entregada a la entidad beneficiaria', 2),
                                                                                                        (3, 'ENTREGADA', NOW(), 'Donación entregada a la entidad beneficiaria', 3),
                                                                                                        (4, 'ENTREGADA', NOW(), 'Donación entregada a la entidad beneficiaria', 4),
                                                                                                        (5, 'ENTREGADA', NOW(), 'Donación entregada a la entidad beneficiaria', 5);

-- 11. Flujo 5: donaciones con la asignación realizada
INSERT INTO donacion (id, donante_id, fecha_registro, descripcion) VALUES
                                                                       (501, 1, CURDATE(), 'Fideos para el Comedor Infantil Escobar Sonrisas'),
                                                                       (502, 3, CURDATE(), 'Sillas para el Hogar de Niños San Martín'),
                                                                       (503, 5, CURDATE(), 'Kits de higiene para el Centro Comunitario Esperanza Barrial');

INSERT INTO item_donacion (id, bien_id, cantidad, usado, fecha_vencimiento, path_foto, donacion_id) VALUES
                                                                                                        (501, 1, 30.0, 0, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '/img/donaciones/fideos.jpg', 501),
                                                                                                        (502, 3, 4.0, 0, NULL, '/img/donaciones/sillas.jpg', 502),
                                                                                                        (503, 5, 10.0, 0, NULL, '/img/donaciones/higiene.jpg', 503);

INSERT INTO donacion_segmentada (id, donacion_id, subcategoria_id, donante_id, estado_actual, unidad, cantidad, peso, alto_m, ancho_m, profundidad_m, fecha_registro) VALUES
                                                                                                                                                                          (501, 501, 1, 1, 'ASIGNADA', 'UNIDADES', 30.0, 15.0, 0.5, 0.4, 0.3, CURDATE()),
                                                                                                                                                                          (502, 502, 3, 3, 'ASIGNADA', 'UNIDADES', 4.0, 25.0, 0.8, 0.6, 0.4, CURDATE()),
                                                                                                                                                                          (503, 503, 5, 5, 'ASIGNADA', 'UNIDADES', 10.0, 8.0, 0.3, 0.3, 0.2, CURDATE());

INSERT INTO donacion_segmentada_item_donacion (donacion_segmentada_id, item_donacion_id) VALUES
                                                                                             (501, 501),
                                                                                             (502, 502),
                                                                                             (503, 503);

INSERT INTO estado_donacion_segmentada (id, estado, timestamp, descripcion, donacion_segmentada_id) VALUES
                                                                                                        (501, 'EN_DEPOSITO', NOW() - INTERVAL 2 DAY, 'Donación recibida en el depósito', 501),
                                                                                                        (502, 'ASIGNADA', NOW() - INTERVAL 1 DAY, 'Asignada al Comedor Infantil Escobar Sonrisas', 501),
                                                                                                        (503, 'EN_DEPOSITO', NOW() - INTERVAL 2 DAY, 'Donación recibida en el depósito', 502),
                                                                                                        (504, 'ASIGNADA', NOW() - INTERVAL 1 DAY, 'Asignada al Hogar de Niños San Martín', 502),
                                                                                                        (505, 'EN_DEPOSITO', NOW() - INTERVAL 2 DAY, 'Donación recibida en el depósito', 503),
                                                                                                        (506, 'ASIGNADA', NOW() - INTERVAL 1 DAY, 'Asignada al Centro Comunitario Esperanza Barrial', 503);
-- Flujo 6/7: solicitud y necesidad de prueba, asignadas a la donación 501
INSERT INTO solicitud (id, fecha_registro, entidad_beneficiaria_id, tipo_solicitud, tipo_estado_solicitud, tipo_plazo_solicitud) VALUES
    (501, CURDATE(), 1, 'EXTRAORDINARIO', 'PENDIENTE', NULL);

INSERT INTO necesidad (id, descripcion, cantidad, unidad, estado_actual, cantidad_cubierta, fecha_registro, subcategoria_id, solicitud_id) VALUES
    (501, 'Fideos para el comedor', 30, 'UNIDADES', 'NO_CUBIERTA', 0, CURDATE(), 1, 501);

-- Flujo 7: necesidad recurrente semanal con el período ya vencido (se renueva sola en la próxima revisión del scheduler)
INSERT INTO solicitud (id, fecha_registro, entidad_beneficiaria_id, tipo_solicitud, tipo_estado_solicitud, tipo_plazo_solicitud) VALUES
    (502, CURDATE() - INTERVAL 10 DAY, 1, 'RECURRENTE', 'PENDIENTE', 'SEMANAL');

INSERT INTO necesidad (id, descripcion, cantidad, unidad, estado_actual, cantidad_cubierta, fecha_inicio_periodo, fecha_registro, subcategoria_id, solicitud_id) VALUES
    (502, 'Fideos secos semanales para el comedor', 100, 'UNIDADES', 'CUBIERTA', 100, CURDATE() - INTERVAL 10 DAY, CURDATE() - INTERVAL 10 DAY, 1, 502);

-- propuesta_asignacion no se recrea en cada arranque, por eso se borra antes de insertar
DELETE FROM propuesta_asignacion WHERE id = 501;
INSERT INTO propuesta_asignacion (id, donacion_segmentada_id, necesidad_id, score, nombre_algoritmo, coincide_con_todos, asignada, vigente, fecha_creacion) VALUES
    (501, 501, 501, 1.0, 'MATCHMAKING', 1, 1, 1, CURDATE());

-- Flujo 6: el camión ya salió con la donación 501 (la entrega queda EN_TRASLADO en logística)
UPDATE donacion_segmentada SET estado_actual = 'EN_CAMINO' WHERE id = 501;
INSERT INTO estado_donacion_segmentada (id, estado, timestamp, descripcion, donacion_segmentada_id) VALUES
    (507, 'EN_CAMINO', NOW(), 'El camión salió hacia la entidad beneficiaria', 501);

-- Flujo 7 (entrega parcial): 6 sillas usadas para una necesidad extraordinaria de 30 sillas
INSERT INTO donacion (id, donante_id, fecha_registro, descripcion) VALUES
    (504, 3, CURDATE(), '6 sillas usadas para el Comedor Infantil Escobar Sonrisas');

INSERT INTO item_donacion (id, bien_id, cantidad, usado, fecha_vencimiento, path_foto, donacion_id) VALUES
    (504, 3, 6.0, 1, NULL, '/img/donaciones/sillas.jpg', 504);

INSERT INTO donacion_segmentada (id, donacion_id, subcategoria_id, donante_id, estado_actual, unidad, cantidad, peso, alto_m, ancho_m, profundidad_m, fecha_registro) VALUES
    (504, 504, 3, 3, 'EN_CAMINO', 'UNIDADES', 6.0, 38.0, 0.8, 0.6, 0.4, CURDATE());

INSERT INTO donacion_segmentada_item_donacion (donacion_segmentada_id, item_donacion_id) VALUES
    (504, 504);

INSERT INTO estado_donacion_segmentada (id, estado, timestamp, descripcion, donacion_segmentada_id) VALUES
                                                                                                        (508, 'EN_DEPOSITO', NOW() - INTERVAL 2 DAY, 'Donación recibida en el depósito', 504),
                                                                                                        (509, 'ASIGNADA', NOW() - INTERVAL 1 DAY, 'Asignada al Comedor Infantil Escobar Sonrisas', 504),
                                                                                                        (510, 'EN_CAMINO', NOW(), 'El camión salió hacia la entidad beneficiaria', 504);

INSERT INTO solicitud (id, fecha_registro, entidad_beneficiaria_id, tipo_solicitud, tipo_estado_solicitud, tipo_plazo_solicitud) VALUES
    (503, CURDATE(), 1, 'EXTRAORDINARIO', 'PENDIENTE', NULL);

INSERT INTO necesidad (id, descripcion, cantidad, unidad, estado_actual, cantidad_cubierta, fecha_registro, subcategoria_id, solicitud_id) VALUES
    (503, 'Sillas para el comedor (inundación)', 30, 'UNIDADES', 'NO_CUBIERTA', 0, CURDATE(), 3, 503);

DELETE FROM propuesta_asignacion WHERE id = 502;
INSERT INTO propuesta_asignacion (id, donacion_segmentada_id, necesidad_id, score, nombre_algoritmo, coincide_con_todos, asignada, vigente, fecha_creacion) VALUES
    (502, 504, 503, 1.0, 'MATCHMAKING', 1, 1, 1, CURDATE());


-- 12. Datos de prueba para matchmaking: necesidades activas y donaciones en depósito
INSERT INTO solicitud (id, fecha_registro, entidad_beneficiaria_id, tipo_solicitud, tipo_estado_solicitud, tipo_plazo_solicitud) VALUES
                                                                         (601, CURDATE(), 1, 'EXTRAORDINARIO', 'PENDIENTE', 'SEMANAL'),
                                                                         (602, CURDATE(), 2, 'RECURRENTE', 'PENDIENTE', 'MENSUAL'),
                                                                         (603, CURDATE(), 3, 'EXTRAORDINARIO', 'PENDIENTE', 'SEMANAL'),
                                                                         (604, CURDATE(), 4, 'RECURRENTE', 'PENDIENTE', 'QUINCENAL');

INSERT INTO necesidad (id, descripcion, cantidad, cantidad_cubierta, unidad, estado_actual, fecha_registro, fecha_inicio_periodo, subcategoria_id, solicitud_id) VALUES
                                                                  (601, 'Fideos secos para comedor comunitario', 150, 0.0, 'UNIDADES', 'NO_CUBIERTA', CURDATE(), NULL, 1, 601),
                                                                  (602, 'Paquetes de tallarines para el hogar', 80, 20.0, 'UNIDADES', 'PARCIALMENTE_CUBIERTA', CURDATE(), CURDATE(), 1, 602),
                                                                  (603, 'Camperas de abrigo para niños', 25, 0.0, 'UNIDADES', 'NO_CUBIERTA', CURDATE(), NULL, 2, 603),
                                                                  (604, 'Kits de higiene para familias', 40, 0.0, 'UNIDADES', 'NO_CUBIERTA', CURDATE(), CURDATE(), 5, 604);

INSERT INTO donacion (id, donante_id, fecha_registro, descripcion) VALUES
                                                                       (601, 1, CURDATE(), 'Donación de fideos secos para asignación'),
                                                                       (602, 2, CURDATE(), 'Donación de camperas para asignación'),
                                                                       (603, 5, CURDATE(), 'Donación de kits de higiene para asignación');

INSERT INTO item_donacion (id, bien_id, cantidad, usado, fecha_vencimiento, path_foto, donacion_id) VALUES
                                                                                                        (601, 1, 100.0, 0, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '/img/donaciones/fideos-matchmaking.jpg', 601),
                                                                                                        (602, 2, 20.0, 1, NULL, '/img/donaciones/camperas-matchmaking.jpg', 602),
                                                                                                        (603, 5, 30.0, 0, NULL, '/img/donaciones/higiene-matchmaking.jpg', 603);

INSERT INTO donacion_segmentada (id, donacion_id, subcategoria_id, donante_id, estado_actual, unidad, cantidad, peso, alto_m, ancho_m, profundidad_m, fecha_registro) VALUES
                                                                                                                                                                          (601, 601, 1, 1, 'EN_DEPOSITO', 'UNIDADES', 100.0, 12.0, 0.5, 0.4, 0.3, CURDATE()),
                                                                                                                                                                          (602, 602, 2, 2, 'EN_DEPOSITO', 'UNIDADES', 20.0, 18.0, 0.8, 0.6, 0.4, CURDATE()),
                                                                                                                                                                          (603, 603, 5, 5, 'EN_DEPOSITO', 'UNIDADES', 30.0, 8.0, 0.3, 0.3, 0.2, CURDATE());

INSERT INTO donacion_segmentada_item_donacion (donacion_segmentada_id, item_donacion_id) VALUES
                                                                                             (601, 601),
                                                                                             (602, 602),
                                                                                             (603, 603);

INSERT INTO estado_donacion_segmentada (id, estado, timestamp, descripcion, donacion_segmentada_id) VALUES
                                                                                                        (601, 'EN_DEPOSITO', NOW(), 'Donación de fideos disponible para asignación', 601),
                                                                                                        (602, 'EN_DEPOSITO', NOW(), 'Donación de camperas disponible para asignación', 602),
                                                                                                        (603, 'EN_DEPOSITO', NOW(), 'Donación de kits de higiene disponible para asignación', 603);
SET FOREIGN_KEY_CHECKS = 1;