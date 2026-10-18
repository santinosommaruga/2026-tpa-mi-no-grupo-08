INSERT IGNORE INTO template_notificacion (tipo, cuerpo) VALUES
('BIENVENIDA', 'Hola {destinatario}, bienvenido/a a DonaTrack. Gracias por sumarte a nuestra comunidad.'),
('DONACION_RECIBIDA', 'Hola {destinatario}, tu donación fue recibida exitosamente. {mensaje}'),
('MISION_COMPLETADA', 'Hola {destinatario}, completaste una misión. {mensaje}'),
('RECORDATORIO', 'Hola {destinatario}, te recordamos que {mensaje}'),
('GENERICO', 'Hola {destinatario}, {mensaje}');