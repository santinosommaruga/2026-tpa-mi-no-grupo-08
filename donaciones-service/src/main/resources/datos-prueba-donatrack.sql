-- ============================================================
-- DonaTrack · Script DDL y Carga de Datos de Prueba (MySQL / JPA)
-- ============================================================
-- Este script:
-- 1. Desactiva temporalmente las FKs.
-- 2. Elimina (DROP) todas las tablas del dominio de donaciones
--    PRESERVANDO intactas las tablas de seguridad:
--    'usuarios', 'roles', 'permisos' y 'rol_permisos'.
-- 3. Vuelve a crear (CREATE TABLE) la estructura completa del dominio
--    con las nomenclaturas exactas de Spring Boot y JPA.
-- 4. Inserta los datos de prueba del script corregido para métricas
--    y las 5 cards destacadas del carrusel.
-- 5. Reactiva las FKs.
-- ============================================================

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- 1. DROP DE TABLAS DEL DOMINIO (Excepto usuarios, roles, permisos)
-- ============================================================
DROP TABLE IF EXISTS Estado_Donacion_Segmentada;
DROP TABLE IF EXISTS EstadoDonacionSegmentada;
DROP TABLE IF EXISTS EstadoEntrega_Fotos;
DROP TABLE IF EXISTS EstadoEntregaDonacionSegmentada;
DROP TABLE IF EXISTS Estado_Entrega_Donacion_Segmentada;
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
-- 2. CREACIÓN DE TABLAS (DDL)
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

