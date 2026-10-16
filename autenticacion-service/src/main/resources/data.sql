-- ============================================================
-- DonaTrack · Autenticacion Service · Datos de prueba
-- ============================================================

-- 1. Permisos
INSERT IGNORE INTO permisos (id, nombre, descripcion) VALUES
(1,  'CREAR_DONACION',               'Permite crear una nueva donación'),
(2,  'MODIFICAR_DONACION',           'Permite modificar una donación existente'),
(3,  'ELIMINAR_DONACION',            'Permite eliminar una donación'),
(4,  'CREAR_DONANTE',                'Permite registrar un nuevo donante'),
(5,  'MODIFICAR_DONANTE',            'Permite modificar un donante'),
(6,  'ELIMINAR_DONANTE',             'Permite eliminar un donante'),
(7,  'CREAR_CATEGORIA',              'Permite crear una categoría'),
(8,  'MODIFICAR_CATEGORIA',          'Permite modificar una categoría'),
(9,  'ELIMINAR_CATEGORIA',           'Permite eliminar una categoría'),
(10, 'CREAR_SUBCATEGORIA',           'Permite crear una subcategoría'),
(11, 'MODIFICAR_SUBCATEGORIA',       'Permite modificar una subcategoría'),
(12, 'ELIMINAR_SUBCATEGORIA',        'Permite eliminar una subcategoría'),
(13, 'CREAR_BIEN',                   'Permite crear un bien material'),
(14, 'MODIFICAR_BIEN',               'Permite modificar un bien material'),
(15, 'ELIMINAR_BIEN',                'Permite eliminar un bien material'),
(16, 'CREAR_NECESIDAD',              'Permite registrar una necesidad'),
(17, 'MODIFICAR_NECESIDAD',          'Permite modificar una necesidad'),
(18, 'ELIMINAR_NECESIDAD',           'Permite eliminar una necesidad'),
(19, 'CREAR_SOLICITUD',              'Permite crear una solicitud'),
(20, 'MODIFICAR_SOLICITUD',          'Permite modificar una solicitud'),
(21, 'ELIMINAR_SOLICITUD',           'Permite eliminar una solicitud'),
(22, 'CREAR_CAMION',                 'Permite registrar un camión de transporte'),
(23, 'MODIFICAR_CAMION',             'Permite modificar un camión'),
(24, 'ELIMINAR_CAMION',              'Permite eliminar un camión'),
(25, 'INICIAR_RUTA',                 'Permite iniciar una ruta de distribución'),
(26, 'IMPORTAR_DONANTES',            'Permite importar donantes masivamente'),
(27, 'ACTUALIZAR_ESTADO_DONACION',   'Permite actualizar el estado de una donación'),
(28, 'ACTUALIZAR_ESTADO_NECESIDAD',  'Permite actualizar el estado de una necesidad'),
(29, 'ACTUALIZAR_ESTADO_SOLICITUD',  'Permite actualizar el estado de una solicitud'),
(30, 'CONFIRMAR_ASIGNACION_DONACIONES', 'Permite confirmar la asignación de donaciones');

-- 2. Roles
INSERT IGNORE INTO roles (id, nombre) VALUES
(1, 'ADMIN'),
(2, 'DONANTE'),
(3, 'ENTIDAD');

-- 3. Permisos por rol
-- ADMIN: todos los permisos
INSERT IGNORE INTO rol_permisos (rol_id, permiso_id) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),(1,10),
(1,11),(1,12),(1,13),(1,14),(1,15),(1,16),(1,17),(1,18),(1,19),(1,20),
(1,21),(1,22),(1,23),(1,24),(1,25),(1,26),(1,27),(1,28),(1,29),(1,30);

-- DONANTE: crear/modificar donaciones y su propio perfil
INSERT IGNORE INTO rol_permisos (rol_id, permiso_id) VALUES
(2,1),(2,2),(2,4),(2,5),(2,26),(2,27);

-- ENTIDAD: crear/modificar solicitudes y necesidades
INSERT IGNORE INTO rol_permisos (rol_id, permiso_id) VALUES
(3,16),(3,17),(3,19),(3,20),(3,28),(3,29);

-- 4. Usuarios de prueba (contraseña: admin123 para todos)
-- Admin general (sin donante ni entidad vinculada)
INSERT IGNORE INTO usuarios (id, nombre, nombre_de_usuario, contrasenia, rol_id, donante_id, entidad_id)
VALUES (1, 'Administrador General', 'admin', '$2a$10$Z0qtqQawyHell0czfTraAec.1od6PtoDNhGWcK9iefxBjJPK1wJo2', 1, NULL, NULL);

-- Usuario donante vinculado a Molinos Río de la Plata (donante_id=1 en donaciones-service)
INSERT IGNORE INTO usuarios (id, nombre, nombre_de_usuario, contrasenia, rol_id, donante_id, entidad_id)
VALUES (2, 'Molinos Río de la Plata', 'donante1', '$2a$10$Z0qtqQawyHell0czfTraAec.1od6PtoDNhGWcK9iefxBjJPK1wJo2', 2, 1, NULL);

-- Usuario entidad vinculado a Comedor Escobar Sonrisas (entidad_id=1 en donaciones-service)
INSERT IGNORE INTO usuarios (id, nombre, nombre_de_usuario, contrasenia, rol_id, donante_id, entidad_id)
VALUES (3, 'Comedor Escobar Sonrisas', 'entidad1', '$2a$10$Z0qtqQawyHell0czfTraAec.1od6PtoDNhGWcK9iefxBjJPK1wJo2', 3, NULL, 1);