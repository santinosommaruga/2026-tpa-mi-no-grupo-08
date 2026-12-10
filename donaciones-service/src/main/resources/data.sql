-- ============================================================
-- DonaTrack · Script DDL y Carga de Datos de Prueba (MySQL / JPA)
-- ============================================================
-- Este script:
-- 1. Usa la base de datos 'donatrack'.
-- 2. Desactiva temporalmente la revisión de FKs.
-- 3. Elimina (DROP) de forma limpia todas las tablas del dominio.
-- 4. Crea todas las tablas con la estructura COMPLETA (incluyendo
--    latitud, longitud, peso, alto_m, ancho_m, profundidad_m).
-- 5. Inserta todos los datos de prueba necesarios para el Home,
--    métricas y carrusel de donaciones destacadas.
-- 6. Reactiva las FKs.
-- ============================================================

CREATE DATABASE IF NOT EXISTS donatrack DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE donatrack;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- 1. DROP CLEAN DE TABLAS DEL DOMINIO
-- ============================================================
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

-- ============================================================
-- 2. CREACIÓN DE TABLAS (DDL COMPLETO Y CORREGIDO)
-- ============================================================

-- Categorías de Bienes
CREATE TABLE categoria (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           nombre VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Subcategorías con unidad de medida
CREATE TABLE subcategoria (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              nombre VARCHAR(255) NOT NULL,
                              Categoria_ID BIGINT NOT NULL,
                              unidad VARCHAR(50),
                              CONSTRAINT FK_Subcategoria_Categoria FOREIGN KEY (Categoria_ID) REFERENCES categoria (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Bienes tipificados (NORMAL, PERECEDERO, ESTADO_USO)
CREATE TABLE bien (
                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                      Subcategoria_ID BIGINT NOT NULL,
                      descripcion VARCHAR(255) NOT NULL,
                      tipo_bien VARCHAR(50) NOT NULL,
                      CONSTRAINT FK_Bien_Subcategoria FOREIGN KEY (Subcategoria_ID) REFERENCES subcategoria (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Donantes (Personas humanas y jurídicas)
CREATE TABLE donante (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                         nombreorazon_social VARCHAR(255),
                         documentoOCuil BIGINT,
                         tipo_donante VARCHAR(50),
                         fecha_registro DATE,
                         fecha_nacimiento DATE,
                         genero CHAR(1),
                         direccion VARCHAR(255),
                         tipo_juridico VARCHAR(50),
                         rubro VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Entidades Beneficiarias (Incluye latitud y longitud para mapa y métricas)
CREATE TABLE entidad_beneficiaria (
                                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                      razon_social VARCHAR(255),
                                      direccion VARCHAR(255),
                                      telefono VARCHAR(50),
                                      latitud DOUBLE,
                                      longitud DOUBLE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Contactos asociados a Donantes o Representantes
CREATE TABLE contacto (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          contacto VARCHAR(255),
                          tipo_contacto_enum VARCHAR(50),
                          preferido BOOLEAN DEFAULT FALSE,
                          Donante_ID BIGINT,
                          Representante_ID BIGINT,
                          CONSTRAINT FK_Contacto_Donante FOREIGN KEY (Donante_ID) REFERENCES donante (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Representantes de Donantes o Entidades
CREATE TABLE representante (
                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                               nombre VARCHAR(255),
                               Donante_ID BIGINT,
                               entidad_beneficiaria_id BIGINT,
                               CONSTRAINT FK_Representante_Donante FOREIGN KEY (Donante_ID) REFERENCES donante (id),
                               CONSTRAINT FK_Representante_Entidad FOREIGN KEY (entidad_beneficiaria_id) REFERENCES entidad_beneficiaria (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Donación maestra registrada por un donante
CREATE TABLE donacion (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          Donante_ID BIGINT NOT NULL,
                          fecha_registro DATE,
                          descripcion VARCHAR(255),
                          CONSTRAINT FK_Donacion_Donante FOREIGN KEY (Donante_ID) REFERENCES donante (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Items específicos de la donación (Contiene Bien_ID, cantidad y path_foto)
CREATE TABLE item_donacion (
                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                               Bien_ID BIGINT NOT NULL,
                               cantidad DOUBLE,
                               usado BOOLEAN DEFAULT FALSE,
                               fecha_vencimiento DATE,
                               path_foto VARCHAR(500),
                               Donacion_ID BIGINT,
                               CONSTRAINT FK_ItemDonacion_Bien FOREIGN KEY (Bien_ID) REFERENCES bien (id),
                               CONSTRAINT FK_ItemDonacion_Donacion FOREIGN KEY (Donacion_ID) REFERENCES donacion (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Donaciones Segmentadas (Incluye peso, alto_m, ancho_m, profundidad_m)
CREATE TABLE donacion_segmentada (
                                     id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     Donacion_ID BIGINT,
                                     Subcategoria_ID BIGINT,
                                     Donante_ID BIGINT,
                                     estado_actual VARCHAR(50),
                                     unidad VARCHAR(50),
                                     cantidad DOUBLE,
                                     peso DOUBLE,
                                     alto_m DOUBLE,
                                     ancho_m DOUBLE,
                                     profundidad_m DOUBLE,
                                     fecha_registro DATE,
                                     CONSTRAINT FK_DonacionSegmentada_Donacion FOREIGN KEY (Donacion_ID) REFERENCES donacion (id),
                                     CONSTRAINT FK_DonacionSegmentada_Subcategoria FOREIGN KEY (Subcategoria_ID) REFERENCES subcategoria (id),
                                     CONSTRAINT FK_DonacionSegmentada_Donante FOREIGN KEY (Donante_ID) REFERENCES donante (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla intermedia relación ManyToMany entre donacion_segmentada e item_donacion
CREATE TABLE donacion_segmentada_item_donacion (
                                                   donacion_segmentada_id BIGINT NOT NULL,
                                                   item_donacion_id BIGINT NOT NULL,
                                                   PRIMARY KEY (donacion_segmentada_id, item_donacion_id),
                                                   CONSTRAINT FK_DSID_DonacionSegmentada FOREIGN KEY (donacion_segmentada_id) REFERENCES donacion_segmentada (id),
                                                   CONSTRAINT FK_DSID_ItemDonacion FOREIGN KEY (item_donacion_id) REFERENCES item_donacion (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Trazabilidad de Estados de la Donación Segmentada
CREATE TABLE estado_donacion_segmentada (
                                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                            estado VARCHAR(50),
                                            timestamp DATETIME,
                                            descripcion VARCHAR(255),
                                            Donacion_Segmentada_ID BIGINT,
                                            CONSTRAINT FK_EstadoDS_DonacionSegmentada FOREIGN KEY (Donacion_Segmentada_ID) REFERENCES donacion_segmentada (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Trazabilidad de Entregas (Logística / Camiones)
CREATE TABLE estado_entrega_donacion_segmentada (
                                                 id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                                 id_camion BIGINT,
                                                 estado VARCHAR(50),
                                                 descripcion VARCHAR(255),
                                                 persona_que_recibio VARCHAR(255),
                                                 timestamp DATETIME,
                                                 Donacion_Segmentada_ID BIGINT,
                                                 CONSTRAINT FK_EstadoEntrega_DonacionSegmentada FOREIGN KEY (Donacion_Segmentada_ID) REFERENCES donacion_segmentada (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Fotos de evidencia de la entrega realizada
CREATE TABLE estado_entrega_fotos (
                                     estado_entrega_id BIGINT NOT NULL,
                                     foto_url VARCHAR(500),
                                     CONSTRAINT FK_EstadoEntrega_Fotos FOREIGN KEY (estado_entrega_id) REFERENCES estado_entrega_donacion_segmentada (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Solicitudes de asistencia de Entidades Beneficiarias
CREATE TABLE solicitud (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           fecha_registro DATE,
                           tipo_solicitud VARCHAR(50),
                           tipo_estado_solicitud VARCHAR(50),
                           tipo_plazo_solicitud VARCHAR(50),
                           entidad_beneficiaria_id BIGINT,
                           CONSTRAINT FK_Solicitud_Entidad FOREIGN KEY (entidad_beneficiaria_id) REFERENCES entidad_beneficiaria (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE estado_solicitud (
                                  id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                  estado VARCHAR(50),
                                  timestamp DATETIME,
                                  Solicitud_ID BIGINT,
                                  CONSTRAINT FK_EstadoSolicitud_Solicitud FOREIGN KEY (Solicitud_ID) REFERENCES solicitud (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Necesidades registradas por Entidades
CREATE TABLE necesidad (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           descripcion VARCHAR(255),
                           cantidad DOUBLE,
                           unidad VARCHAR(50),
                           estado_actual VARCHAR(50),
                           fecha_registro DATE,
                           Subcategoria_ID BIGINT,
                           Solicitud_ID BIGINT,
                           CONSTRAINT FK_Necesidad_Subcategoria FOREIGN KEY (Subcategoria_ID) REFERENCES subcategoria (id),
                           CONSTRAINT FK_Necesidad_Solicitud FOREIGN KEY (Solicitud_ID) REFERENCES solicitud (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE estado_necesidad (
                                  id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                  estado VARCHAR(50),
                                  timestamp DATETIME,
                                  Necesidad_ID BIGINT,
                                  CONSTRAINT FK_EstadoNecesidad_Necesidad FOREIGN KEY (Necesidad_ID) REFERENCES necesidad (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
-- 3. INSERCIÓN DE DATOS DE PRUEBA COMPLETOS
-- ============================================================

-- 1. Categorías
INSERT INTO categoria (id, nombre) VALUES
                                       (1, 'Alimentos no perecederos'),
                                       (2, 'Ropa y Calzado'),
                                       (3, 'Mobiliario y Equipamiento'),
                                       (4, 'Insumos Médicos y Sanitarios'),
                                       (5, 'Artículos de Higiene');

-- 2. Subcategorías
INSERT INTO subcategoria (id, nombre, Categoria_ID, unidad) VALUES
                                                                (1, 'Fideos y Pastas Secas', 1, 'UNIDADES'),
                                                                (2, 'Camperas de Abrigo', 2, 'UNIDADES'),
                                                                (3, 'Sillas y Mesas Escolares', 3, 'UNIDADES'),
                                                                (4, 'Botiquines de Primeros Auxilios', 4, 'UNIDADES'),
                                                                (5, 'Kits de Higiene Personal', 5, 'UNIDADES');

-- 3. Bienes
INSERT INTO bien (id, Subcategoria_ID, descripcion, tipo_bien) VALUES
                                                                   (1, 1, 'Paquetes de fideos tallarines 500g', 'PERECEDERO'),
                                                                   (2, 2, 'Camperas talle M/L para adulto', 'ESTADO_USO'),
                                                                   (3, 3, 'Sillas reforzadas para aula', 'NORMAL'),
                                                                   (4, 4, 'Cajas de botiquines y gasas estériles', 'PERECEDERO'),
                                                                   (5, 5, 'Kits de higiene y cuidado personal', 'NORMAL');

-- 4. Donantes
INSERT INTO donante (id, nombreorazon_social, documentoOCuil, tipo_donante, fecha_registro, fecha_nacimiento, genero, direccion, tipo_juridico, rubro) VALUES
                                                                                                                                                           (1, 'Molinos Río de la Plata S.A.', 30500123456, 'JURIDICO', CURDATE(), NULL, NULL, 'Av. Paseo Colón 746, CABA', 'EMPRESA', 'Alimenticio'),
                                                                                                                                                           (2, 'Textil San Martín SRL', 30708912345, 'JURIDICO', CURDATE(), NULL, NULL, 'San Martín 1420, CABA', 'EMPRESA', 'Textil'),
                                                                                                                                                           (3, 'Carlos Alberto Pérez', 20283456789, 'HUMANO', CURDATE(), '1982-05-14', 'M', 'Av. Rivadavia 4520, CABA', NULL, NULL),
                                                                                                                                                           (4, 'Farmacéutica Belgrano', 30651239874, 'JURIDICO', CURDATE(), NULL, NULL, 'Av. Cabildo 2230, CABA', 'EMPRESA', 'Salud'),
                                                                                                                                                           (5, 'María Laura Gómez', 27329876541, 'HUMANO', CURDATE(), '1990-11-23', 'F', 'Calle 12 N° 450, La Plata', NULL, NULL);

-- 5. Entidades Beneficiarias (Con latitud y longitud)
INSERT INTO entidad_beneficiaria (id, razon_social, direccion, telefono, latitud, longitud) VALUES
                                                                                                (1, 'Comedor Infantil Escobar Sonrisas', 'Calle Los Jazmines 340, Belén de Escobar', '011-4792-1234', -34.3480, -58.7910),
                                                                                                (2, 'Hogar de Niños San Martín', 'Av. San Martín 1820, San Martín', '011-4755-5678', -34.5789, -58.5320),
                                                                                                (3, 'Escuela Rural N°10 La Esperanza', 'Ruta 8 Km 65, Exaltación de la Cruz', '02323-491200', -34.3310, -59.0830),
                                                                                                (4, 'Centro Comunitario Esperanza Barrial', 'Av. Perón 3200, La Matanza', '011-4696-8800', -34.7210, -58.5620);

-- Representante de prueba para recibir notificaciones de asignación
INSERT INTO representante (id, nombre, entidad_beneficiaria_id) VALUES
                                                                    (1, 'Representante de prueba', 1);

INSERT INTO contacto (id, contacto, tipo_contacto_enum, preferido, Representante_ID) VALUES
                                                                                         (1, 'litovchenko5108@gmail.com', 'MAIL', TRUE, 1);

INSERT INTO contacto (id, contacto, tipo_contacto_enum, preferido, Donante_ID) VALUES
                                                                                  (2, 'litovchenko5108@gmail.com', 'MAIL', TRUE, 1);

-- Solicitudes y necesidades activas para probar el matchmaking
INSERT INTO solicitud (id, fecha_registro, tipo_solicitud, tipo_estado_solicitud, tipo_plazo_solicitud, entidad_beneficiaria_id) VALUES
                                                                          (1, CURDATE(), 'EXTRAORDINARIO', 'PENDIENTE', 'INMEDIATO', 1),
                                                                          (2, CURDATE(), 'RECURRENTE', 'PENDIENTE', 'MENSUAL', 2),
                                                                          (3, CURDATE(), 'EXTRAORDINARIO', 'PENDIENTE', 'SEMANAL', 3),
                                                                          (4, CURDATE(), 'RECURRENTE', 'PENDIENTE', 'MENSUAL', 4);

INSERT INTO necesidad (id, descripcion, cantidad, unidad, estado_actual, fecha_registro, Subcategoria_ID, Solicitud_ID) VALUES
                                                                  (1, 'Paquetes de fideos para comedor comunitario', 200, 'UNIDADES', 'NO_CUBIERTA', CURDATE(), 1, 1),
                                                                  (2, 'Camperas de abrigo para niños', 40, 'UNIDADES', 'NO_CUBIERTA', CURDATE(), 2, 2),
                                                                  (3, 'Sillas escolares para aulas rurales', 30, 'UNIDADES', 'NO_CUBIERTA', CURDATE(), 3, 3),
                                                                  (4, 'Botiquines y gasas para atención comunitaria', 15, 'UNIDADES', 'PARCIALMENTE_CUBIERTA', CURDATE(), 4, 4),
                                                                  (5, 'Kits de higiene personal para familias', 20, 'UNIDADES', 'NO_CUBIERTA', CURDATE(), 5, 1),
                                                                  (6, 'Fideos secos para preparar viandas', 80, 'UNIDADES', 'NO_CUBIERTA', CURDATE(), 1, 2),
                                                                  (7, 'Paquetes de tallarines para comedor escolar', 120, 'UNIDADES', 'PARCIALMENTE_CUBIERTA', CURDATE(), 1, 3),
                                                                  (8, 'Fideos secos variados para familias', 60, 'UNIDADES', 'NO_CUBIERTA', CURDATE(), 1, 4),
                                                                  (9, 'Fideos para reforzar las viandas del comedor', 150, 'UNIDADES', 'NO_CUBIERTA', CURDATE(), 1, 1);

-- 6. Donaciones
INSERT INTO donacion (id, Donante_ID, fecha_registro, descripcion) VALUES
                                                                       (1, 1, CURDATE(), 'Donación de alimentos para comedores comunitarios'),
                                                                       (2, 2, CURDATE(), 'Donación de ropa de abrigo para campaña de invierno'),
                                                                       (3, 3, CURDATE(), 'Donación de mobiliario para escuelas rurales'),
                                                                       (4, 4, CURDATE(), 'Donación de insumos médicos de primeros auxilios'),
                                                                       (5, 5, CURDATE(), 'Donación de artículos de higiene personal');

-- 7. Items de Donación
INSERT INTO item_donacion (id, Bien_ID, cantidad, usado, fecha_vencimiento, path_foto, Donacion_ID) VALUES
                                                                                                        (1, 1, 120.0, 0, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '/img/donaciones/fideos.jpg', 1),
                                                                                                        (2, 2, 80.0, 1, NULL, '/img/donaciones/camperas.jpg', 2),
                                                                                                        (3, 3, 45.0, 0, NULL, '/img/donaciones/sillas.jpg', 3),
                                                                                                        (4, 4, 30.0, 0, DATE_ADD(CURDATE(), INTERVAL 2 YEAR), '/img/donaciones/botiquines.jpg', 4),
                                                                                                        (5, 5, 25.0, 0, NULL, '/img/donaciones/higiene.jpg', 5);

-- 8. Donaciones Segmentadas (Con peso, alto_m, ancho_m, profundidad_m)
INSERT INTO donacion_segmentada (id, Donacion_ID, Subcategoria_ID, Donante_ID, estado_actual, unidad, cantidad, peso, alto_m, ancho_m, profundidad_m, fecha_registro) VALUES
                                                                                                                                                                          (1, 1, 1, 1, 'EN_DEPOSITO', 'UNIDADES', 120.0, 15.0, 0.5, 0.4, 0.3, CURDATE()),
                                                                                                                                                                          (2, 2, 2, 2, 'ENTREGADA', 'UNIDADES', 80.0, 25.0, 0.8, 0.6, 0.4, CURDATE()),
                                                                                                                                                                          (3, 3, 3, 3, 'ENTREGADA', 'UNIDADES', 45.0, 60.0, 1.2, 0.8, 0.6, CURDATE()),
                                                                                                                                                                          (4, 4, 4, 4, 'ENTREGADA', 'UNIDADES', 30.0, 10.0, 0.4, 0.3, 0.2, CURDATE()),
                                                                                                                                                                          (5, 5, 5, 5, 'ENTREGADA', 'UNIDADES', 25.0, 8.0, 0.3, 0.3, 0.2, CURDATE());

-- 9. Relación donacion_segmentada - item_donacion
INSERT INTO donacion_segmentada_item_donacion (donacion_segmentada_id, item_donacion_id) VALUES
                                                                                             (1, 1),
                                                                                             (2, 2),
                                                                                             (3, 3),
                                                                                             (4, 4),
                                                                                             (5, 5);

-- 10. Trazabilidad de Estados
INSERT INTO estado_donacion_segmentada (id, estado, timestamp, descripcion, Donacion_Segmentada_ID) VALUES
                                                                                                        (1, 'EN_DEPOSITO', NOW(), 'Donación disponible para asignación', 1),
                                                                                                        (2, 'ENTREGADA', NOW(), 'Donación entregada a la entidad beneficiaria', 2),
                                                                                                        (3, 'ENTREGADA', NOW(), 'Donación entregada a la entidad beneficiaria', 3),
                                                                                                        (4, 'ENTREGADA', NOW(), 'Donación entregada a la entidad beneficiaria', 4),
                                                                                                        (5, 'ENTREGADA', NOW(), 'Donación entregada a la entidad beneficiaria', 5);

SET FOREIGN_KEY_CHECKS = 1;