-- Entidades Beneficiarias (Comedores, Hogares, Escuelas)
CREATE TABLE Entidad_Beneficiaria (
                                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                      razon_social VARCHAR(255),
                                      direccion VARCHAR(255),
                                      telefono VARCHAR(50)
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

-- Donaciones Segmentadas agrupadas por subcategoría y compatibilidad
CREATE TABLE Donacion_Segmentada (
                                     id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     Donacion_ID BIGINT,
                                     Subcategoria_ID BIGINT,
                                     Donante_ID BIGINT,
                                     estado_actual VARCHAR(50),
                                     unidad VARCHAR(50),
                                     cantidad DOUBLE,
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
CREATE TABLE EstadoEntregaDonacionSegmentada (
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
CREATE TABLE EstadoEntrega_Fotos (
                                     EstadoEntrega_ID BIGINT NOT NULL,
                                     foto_url VARCHAR(500),
                                     CONSTRAINT FK_EstadoEntrega_Fotos FOREIGN KEY (EstadoEntrega_ID) REFERENCES EstadoEntregaDonacionSegmentada (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Solicitudes de asistencia de Entidades Beneficiarias
CREATE TABLE Solicitud (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           fecha_registro DATE,
                           tipo_solicitud VARCHAR(50),
                           EntidadBeneficiaria_ID BIGINT,
                           tipo_estado_solicitud VARCHAR(50),
                           tipo_plazo_solicitud VARCHAR(50),
                           CONSTRAINT FK_Solicitud_Entidad FOREIGN KEY (EntidadBeneficiaria_ID) REFERENCES Entidad_Beneficiaria (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Trazabilidad de Estados de la Solicitud
CREATE TABLE Estado_Solicitud (
                                  id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                  timestamp DATETIME,
                                  tipo_estado_solicitud VARCHAR(50),
                                  descripcion VARCHAR(255),
                                  Solicitud_ID BIGINT,
                                  CONSTRAINT FK_EstadoSolicitud_Solicitud FOREIGN KEY (Solicitud_ID) REFERENCES Solicitud (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Necesidades individuales declaradas dentro de una solicitud
CREATE TABLE Necesidad (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           fecha_registro DATE,
                           Subcategoria_ID BIGINT,
                           descripcion VARCHAR(255),
                           Solicitud_ID BIGINT,
                           cantidad INT,
                           unidad VARCHAR(50),
                           tipo_estado_necesidad VARCHAR(50),
                           CONSTRAINT FK_Necesidad_Subcategoria FOREIGN KEY (Subcategoria_ID) REFERENCES Subcategoria (id),
                           CONSTRAINT FK_Necesidad_Solicitud FOREIGN KEY (Solicitud_ID) REFERENCES Solicitud (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Trazabilidad de Estados de la Necesidad
CREATE TABLE Estado_Necesidad (
                                  id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                  timestamp DATETIME,
                                  tipo_estado_necesidad VARCHAR(50),
                                  descripcion VARCHAR(255),
                                  Necesidad_ID BIGINT,
                                  CONSTRAINT FK_EstadoNecesidad_Necesidad FOREIGN KEY (Necesidad_ID) REFERENCES Necesidad (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
-- 3. INSERCIÓN DE DATOS DE PRUEBA (Script Corregido)
-- ============================================================

-- 1. Categorías
INSERT INTO Categoria (id, nombre) VALUES
                                       (1, 'Alimentos'),
                                       (2, 'Vestimenta'),
                                       (3, 'Mobiliario'),
                                       (4, 'Salud y Farmacia'),
                                       (5, 'Higiene y Limpieza')
    ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

-- 2. Subcategorías
INSERT INTO Subcategoria (id, nombre, Categoria_ID, unidad) VALUES
                                                                (1, 'Alimentos no perecederos', 1, 'UNIDADES'),
                                                                (2, 'Ropa de abrigo', 2, 'UNIDADES'),
                                                                (3, 'Mobiliario escolar', 3, 'UNIDADES'),
                                                                (4, 'Insumos de primeros auxilios', 4, 'UNIDADES'),
                                                                (5, 'Kits de aseo personal', 5, 'UNIDADES')
    ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), Categoria_ID = VALUES(Categoria_ID), unidad = VALUES(unidad);

-- 3. Bienes
INSERT INTO Bien (id, Subcategoria_ID, descripcion, tipo_bien) VALUES
                                                                   (1, 1, '100 paquetes de fideos secos', 'PERECEDERO'),
                                                                   (2, 2, 'Camperas de abrigo térmicas (lote)', 'ESTADO_USO'),
                                                                   (3, 3, 'Sillas y pupitres escolares reforzados', 'NORMAL'),
                                                                   (4, 4, 'Cajas de botiquines y gasas estériles', 'PERECEDERO'),
                                                                   (5, 5, 'Kits de higiene y cuidado personal', 'NORMAL')
    ON DUPLICATE KEY UPDATE descripcion = VALUES(descripcion), Subcategoria_ID = VALUES(Subcategoria_ID), tipo_bien = VALUES(tipo_bien);

-- 4. Donantes (Impacta en métrica: donantesActivosCount)
INSERT INTO Donante (id, nombreorazon_social, documentoOCuil, tipo_donante, fecha_registro, fecha_nacimiento, genero, direccion, tipo_juridico, rubro) VALUES
                                                                                                                                                           (1, 'Molinos Río de la Plata S.A.', 30500123456, 'JURIDICO', CURDATE(), NULL, NULL, 'Av. Paseo Colón 746, CABA', 'EMPRESA', 'Alimenticio'),
                                                                                                                                                           (2, 'Textil San Martín SRL', 30708912345, 'JURIDICO', CURDATE(), NULL, NULL, 'San Martín 1420, CABA', 'EMPRESA', 'Textil'),
                                                                                                                                                           (3, 'Carlos Alberto Pérez', 20283456789, 'HUMANO', CURDATE(), '1982-05-14', 'M', 'Av. Rivadavia 4520, CABA', NULL, NULL),
                                                                                                                                                           (4, 'Farmacéutica Belgrano', 30651239874, 'JURIDICO', CURDATE(), NULL, NULL, 'Av. Cabildo 2230, CABA', 'EMPRESA', 'Salud'),
                                                                                                                                                           (5, 'María Laura Gómez', 27329876541, 'HUMANO', CURDATE(), '1990-11-23', 'F', 'Calle 12 N° 450, La Plata', NULL, NULL)
    ON DUPLICATE KEY UPDATE nombreorazon_social = VALUES(nombreorazon_social);

-- 5. Entidades Beneficiarias (Impacta en métrica: entidadesCount)
INSERT INTO Entidad_Beneficiaria (id, razon_social, direccion, telefono) VALUES
                                                                             (1, 'Comedor Infantil Escobar Sonrisas', 'Calle Los Jazmines 340, Belén de Escobar', '011-4792-1234'),
                                                                             (2, 'Hogar de Niños San Martín', 'Av. San Martín 1820, San Martín', '011-4755-5678'),
                                                                             (3, 'Escuela Rural N°10 La Esperanza', 'Ruta 8 Km 65, Exaltación de la Cruz', '02323-491200'),
                                                                             (4, 'Centro Comunitario Esperanza Barrial', 'Av. Perón 3200, La Matanza', '011-4696-8800')
    ON DUPLICATE KEY UPDATE razon_social = VALUES(razon_social);

-- 6. Donaciones (Impacta en métrica: donacionesEsteMesCount)
INSERT INTO Donacion (id, Donante_ID, fecha_registro, descripcion) VALUES
                                                                       (1, 1, CURDATE(), 'Donación de alimentos para comedores comunitarios'),
                                                                       (2, 2, CURDATE(), 'Donación de ropa de abrigo para campaña de invierno'),
                                                                       (3, 3, CURDATE(), 'Donación de mobiliario para escuelas rurales'),
                                                                       (4, 4, CURDATE(), 'Donación de insumos médicos de primeros auxilios'),
                                                                       (5, 5, CURDATE(), 'Donación de artículos de higiene personal')
    ON DUPLICATE KEY UPDATE fecha_registro = VALUES(fecha_registro);

-- 7. Items de Donación (Contiene Bien_ID, cantidad y path_foto)
INSERT INTO Item_Donacion (id, Bien_ID, cantidad, usado, fecha_vencimiento, path_foto, Donacion_ID) VALUES
                                                                                                        (1, 1, 120.0, 0, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '/img/donaciones/fideos.jpg', 1),
                                                                                                        (2, 2, 80.0, 1, NULL, '/img/donaciones/camperas.jpg', 2),
                                                                                                        (3, 3, 45.0, 0, NULL, '/img/donaciones/sillas.jpg', 3),
                                                                                                        (4, 4, 30.0, 0, DATE_ADD(CURDATE(), INTERVAL 2 YEAR), '/img/donaciones/botiquines.jpg', 4),
                                                                                                        (5, 5, 25.0, 0, NULL, '/img/donaciones/higiene.jpg', 5)
    ON DUPLICATE KEY UPDATE cantidad = VALUES(cantidad), path_foto = VALUES(path_foto);

-- 8. Donaciones Segmentadas (Impacta en métrica: donacionesEntregadas y en Cards Destacadas)
INSERT INTO Donacion_Segmentada (id, Donacion_ID, Subcategoria_ID, Donante_ID, estado_actual, unidad, cantidad, fecha_registro) VALUES
                                                                                                                                    (1, 1, 1, 1, 'ENTREGADA', 'UNIDADES', 120.0, CURDATE()),
                                                                                                                                    (2, 2, 2, 2, 'ENTREGADA', 'UNIDADES', 80.0, CURDATE()),
                                                                                                                                    (3, 3, 3, 3, 'ENTREGADA', 'UNIDADES', 45.0, CURDATE()),
                                                                                                                                    (4, 4, 4, 4, 'ENTREGADA', 'UNIDADES', 30.0, CURDATE()),
                                                                                                                                    (5, 5, 5, 5, 'ENTREGADA', 'UNIDADES', 25.0, CURDATE())
    ON DUPLICATE KEY UPDATE estado_actual = VALUES(estado_actual), cantidad = VALUES(cantidad), fecha_registro = VALUES(fecha_registro);

-- 9. Relación DonacionSegmentada - ItemDonacion
INSERT INTO Donacion_Segmentada_Item_Donacion (Donacion_Segmentada_ID, Item_Donacion_ID) VALUES
                                                                                             (1, 1),
                                                                                             (2, 2),
                                                                                             (3, 3),
                                                                                             (4, 4),
                                                                                             (5, 5)
    ON DUPLICATE KEY UPDATE Item_Donacion_ID = VALUES(Item_Donacion_ID);

-- 10. Trazabilidad de Estados
INSERT INTO Estado_Donacion_Segmentada (id, estado, timestamp, descripcion, Donacion_Segmentada_ID) VALUES
                                                                                                        (1, 'ENTREGADA', NOW(), 'Donación entregada a la entidad beneficiaria', 1),
                                                                                                        (2, 'ENTREGADA', NOW(), 'Donación entregada a la entidad beneficiaria', 2),
                                                                                                        (3, 'ENTREGADA', NOW(), 'Donación entregada a la entidad beneficiaria', 3),
                                                                                                        (4, 'ENTREGADA', NOW(), 'Donación entregada a la entidad beneficiaria', 4),
                                                                                                        (5, 'ENTREGADA', NOW(), 'Donación entregada a la entidad beneficiaria', 5)
    ON DUPLICATE KEY UPDATE estado = VALUES(estado);

-- Reactivar revisión de FKs
SET FOREIGN_KEY_CHECKS = 1;
