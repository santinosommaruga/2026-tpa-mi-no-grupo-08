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
DROP TABLE IF EXISTS EstadoEntrega_Fotos;
DROP TABLE IF EXISTS Estado_Entrega_Fotos;
DROP TABLE IF EXISTS EstadoEntregaDonacionSegmentada;
DROP TABLE IF EXISTS Estado_Entrega_Donacion_Segmentada;
DROP TABLE IF EXISTS Estado_Donacion_Segmentada;
DROP TABLE IF EXISTS EstadoDonacionSegmentada;
DROP TABLE IF EXISTS Donacion_Segmentada_Item_Donacion;
DROP TABLE IF EXISTS DonacionSegmentada_ItemDonacion;
DROP TABLE IF EXISTS Item_Donacion;
DROP TABLE IF EXISTS ItemDonacion;
DROP TABLE IF EXISTS Donacion_Segmentada;
DROP TABLE IF EXISTS DonacionSegmentada;
DROP TABLE IF EXISTS Donacion;
DROP TABLE IF EXISTS Estado_Necesidad;
DROP TABLE IF EXISTS Necesidad;
DROP TABLE IF EXISTS Estado_Solicitud;
DROP TABLE IF EXISTS Solicitud;
DROP TABLE IF EXISTS Representante;
DROP TABLE IF EXISTS Contacto;
DROP TABLE IF EXISTS Entidad_Beneficiaria;
DROP TABLE IF EXISTS EntidadBeneficiaria;
DROP TABLE IF EXISTS Donante;
DROP TABLE IF EXISTS Bien;
DROP TABLE IF EXISTS Subcategoria;
DROP TABLE IF EXISTS Categoria;

-- ============================================================
-- 2. CREACIÓN DE TABLAS (DDL COMPLETO Y CORREGIDO)
-- ============================================================

-- Categorías de Bienes
CREATE TABLE Categoria (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           nombre VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Subcategorías con unidad de medida
CREATE TABLE Subcategoria (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              nombre VARCHAR(255) NOT NULL,
                              Categoria_ID BIGINT NOT NULL,
                              unidad VARCHAR(50),
                              CONSTRAINT FK_Subcategoria_Categoria FOREIGN KEY (Categoria_ID) REFERENCES Categoria (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Bienes tipificados (NORMAL, PERECEDERO, ESTADO_USO)
CREATE TABLE Bien (
                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                      Subcategoria_ID BIGINT NOT NULL,
                      descripcion VARCHAR(255) NOT NULL,
                      tipo_bien VARCHAR(50) NOT NULL,
                      CONSTRAINT FK_Bien_Subcategoria FOREIGN KEY (Subcategoria_ID) REFERENCES Subcategoria (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Donantes (Personas humanas y jurídicas)
CREATE TABLE Donante (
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
CREATE TABLE Entidad_Beneficiaria (
                                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                      razon_social VARCHAR(255),
                                      direccion VARCHAR(255),
                                      telefono VARCHAR(50),
                                      latitud DOUBLE,
                                      longitud DOUBLE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Contactos asociados a Donantes o Representantes
CREATE TABLE Contacto (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          contacto VARCHAR(255),
                          tipo_contacto_enum VARCHAR(50),
                          preferido BOOLEAN DEFAULT FALSE,
                          Donante_ID BIGINT,
                          Representante_ID BIGINT,
                          CONSTRAINT FK_Contacto_Donante FOREIGN KEY (Donante_ID) REFERENCES Donante (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Representantes de Donantes o Entidades
CREATE TABLE Representante (
                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                               nombre VARCHAR(255),
                               Donante_ID BIGINT,
                               EntidadBeneficiaria_ID BIGINT,
                               CONSTRAINT FK_Representante_Donante FOREIGN KEY (Donante_ID) REFERENCES Donante (id),
                               CONSTRAINT FK_Representante_Entidad FOREIGN KEY (EntidadBeneficiaria_ID) REFERENCES Entidad_Beneficiaria (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Donación maestra registrada por un donante
CREATE TABLE Donacion (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          Donante_ID BIGINT NOT NULL,
                          fecha_registro DATE,
                          descripcion VARCHAR(255),
                          CONSTRAINT FK_Donacion_Donante FOREIGN KEY (Donante_ID) REFERENCES Donante (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Items específicos de la donación (Contiene Bien_ID, cantidad y path_foto)
CREATE TABLE Item_Donacion (
                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                               Bien_ID BIGINT NOT NULL,
                               cantidad DOUBLE,
                               usado BOOLEAN DEFAULT FALSE,
                               fecha_vencimiento DATE,
                               path_foto VARCHAR(500),
                               Donacion_ID BIGINT,
                               CONSTRAINT FK_ItemDonacion_Bien FOREIGN KEY (Bien_ID) REFERENCES Bien (id),
                               CONSTRAINT FK_ItemDonacion_Donacion FOREIGN KEY (Donacion_ID) REFERENCES Donacion (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Donaciones Segmentadas (Incluye peso, alto_m, ancho_m, profundidad_m)
CREATE TABLE Donacion_Segmentada (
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
                                     CONSTRAINT FK_DonacionSegmentada_Donacion FOREIGN KEY (Donacion_ID) REFERENCES Donacion (id),
                                     CONSTRAINT FK_DonacionSegmentada_Subcategoria FOREIGN KEY (Subcategoria_ID) REFERENCES Subcategoria (id),
                                     CONSTRAINT FK_DonacionSegmentada_Donante FOREIGN KEY (Donante_ID) REFERENCES Donante (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla intermedia relación ManyToMany entre Donacion_Segmentada e Item_Donacion
CREATE TABLE Donacion_Segmentada_Item_Donacion (
                                                   Donacion_Segmentada_ID BIGINT NOT NULL,
                                                   Item_Donacion_ID BIGINT NOT NULL,
                                                   PRIMARY KEY (Donacion_Segmentada_ID, Item_Donacion_ID),
                                                   CONSTRAINT FK_DSID_DonacionSegmentada FOREIGN KEY (Donacion_Segmentada_ID) REFERENCES Donacion_Segmentada (id),
                                                   CONSTRAINT FK_DSID_ItemDonacion FOREIGN KEY (Item_Donacion_ID) REFERENCES Item_Donacion (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Trazabilidad de Estados de la Donación Segmentada
CREATE TABLE Estado_Donacion_Segmentada (
                                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                            estado VARCHAR(50),
                                            timestamp DATETIME,
                                            descripcion VARCHAR(255),
                                            Donacion_Segmentada_ID BIGINT,
                                            CONSTRAINT FK_EstadoDS_DonacionSegmentada FOREIGN KEY (Donacion_Segmentada_ID) REFERENCES Donacion_Segmentada (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Trazabilidad de Entregas (Logística / Camiones)
CREATE TABLE Estado_Entrega_Donacion_Segmentada (
                                                 id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                                 id_camion BIGINT,
                                                 estado VARCHAR(50),
                                                 descripcion VARCHAR(255),
                                                 persona_que_recibio VARCHAR(255),
                                                 timestamp DATETIME,
                                                 Donacion_Segmentada_ID BIGINT,
                                                 CONSTRAINT FK_EstadoEntrega_DonacionSegmentada FOREIGN KEY (Donacion_Segmentada_ID) REFERENCES Donacion_Segmentada (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Fotos de evidencia de la entrega realizada
CREATE TABLE Estado_Entrega_Fotos (
                                     Estado_Entrega_ID BIGINT NOT NULL,
                                     foto_url VARCHAR(500),
                                     CONSTRAINT FK_EstadoEntrega_Fotos FOREIGN KEY (Estado_Entrega_ID) REFERENCES Estado_Entrega_Donacion_Segmentada (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Solicitudes de asistencia de Entidades Beneficiarias
CREATE TABLE Solicitud (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           fecha_registro DATE,
                           EntidadBeneficiaria_ID BIGINT,
                           CONSTRAINT FK_Solicitud_Entidad FOREIGN KEY (EntidadBeneficiaria_ID) REFERENCES Entidad_Beneficiaria (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE Estado_Solicitud (
                                  id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                  estado VARCHAR(50),
                                  timestamp DATETIME,
                                  Solicitud_ID BIGINT,
                                  CONSTRAINT FK_EstadoSolicitud_Solicitud FOREIGN KEY (Solicitud_ID) REFERENCES Solicitud (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Necesidades registradas por Entidades
CREATE TABLE Necesidad (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           descripcion VARCHAR(255),
                           cantidad DOUBLE,
                           unidad VARCHAR(50),
                           estado_actual VARCHAR(50),
                           fecha_registro DATE,
                           Subcategoria_ID BIGINT,
                           Solicitud_ID BIGINT,
                           CONSTRAINT FK_Necesidad_Subcategoria FOREIGN KEY (Subcategoria_ID) REFERENCES Subcategoria (id),
                           CONSTRAINT FK_Necesidad_Solicitud FOREIGN KEY (Solicitud_ID) REFERENCES Solicitud (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE Estado_Necesidad (
                                  id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                  estado VARCHAR(50),
                                  timestamp DATETIME,
                                  Necesidad_ID BIGINT,
                                  CONSTRAINT FK_EstadoNecesidad_Necesidad FOREIGN KEY (Necesidad_ID) REFERENCES Necesidad (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
-- 3. INSERCIÓN DE DATOS DE PRUEBA COMPLETOS
-- ============================================================

-- 1. Categorías
INSERT INTO Categoria (id, nombre) VALUES
                                       (1, 'Alimentos no perecederos'),
                                       (2, 'Ropa y Calzado'),
                                       (3, 'Mobiliario y Equipamiento'),
                                       (4, 'Insumos Médicos y Sanitarios'),
                                       (5, 'Artículos de Higiene');

-- 2. Subcategorías
INSERT INTO Subcategoria (id, nombre, Categoria_ID, unidad) VALUES
                                                                (1, 'Fideos y Pastas Secas', 1, 'UNIDADES'),
                                                                (2, 'Camperas de Abrigo', 2, 'UNIDADES'),
                                                                (3, 'Sillas y Mesas Escolares', 3, 'UNIDADES'),
                                                                (4, 'Botiquines de Primeros Auxilios', 4, 'UNIDADES'),
                                                                (5, 'Kits de Higiene Personal', 5, 'UNIDADES');

-- 3. Bienes
INSERT INTO Bien (id, Subcategoria_ID, descripcion, tipo_bien) VALUES
                                                                   (1, 1, 'Paquetes de fideos tallarines 500g', 'PERECEDERO'),
                                                                   (2, 2, 'Camperas talle M/L para adulto', 'ESTADO_USO'),
                                                                   (3, 3, 'Sillas reforzadas para aula', 'NORMAL'),
                                                                   (4, 4, 'Cajas de botiquines y gasas estériles', 'PERECEDERO'),
                                                                   (5, 5, 'Kits de higiene y cuidado personal', 'NORMAL');

-- 4. Donantes
INSERT INTO Donante (id, nombreorazon_social, documentoOCuil, tipo_donante, fecha_registro, fecha_nacimiento, genero, direccion, tipo_juridico, rubro) VALUES
                                                                                                                                                           (1, 'Molinos Río de la Plata S.A.', 30500123456, 'JURIDICO', CURDATE(), NULL, NULL, 'Av. Paseo Colón 746, CABA', 'EMPRESA', 'Alimenticio'),
                                                                                                                                                           (2, 'Textil San Martín SRL', 30708912345, 'JURIDICO', CURDATE(), NULL, NULL, 'San Martín 1420, CABA', 'EMPRESA', 'Textil'),
                                                                                                                                                           (3, 'Carlos Alberto Pérez', 20283456789, 'HUMANO', CURDATE(), '1982-05-14', 'M', 'Av. Rivadavia 4520, CABA', NULL, NULL),
                                                                                                                                                           (4, 'Farmacéutica Belgrano', 30651239874, 'JURIDICO', CURDATE(), NULL, NULL, 'Av. Cabildo 2230, CABA', 'EMPRESA', 'Salud'),
                                                                                                                                                           (5, 'María Laura Gómez', 27329876541, 'HUMANO', CURDATE(), '1990-11-23', 'F', 'Calle 12 N° 450, La Plata', NULL, NULL);

-- 5. Entidades Beneficiarias (Con latitud y longitud)
INSERT INTO Entidad_Beneficiaria (id, razon_social, direccion, telefono, latitud, longitud) VALUES
                                                                                                (1, 'Comedor Infantil Escobar Sonrisas', 'Calle Los Jazmines 340, Belén de Escobar', '011-4792-1234', -34.3480, -58.7910),
                                                                                                (2, 'Hogar de Niños San Martín', 'Av. San Martín 1820, San Martín', '011-4755-5678', -34.5789, -58.5320),
                                                                                                (3, 'Escuela Rural N°10 La Esperanza', 'Ruta 8 Km 65, Exaltación de la Cruz', '02323-491200', -34.3310, -59.0830),
                                                                                                (4, 'Centro Comunitario Esperanza Barrial', 'Av. Perón 3200, La Matanza', '011-4696-8800', -34.7210, -58.5620);

-- 6. Donaciones
INSERT INTO Donacion (id, Donante_ID, fecha_registro, descripcion) VALUES
                                                                       (1, 1, CURDATE(), 'Donación de alimentos para comedores comunitarios'),
                                                                       (2, 2, CURDATE(), 'Donación de ropa de abrigo para campaña de invierno'),
                                                                       (3, 3, CURDATE(), 'Donación de mobiliario para escuelas rurales'),
                                                                       (4, 4, CURDATE(), 'Donación de insumos médicos de primeros auxilios'),
                                                                       (5, 5, CURDATE(), 'Donación de artículos de higiene personal');

-- 7. Items de Donación
INSERT INTO Item_Donacion (id, Bien_ID, cantidad, usado, fecha_vencimiento, path_foto, Donacion_ID) VALUES
                                                                                                        (1, 1, 120.0, 0, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '/img/donaciones/fideos.jpg', 1),
                                                                                                        (2, 2, 80.0, 1, NULL, '/img/donaciones/camperas.jpg', 2),
                                                                                                        (3, 3, 45.0, 0, NULL, '/img/donaciones/sillas.jpg', 3),
                                                                                                        (4, 4, 30.0, 0, DATE_ADD(CURDATE(), INTERVAL 2 YEAR), '/img/donaciones/botiquines.jpg', 4),
                                                                                                        (5, 5, 25.0, 0, NULL, '/img/donaciones/higiene.jpg', 5);

-- 8. Donaciones Segmentadas (Con peso, alto_m, ancho_m, profundidad_m)
INSERT INTO Donacion_Segmentada (id, Donacion_ID, Subcategoria_ID, Donante_ID, estado_actual, unidad, cantidad, peso, alto_m, ancho_m, profundidad_m, fecha_registro) VALUES
                                                                                                                                                                          (1, 1, 1, 1, 'ENTREGADA', 'UNIDADES', 120.0, 15.0, 0.5, 0.4, 0.3, CURDATE()),
                                                                                                                                                                          (2, 2, 2, 2, 'ENTREGADA', 'UNIDADES', 80.0, 25.0, 0.8, 0.6, 0.4, CURDATE()),
                                                                                                                                                                          (3, 3, 3, 3, 'ENTREGADA', 'UNIDADES', 45.0, 60.0, 1.2, 0.8, 0.6, CURDATE()),
                                                                                                                                                                          (4, 4, 4, 4, 'ENTREGADA', 'UNIDADES', 30.0, 10.0, 0.4, 0.3, 0.2, CURDATE()),
                                                                                                                                                                          (5, 5, 5, 5, 'ENTREGADA', 'UNIDADES', 25.0, 8.0, 0.3, 0.3, 0.2, CURDATE());

-- 9. Relación DonacionSegmentada - ItemDonacion
INSERT INTO Donacion_Segmentada_Item_Donacion (Donacion_Segmentada_ID, Item_Donacion_ID) VALUES
                                                                                             (1, 1),
                                                                                             (2, 2),
                                                                                             (3, 3),
                                                                                             (4, 4),
                                                                                             (5, 5);

-- 10. Trazabilidad de Estados
INSERT INTO Estado_Donacion_Segmentada (id, estado, timestamp, descripcion, Donacion_Segmentada_ID) VALUES
                                                                                                        (1, 'ENTREGADA', NOW(), 'Donación entregada a la entidad beneficiaria', 1),
                                                                                                        (2, 'ENTREGADA', NOW(), 'Donación entregada a la entidad beneficiaria', 2),
                                                                                                        (3, 'ENTREGADA', NOW(), 'Donación entregada a la entidad beneficiaria', 3),
                                                                                                        (4, 'ENTREGADA', NOW(), 'Donación entregada a la entidad beneficiaria', 4),
                                                                                                        (5, 'ENTREGADA', NOW(), 'Donación entregada a la entidad beneficiaria', 5);

-- 11. Flujo 5: donaciones con la asignación realizada
INSERT INTO Donacion (id, Donante_ID, fecha_registro, descripcion) VALUES
                                                                       (501, 1, CURDATE(), 'Fideos para el Comedor Infantil Escobar Sonrisas'),
                                                                       (502, 3, CURDATE(), 'Sillas para el Hogar de Niños San Martín'),
                                                                       (503, 5, CURDATE(), 'Kits de higiene para el Centro Comunitario Esperanza Barrial');

INSERT INTO Item_Donacion (id, Bien_ID, cantidad, usado, fecha_vencimiento, path_foto, Donacion_ID) VALUES
                                                                                                        (501, 1, 30.0, 0, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '/img/donaciones/fideos.jpg', 501),
                                                                                                        (502, 3, 4.0, 0, NULL, '/img/donaciones/sillas.jpg', 502),
                                                                                                        (503, 5, 10.0, 0, NULL, '/img/donaciones/higiene.jpg', 503);

INSERT INTO Donacion_Segmentada (id, Donacion_ID, Subcategoria_ID, Donante_ID, estado_actual, unidad, cantidad, peso, alto_m, ancho_m, profundidad_m, fecha_registro) VALUES
                                                                                                                                                                          (501, 501, 1, 1, 'ASIGNADA', 'UNIDADES', 30.0, 15.0, 0.5, 0.4, 0.3, CURDATE()),
                                                                                                                                                                          (502, 502, 3, 3, 'ASIGNADA', 'UNIDADES', 4.0, 25.0, 0.8, 0.6, 0.4, CURDATE()),
                                                                                                                                                                          (503, 503, 5, 5, 'ASIGNADA', 'UNIDADES', 10.0, 8.0, 0.3, 0.3, 0.2, CURDATE());

INSERT INTO Donacion_Segmentada_Item_Donacion (Donacion_Segmentada_ID, Item_Donacion_ID) VALUES
                                                                                             (501, 501),
                                                                                             (502, 502),
                                                                                             (503, 503);

INSERT INTO Estado_Donacion_Segmentada (id, estado, timestamp, descripcion, Donacion_Segmentada_ID) VALUES
                                                                                                        (501, 'EN_DEPOSITO', NOW() - INTERVAL 2 DAY, 'Donación recibida en el depósito', 501),
                                                                                                        (502, 'ASIGNADA', NOW() - INTERVAL 1 DAY, 'Asignada al Comedor Infantil Escobar Sonrisas', 501),
                                                                                                        (503, 'EN_DEPOSITO', NOW() - INTERVAL 2 DAY, 'Donación recibida en el depósito', 502),
                                                                                                        (504, 'ASIGNADA', NOW() - INTERVAL 1 DAY, 'Asignada al Hogar de Niños San Martín', 502),
                                                                                                        (505, 'EN_DEPOSITO', NOW() - INTERVAL 2 DAY, 'Donación recibida en el depósito', 503),
                                                                                                        (506, 'ASIGNADA', NOW() - INTERVAL 1 DAY, 'Asignada al Centro Comunitario Esperanza Barrial', 503);
SET FOREIGN_KEY_CHECKS = 1;
