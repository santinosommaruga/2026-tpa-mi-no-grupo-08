#!/usr/bin/env bash
# ============================================================
# DonaTrack · Datos de demo del flujo 8 (incentivos), el flujo de error 3 y la parte III (resiliencia)
# Pensado para la VM compartida: crea SUS PROPIOS datos y solo borra lo que creó él mismo.
#
# Uso (en la VM, desde la raíz del repo, con el compose levantado):
#   CHOFER_MAIL=<mail de tu cuenta de chofer> bash scripts/demo-flujo8-vm.sh
#
# Variables opcionales:
#   FRONT_URL       dirección del front que se anota en el archivo de usuarios (por defecto http://localhost:8081)
#   TAG             sufijo de los mails y de las rutas que crea (por defecto flujo8)
#   PATENTE         patente del camión a crear si tu chofer todavía no tiene uno (por defecto DT008AA)
#   FECHA_RUTA      día de la ruta planificada, AAAA-MM-DD (por defecto hoy)
#
# Se puede correr las veces que haga falta: cada vez borra lo que creó la vez anterior y lo vuelve a crear.
# OJO: si se reinicia donaciones-service, su data.sql borra la base: hay que volver a correrlo.
#
# Qué crea:
#   - donaciones:    una entidad beneficiaria con representante y 6 donantes. Cada donante tiene unas camperas
#                    asignadas a la entidad y kits de higiene entregados en meses anteriores. La primera
#                    (Valentina) tiene además unos kits asignados para el flujo de error 3.
#   - autenticación: un usuario por donante y otro para la entidad
#   - incentivos:    cada donante como Colaborador con «Hábil Donador I» completada el mes pasado y
#                    «Completitud I» por la mitad: se completa (y n8n publica) cuando la entidad confirma
#                    sus camperas. Son 6 intentos independientes. También 3 donantes para el ranking.
#   - logística:     todas las entregas en una ruta PLANIFICADA del camión de tu chofer
#   - el archivo demo-flujo8-usuarios.txt con los usuarios, la clave y el modo de uso (no se sube al repo)
# No manda mails ni publica en redes al cargar: lo de incentivos se hace por SQL.
# ============================================================
set -euo pipefail
cd "$(dirname "$0")/.."

: "${CHOFER_MAIL:?Falta CHOFER_MAIL: el mail de tu cuenta de chofer en la VM}"
TAG="${TAG:-flujo8}"
PATENTE_NUEVA="${PATENTE:-DT008AA}"
FECHA_RUTA="${FECHA_RUTA:-$(date +%Y-%m-%d)}"
FRONT_URL="${FRONT_URL:-http://localhost:8081}"
MYSQL_PWD_ROOT="${MYSQL_ROOT_PASSWORD:-1234}"
ARCHIVO_USUARIOS="demo-$TAG-usuarios.txt"

AUTH=http://localhost:8082
LOGISTICA=http://localhost:8083/logisticas-service
INCENTIVOS=http://localhost:8084/incentivos-service

# Identidad de los datos de este script (así los encuentra para borrarlos en la próxima corrida).
# Donantes: nombre|usuario del mail|documento|género. La primera es la principal (tiene historial de 5 meses y los kits).
DONANTES=(
  "Valentina Ríos|valentina|27408080808|F"
  "Martín Acosta|martin|20408080811|M"
  "Camila Herrera|camila|27408080812|F"
  "Diego Morales|diego|20408080813|M"
  "Sofía Benítez|sofia|27408080814|F"
  "Tomás Quiroga|tomas|20408080815|M"
)
DOCUMENTOS=$(for d in "${DONANTES[@]}"; do IFS='|' read -r _ _ doc _ <<<"$d"; printf '%s,' "$doc"; done); DOCUMENTOS=${DOCUMENTOS%,}
ENTIDAD_NOMBRE="Merendero Los Girasoles"
ENTIDAD_MAIL="entidad.$TAG@example.com"
ENTIDAD_DIRECCION="Av. Directorio 4250, CABA"
ENTIDAD_LAT=-34.6355
ENTIDAD_LON=-58.4720
RANKING_IDS=(880001 880002 880003)

paso() { echo; echo "==> $*"; }
mysql_q() { docker exec -i donatrack-mysql mysql -uroot -p"$MYSQL_PWD_ROOT" --default-character-set=utf8mb4 -N "$@" 2>/dev/null; }
mongo_q() { docker exec -i donatrack-mongo mongosh --quiet logisticas --eval "$1"; }
post_json() { # url body -> imprime el código HTTP
  printf '%s' "$2" | curl -s -o /dev/null -w '%{http_code}' -X POST -H 'Content-Type: application/json; charset=utf-8' --data-binary @- "$1"
}
mail_de() { echo "$1.$TAG@example.com"; }

# ---------- 0. Servicios arriba ----------
paso "Chequeando que los servicios respondan"
for p in 8080 8082 8083 8084 8085; do
  c=$(curl -s -o /dev/null -w '%{http_code}' --max-time 5 "http://localhost:$p/actuator/health" || true)
  [ "$c" = "200" ] || { echo "El servicio del puerto $p no responde ($c). Levantá el compose: docker compose up -d"; exit 1; }
done
echo "ok"

# ---------- 1. Clave de los usuarios ----------
paso "Clave de los usuarios de la demo"
touch .env
DEMO_PASSWORD=$(grep -E '^DEMO_PASSWORD=' .env | tail -1 | cut -d= -f2- | tr -d '\r' || true)
if [ -z "$DEMO_PASSWORD" ]; then
  DEMO_PASSWORD="Demo-$(set +o pipefail; head -c 48 /dev/urandom | base64 | LC_ALL=C tr -dc a-zA-Z0-9 | cut -c1-10)"
  printf '\n# Clave de los usuarios demo (scripts/demo-flujo8-vm.sh)\nDEMO_PASSWORD=%s\n' "$DEMO_PASSWORD" >> .env
  echo "Se generó una clave nueva y quedó en .env (DEMO_PASSWORD)"
else
  echo "Se usa DEMO_PASSWORD del .env"
fi

# ---------- 2. Chofer y camión ----------
paso "Chofer $CHOFER_MAIL y su camión"
CHOFER=$(mysql_q donatrack_auth -e "SELECT repartidor_id FROM usuarios WHERE mail = '$CHOFER_MAIL' LIMIT 1" | tr -d '\r')
if [ -z "$CHOFER" ] || [ "$CHOFER" = "NULL" ]; then
  echo "No encontré un usuario chofer con el mail $CHOFER_MAIL (o no tiene id de repartidor)."; exit 1
fi
PATENTE=$(mongo_q "const c = db.camion.findOne({idChofer: NumberLong('$CHOFER')}); print(c ? c.patente : '')" | tr -d '\r')
if [ -z "$PATENTE" ]; then
  c=$(post_json "$LOGISTICA/camiones" "{\"patente\":\"$PATENTE_NUEVA\",\"capacidadVolumen\":12,\"altura\":2.6,\"capacidadCarga\":3500,\"idChofer\":$CHOFER}")
  PATENTE="$PATENTE_NUEVA"
  echo "  el chofer $CHOFER no tenía camión: se creó el $PATENTE (HTTP $c)"
else
  echo "  chofer $CHOFER con el camión $PATENTE"
fi

# ---------- 3. Limpieza de la corrida anterior ----------
paso "Borrando lo que creó la corrida anterior (solo los datos de este script)"
DONS_VIEJOS=$(mysql_q donatrack -e "SELECT IFNULL(GROUP_CONCAT(id), '') FROM donante WHERE documento_o_cuil IN ($DOCUMENTOS)" | tr -d '\r')
SEGS_VIEJOS=$(mysql_q donatrack -e "SELECT IFNULL(GROUP_CONCAT(id), '') FROM donacion_segmentada WHERE donante_id IN (${DONS_VIEJOS:-0})" | tr -d '\r')
if [ -n "$SEGS_VIEJOS" ]; then
  mongo_q "db.entrega.deleteMany({'donacion._id': {\$in: [$SEGS_VIEJOS].map(n => NumberLong(String(n)))}})" >/dev/null
fi
mongo_q "db.ruta.deleteMany({idPlanificacion: /^demo-$TAG-/})" >/dev/null
mysql_q donatrack <<SQL
SET FOREIGN_KEY_CHECKS = 0;
SET @ent = (SELECT id FROM entidad_beneficiaria WHERE razon_social = '$ENTIDAD_NOMBRE' LIMIT 1);
CREATE TEMPORARY TABLE dons_viejos AS SELECT id FROM donante WHERE documento_o_cuil IN ($DOCUMENTOS);
CREATE TEMPORARY TABLE segs_viejos AS SELECT id FROM donacion_segmentada WHERE donante_id IN (SELECT id FROM dons_viejos);
CREATE TEMPORARY TABLE necs_viejas AS
  SELECT n.id FROM necesidad n JOIN solicitud s ON s.id = n.solicitud_id WHERE s.entidad_beneficiaria_id = @ent;
DELETE FROM estado_entrega_fotos WHERE estado_entrega_id IN
  (SELECT id FROM estado_entrega_donacion_segmentada WHERE donacion_segmentada_id IN (SELECT id FROM segs_viejos));
DELETE FROM estado_entrega_donacion_segmentada WHERE donacion_segmentada_id IN (SELECT id FROM segs_viejos);
DELETE FROM estado_donacion_segmentada WHERE donacion_segmentada_id IN (SELECT id FROM segs_viejos);
DELETE FROM propuesta_asignacion
 WHERE donacion_segmentada_id IN (SELECT id FROM segs_viejos) OR necesidad_id IN (SELECT id FROM necs_viejas);
DELETE FROM donacion_segmentada_item_donacion WHERE donacion_segmentada_id IN (SELECT id FROM segs_viejos);
DELETE FROM donacion_segmentada WHERE id IN (SELECT id FROM segs_viejos);
DELETE FROM item_donacion WHERE donacion_id IN (SELECT id FROM donacion WHERE donante_id IN (SELECT id FROM dons_viejos));
DELETE FROM donacion WHERE donante_id IN (SELECT id FROM dons_viejos);
DELETE FROM contacto
 WHERE donante_id IN (SELECT id FROM dons_viejos)
    OR representante_id IN (SELECT id FROM representante WHERE entidad_beneficiaria_id = @ent);
DELETE FROM representante WHERE entidad_beneficiaria_id = @ent OR donante_id IN (SELECT id FROM dons_viejos);
DELETE FROM estado_necesidad WHERE necesidad_id IN (SELECT id FROM necs_viejas);
DELETE FROM necesidad WHERE id IN (SELECT id FROM necs_viejas);
DELETE FROM estado_solicitud WHERE solicitud_id IN (SELECT id FROM solicitud WHERE entidad_beneficiaria_id = @ent);
DELETE FROM solicitud WHERE entidad_beneficiaria_id = @ent;
DELETE FROM entidad_beneficiaria WHERE id = @ent;
DELETE FROM donante WHERE id IN (SELECT id FROM dons_viejos);
SET FOREIGN_KEY_CHECKS = 1;
SQL
mails_auth="'$ENTIDAD_MAIL'"
for d in "${DONANTES[@]}"; do IFS='|' read -r _ usuario _ <<<"$d"; mails_auth="$mails_auth,'$(mail_de "$usuario")'"; done
mysql_q donatrack_auth -e "DELETE FROM usuarios WHERE mail IN ($mails_auth)"
viejos_incentivos="${DONS_VIEJOS:-0},$(IFS=,; echo "${RANKING_IDS[*]}")"
viejos_incentivos=${viejos_incentivos#,}
mysql_q incentivos <<SQL
SET FOREIGN_KEY_CHECKS = 0;
DELETE m FROM mision m JOIN categoria c ON c.id = m.categoria_id WHERE c.donante_id IN ($viejos_incentivos);
DELETE FROM categoria WHERE donante_id IN ($viejos_incentivos);
DELETE i FROM item_donacion i JOIN donacion d ON d.id = i.donacion_id WHERE d.donante_id IN ($viejos_incentivos);
DELETE FROM donacion WHERE donante_id IN ($viejos_incentivos);
DELETE FROM entrega_recibida WHERE id_donante IN ($viejos_incentivos);
DELETE FROM ranking_mensual WHERE donante_id IN ($viejos_incentivos);
DELETE FROM donante WHERE id IN ($viejos_incentivos);
SET FOREIGN_KEY_CHECKS = 1;
SQL
echo "ok${DONS_VIEJOS:+ (donantes anteriores: $DONS_VIEJOS)}"

# ---------- 4. Donaciones ----------
paso "Donaciones: entidad «$ENTIDAD_NOMBRE», ${#DONANTES[@]} donantes y sus donaciones"
# donacion <variable> <bien> <subcategoría> <cantidad> <peso> <estado> <meses atrás> <descripción> <foto>
donacion() {
  cat <<SQL
INSERT INTO donacion (donante_id, fecha_registro, descripcion) VALUES (@don, CURDATE() - INTERVAL $7 MONTH, '$8');
SET @d = LAST_INSERT_ID();
INSERT INTO item_donacion (bien_id, cantidad, usado, fecha_vencimiento, path_foto, donacion_id) VALUES ($2, $4, 0, NULL, $9, @d);
SET @i = LAST_INSERT_ID();
INSERT INTO donacion_segmentada (donacion_id, subcategoria_id, donante_id, estado_actual, unidad, cantidad, peso, alto_m, ancho_m, profundidad_m, fecha_registro)
VALUES (@d, $3, @don, '$6', 'UNIDADES', $4, $5, 0.5, 0.4, 0.4, CURDATE() - INTERVAL $7 MONTH);
SET @$1 = LAST_INSERT_ID();
INSERT INTO donacion_segmentada_item_donacion (donacion_segmentada_id, item_donacion_id) VALUES (@$1, @i);
SQL
}
# entregada <variable> <meses atrás>: estados EN_DEPOSITO -> ASIGNADA -> ENTREGADA y propuesta confirmada
entregada() {
  cat <<SQL
INSERT INTO estado_donacion_segmentada (estado, timestamp, descripcion, donacion_segmentada_id) VALUES
  ('EN_DEPOSITO', CURDATE() - INTERVAL $2 MONTH + INTERVAL 1 DAY, 'Donación recibida en el depósito', @$1),
  ('ASIGNADA', CURDATE() - INTERVAL $2 MONTH + INTERVAL 3 DAY, 'Asignada a $ENTIDAD_NOMBRE', @$1),
  ('ENTREGADA', CURDATE() - INTERVAL $2 MONTH + INTERVAL 6 DAY, 'Entregada a $ENTIDAD_NOMBRE', @$1);
INSERT INTO propuesta_asignacion (asignada, coincide_con_todos, fecha_creacion, nombre_algoritmo, score, vigente, donacion_segmentada_id, necesidad_id)
VALUES (1, 1, CURDATE() - INTERVAL $2 MONTH + INTERVAL 3 DAY, 'MATCHMAKING', 1, 0, @$1, @nec_historial);
SQL
}
# asignada <variable> <necesidad>: estados EN_DEPOSITO -> ASIGNADA y propuesta confirmada a la necesidad abierta
asignada() {
  cat <<SQL
INSERT INTO estado_donacion_segmentada (estado, timestamp, descripcion, donacion_segmentada_id) VALUES
  ('EN_DEPOSITO', NOW() - INTERVAL 2 DAY, 'Donación recibida en el depósito', @$1),
  ('ASIGNADA', NOW() - INTERVAL 1 DAY, 'Asignada a $ENTIDAD_NOMBRE', @$1);
INSERT INTO propuesta_asignacion (asignada, coincide_con_todos, fecha_creacion, nombre_algoritmo, score, vigente, donacion_segmentada_id, necesidad_id)
VALUES (1, 1, CURDATE() - INTERVAL 1 DAY, 'MATCHMAKING', 1, 0, @$1, @$2);
SQL
}
salida=$({
  cat <<SQL
INSERT INTO entidad_beneficiaria (razon_social, direccion, telefono, latitud, longitud)
VALUES ('$ENTIDAD_NOMBRE', '$ENTIDAD_DIRECCION', '011-4600-1234', $ENTIDAD_LAT, $ENTIDAD_LON);
SET @ent = LAST_INSERT_ID();
INSERT INTO representante (nombre, donante_id, entidad_beneficiaria_id) VALUES ('Representante de $ENTIDAD_NOMBRE', NULL, @ent);
INSERT INTO contacto (contacto, tipo_contacto_enum, preferido, donante_id, representante_id) VALUES ('$ENTIDAD_MAIL', 'MAIL', 1, NULL, LAST_INSERT_ID());

-- Necesidades: una ya cubierta (historial) y dos abiertas, que cubren las donaciones de la demo
INSERT INTO solicitud (fecha_registro, entidad_beneficiaria_id, tipo_solicitud, tipo_estado_solicitud, tipo_plazo_solicitud)
VALUES (CURDATE() - INTERVAL 6 MONTH, @ent, 'RECURRENTE', 'ENTREGADA', 'MENSUAL');
INSERT INTO necesidad (descripcion, cantidad, cantidad_cubierta, unidad, estado_actual, fecha_registro, fecha_inicio_periodo, subcategoria_id, solicitud_id)
VALUES ('Kits de higiene para las familias del merendero', 186, 186, 'UNIDADES', 'CUBIERTA', CURDATE() - INTERVAL 6 MONTH, NULL, 5, LAST_INSERT_ID());
SET @nec_historial = LAST_INSERT_ID();
INSERT INTO solicitud (fecha_registro, entidad_beneficiaria_id, tipo_solicitud, tipo_estado_solicitud, tipo_plazo_solicitud)
VALUES (CURDATE() - INTERVAL 3 DAY, @ent, 'RECURRENTE', 'PENDIENTE', 'MENSUAL');
SET @sol = LAST_INSERT_ID();
INSERT INTO necesidad (descripcion, cantidad, cantidad_cubierta, unidad, estado_actual, fecha_registro, fecha_inicio_periodo, subcategoria_id, solicitud_id)
VALUES ('Camperas de abrigo para el invierno', $(( ${#DONANTES[@]} * 12 )), 0, 'UNIDADES', 'NO_CUBIERTA', CURDATE() - INTERVAL 3 DAY, CURDATE(), 2, @sol);
SET @nec_camperas = LAST_INSERT_ID();
INSERT INTO necesidad (descripcion, cantidad, cantidad_cubierta, unidad, estado_actual, fecha_registro, fecha_inicio_periodo, subcategoria_id, solicitud_id)
VALUES ('Kits de higiene para el mes', 40, 0, 'UNIDADES', 'NO_CUBIERTA', CURDATE() - INTERVAL 3 DAY, CURDATE(), 5, @sol);
SET @nec_kits = LAST_INSERT_ID();
SET @kits = 0, @h5 = 0, @h4 = 0, @h3 = 0, @h2 = 0;
SQL
  k=0
  for d in "${DONANTES[@]}"; do
    IFS='|' read -r nombre usuario doc genero <<<"$d"
    cat <<SQL
INSERT INTO donante (nombre_o_razon_social, documento_o_cuil, tipo_donante, fecha_registro, fecha_nacimiento, genero, direccion)
VALUES ('$nombre', $doc, 'HUMANO', CURDATE() - INTERVAL 6 MONTH, '1994-03-18', '$genero', 'Av. Rivadavia 6100, CABA');
SET @don = LAST_INSERT_ID();
INSERT INTO contacto (contacto, tipo_contacto_enum, preferido, donante_id, representante_id) VALUES ('$(mail_de "$usuario")', 'MAIL', 1, @don, NULL);
SQL
    if [ $k -eq 0 ]; then
      # La principal: una entrega de kits por mes en los 5 meses anteriores y unos kits asignados (error 3)
      donacion h5 5 5 8 4.0 ENTREGADA 5 'Kits de higiene para el merendero' NULL;  entregada h5 5
      donacion h4 5 5 10 5.0 ENTREGADA 4 'Kits de higiene para el merendero' NULL; entregada h4 4
      donacion h3 5 5 6 3.0 ENTREGADA 3 'Kits de higiene para el merendero' NULL;  entregada h3 3
      donacion h2 5 5 12 6.0 ENTREGADA 2 'Kits de higiene para el merendero' NULL; entregada h2 2
    fi
    # Todas: 25 kits entregados el mes pasado («Hábil Donador I») y camperas asignadas (completan «Completitud I»)
    donacion h1 5 5 25 12.0 ENTREGADA 1 'Kits de higiene para el merendero' NULL; entregada h1 1
    donacion camperas 2 2 12 9.0 ASIGNADA 0 'Camperas de abrigo para el merendero' "'/img/donaciones/camperas.jpg'"
    asignada camperas nec_camperas
    if [ $k -eq 0 ]; then
      donacion kits 5 5 10 8.0 ASIGNADA 0 'Kits de higiene para el merendero' "'/img/donaciones/higiene.jpg'"
      asignada kits nec_kits
    fi
    # Una línea por donante: índice, entidad, donante, camperas, kits y el historial (id:meses atrás)
    echo "SELECT CONCAT_WS(' ', $k, @ent, @don, @camperas, IF($k = 0, @kits, 0),
           CONCAT(@h1, ':1'), IF($k = 0, CONCAT(@h2, ':2 ', @h3, ':3 ', @h4, ':4 ', @h5, ':5'), ''));"
    k=$((k+1))
  done
} | mysql_q donatrack | tr -d '\r')
[ "$(printf '%s\n' "$salida" | grep -c .)" = "${#DONANTES[@]}" ] || { echo "No se pudieron cargar las donaciones (respuesta: $salida)"; exit 1; }
declare -a DON_ID CAMPERAS HISTORIAL
SEG_KITS=0
while read -r k ent don camp kits hist; do
  ENTIDAD=$ent; DON_ID[$k]=$don; CAMPERAS[$k]=$camp; HISTORIAL[$k]=$hist
  [ "$kits" != "0" ] && SEG_KITS=$kits
done <<<"$salida"
for k in "${!DONANTES[@]}"; do
  IFS='|' read -r nombre _ _ <<<"${DONANTES[$k]}"
  echo "  $nombre: donante ${DON_ID[$k]}, camperas ${CAMPERAS[$k]}"
done
echo "  entidad $ENTIDAD; kits para el error 3: $SEG_KITS"

# ---------- 5. Autenticación ----------
paso "Autenticación: usuarios de los donantes y de la entidad"
registrar() { # mail nombre rol campoId valorId
  local body
  body=$(printf '{"mail":"%s","password":"%s","nombre":"%s","rol":"%s","%s":%s}' "$1" "$DEMO_PASSWORD" "$2" "$3" "$4" "$5")
  echo "  $1 ($3): HTTP $(post_json "$AUTH/api/auth/registrar" "$body")"
}
registrar "$ENTIDAD_MAIL" "$ENTIDAD_NOMBRE" ENTIDAD idEntidadBeneficiaria "$ENTIDAD"
for k in "${!DONANTES[@]}"; do
  IFS='|' read -r nombre usuario _ <<<"${DONANTES[$k]}"
  registrar "$(mail_de "$usuario")" "$nombre" DONANTE idDonante "${DON_ID[$k]}"
done

# ---------- 6. Incentivos ----------
paso "Incentivos: cada donante como Colaborador, a una entrega de completar «Completitud I»"
for k in "${!DONANTES[@]}"; do
  IFS='|' read -r nombre usuario _ <<<"${DONANTES[$k]}"
  don=${DON_ID[$k]}
  c=$(post_json "$INCENTIVOS/donantes" "{\"id\":$don,\"nombreUsuario\":\"$nombre\",\"contacto\":\"$(mail_de "$usuario")\",\"medioNotificacion\":\"EMAIL\"}")
  recibidas=""
  for h in ${HISTORIAL[$k]}; do
    recibidas="$recibidas${recibidas:+,}(${h%%:*}, CURDATE() - INTERVAL ${h##*:} MONTH + INTERVAL 6 DAY, $don, $ENTIDAD)"
  done
  mysql_q incentivos <<SQL
SET @mes_pasado = DATE_FORMAT(CURDATE() - INTERVAL 1 MONTH, '%Y-%m-01');
UPDATE mision m JOIN categoria c ON c.id = m.categoria_id
   SET m.estado = 'COMPLETADA', m.progreso = 100,
       m.fecha_iniciada = @mes_pasado + INTERVAL 10 DAY, m.fecha_completada = @mes_pasado + INTERVAL 19 DAY
 WHERE c.donante_id = $don AND c.tipo_categoria = 'COLABORADOR' AND m.tipo = 'HABIL_DONADOR';
UPDATE mision m JOIN categoria c ON c.id = m.categoria_id
   SET m.estado = 'EN_CURSO', m.progreso = 50, m.fecha_iniciada = @mes_pasado + INTERVAL 19 DAY
 WHERE c.donante_id = $don AND c.tipo_categoria = 'COLABORADOR' AND m.tipo = 'COMPLETITUD';
UPDATE categoria SET fecha_inicio = @mes_pasado + INTERVAL 10 DAY
 WHERE donante_id = $don AND estado_categoria = 'ACTUAL';

-- Copia local de sus donaciones (la que arma incentivos al recibir eventos), para el gráfico de impacto
INSERT INTO donacion (id, estado, fecha, donante_id)
SELECT s.id, s.estado_actual, s.fecha_registro, s.donante_id FROM donatrack.donacion_segmentada s WHERE s.donante_id = $don
ON DUPLICATE KEY UPDATE estado = VALUES(estado), fecha = VALUES(fecha), donante_id = VALUES(donante_id);
INSERT INTO item_donacion (id, cantidad, unidad, bien_id, donacion_id)
SELECT s.id, FLOOR(s.cantidad), 'UNIDAD', i.bien_id, s.id FROM donatrack.donacion_segmentada s
  JOIN donatrack.donacion_segmentada_item_donacion l ON l.donacion_segmentada_id = s.id
  JOIN donatrack.item_donacion i ON i.id = l.item_donacion_id
 WHERE s.donante_id = $don AND i.bien_id IN (SELECT id FROM bien)
ON DUPLICATE KEY UPDATE cantidad = VALUES(cantidad), bien_id = VALUES(bien_id), donacion_id = VALUES(donacion_id);

-- Entregas que llegaron a destino en los meses anteriores
INSERT INTO entrega_recibida (id_donacion, fecha, id_donante, id_entidad_beneficiaria) VALUES $recibidas;
SQL
  m=$(curl -s "$INCENTIVOS/donantes/$don/mision-actual" | grep -oE '"tipoMision":"[^"]+"|"progreso":[0-9]+' | cut -d: -f2 | tr -d '"' | paste -sd' ' -)
  echo "  $nombre: alta HTTP $c, misión actual: $m %"
done

paso "Ranking: 3 donantes más en el programa y rankings de los 3 meses anteriores"
# Solo existen en incentivos. Misiones completadas por mes (mes -3 = hace tres meses, 0 = el mes en curso):
#   Lucía Fernández: 2 en el mes -3 y 2 en el -1 · Jorge Ramírez: 1 en el -2 y 2 en el -1 · Ana Torres: 2 en el -2 y 1 en el mes en curso
# Los donantes de la demo tienen 1 el mes pasado; cada uno suma 1 en el mes en curso al completar «Completitud I».
nombres=("Lucía Fernández|lucia.fernandez" "Jorge Ramírez|jorge.ramirez" "Ana Torres|ana.torres")
for k in 0 1 2; do
  IFS='|' read -r nombre mail <<<"${nombres[$k]}"
  echo "  alta de $nombre (${RANKING_IDS[$k]}): HTTP $(post_json "$INCENTIVOS/donantes" "{\"id\":${RANKING_IDS[$k]},\"nombreUsuario\":\"$nombre\",\"contacto\":\"$mail.$TAG@example.com\",\"medioNotificacion\":\"EMAIL\"}")"
done
completar() { # donante categoría misión meses-atrás día-del-mes
  echo "UPDATE mision m JOIN categoria c ON c.id = m.categoria_id
     SET m.estado = 'COMPLETADA', m.progreso = 100,
         m.fecha_iniciada = DATE_FORMAT(CURDATE() - INTERVAL $4 MONTH, '%Y-%m-01'),
         m.fecha_completada = DATE_FORMAT(CURDATE() - INTERVAL $4 MONTH, '%Y-%m-01') + INTERVAL ($5 - 1) DAY
   WHERE c.donante_id = $1 AND c.tipo_categoria = '$2' AND m.tipo = '$3';"
}
subir() { # donante meses-atrás: completa Colaborador y deja Sostenedor como la categoría actual
  echo "UPDATE categoria SET estado_categoria = 'COMPLETADA',
         fecha_completada = DATE_FORMAT(CURDATE() - INTERVAL $2 MONTH, '%Y-%m-01') + INTERVAL 9 DAY
   WHERE donante_id = $1 AND tipo_categoria = 'COLABORADOR';
   UPDATE categoria SET estado_categoria = 'ACTUAL',
         fecha_inicio = DATE_FORMAT(CURDATE() - INTERVAL $2 MONTH, '%Y-%m-01') + INTERVAL 9 DAY
   WHERE donante_id = $1 AND tipo_categoria = 'SOSTENEDOR';"
}
R1=${RANKING_IDS[0]}; R2=${RANKING_IDS[1]}; R3=${RANKING_IDS[2]}
{
  completar $R1 COLABORADOR HABIL_DONADOR 3 5;  completar $R1 COLABORADOR COMPLETITUD 3 10; subir $R1 3
  completar $R1 SOSTENEDOR RACHA 1 8;           completar $R1 SOSTENEDOR DONACIONES_EXITOSAS 1 15
  completar $R2 COLABORADOR HABIL_DONADOR 2 12; completar $R2 COLABORADOR COMPLETITUD 1 4;  subir $R2 1
  completar $R2 SOSTENEDOR RACHA 1 25
  completar $R3 COLABORADOR HABIL_DONADOR 2 3;  completar $R3 COLABORADOR COMPLETITUD 2 18; subir $R3 2
  completar $R3 SOSTENEDOR RACHA 0 1
  echo "UPDATE mision m JOIN categoria c ON c.id = m.categoria_id
           SET m.estado = 'EN_CURSO', m.fecha_iniciada = NOW() - INTERVAL 5 DAY
         WHERE c.donante_id IN ($R1, $R2, $R3) AND c.estado_categoria = 'ACTUAL'
           AND m.estado = 'SIN_EMPEZAR'
           AND m.orden = (SELECT MIN(m2.orden) FROM (SELECT * FROM mision) m2
                           WHERE m2.categoria_id = c.id AND m2.estado <> 'COMPLETADA');"
} | mysql_q incentivos
for n in 3 2 1 0; do
  mes=$(date -d "$(date +%Y-%m-15) -$n month" +%Y-%m)
  c=$(curl -s -o /dev/null -w '%{http_code}' -X POST "$INCENTIVOS/ranking?mes=$mes")
  echo "  ranking $mes recalculado: HTTP $c"
done

# ---------- 7. Logística ----------
paso "Logística: las entregas de la demo en una ruta del camión $PATENTE"
otra=$(mongo_q "print(db.ruta.countDocuments({patenteCamion: '$PATENTE', estado: {\$ne: 'FINALIZADA'}}))" | tr -d '\r')
if [ "$otra" != "0" ]; then
  echo "  OJO: el camión $PATENTE ya tiene otra ruta sin finalizar (no es de este script); el chofer va a ver esa primero."
fi
contactos() { printf '[{"valor":"%s","tipo":"EMAIL","preferido":true}]' "$1"; }
entrega() { # idDonacion peso alto ancho prof índice-del-donante
  local body nombre usuario
  IFS='|' read -r nombre usuario _ <<<"${DONANTES[$6]}"
  body=$(printf '{"idDonacion":%s,"peso":%s,"dimensiones":{"alto":%s,"ancho":%s,"profundidad":%s},"idDonante":%s,"nombreDonante":"%s","contactosDonante":%s,"idEntidadBeneficiaria":%s,"direccion":"%s","latitud":%s,"longitud":%s,"contactosEntidad":%s}' \
    "$1" "$2" "$3" "$4" "$5" "${DON_ID[$6]}" "$nombre" "$(contactos "$(mail_de "$usuario")")" "$ENTIDAD" "$ENTIDAD_DIRECCION" "$ENTIDAD_LAT" "$ENTIDAD_LON" "$(contactos "$ENTIDAD_MAIL")")
  echo "  entrega de la donación $1 ($nombre): HTTP $(post_json "$LOGISTICA/entregas" "$body")"
}
ORDEN=()
for k in "${!DONANTES[@]}"; do entrega "${CAMPERAS[$k]}" 9.0 0.6 0.5 0.4 "$k"; ORDEN+=("${CAMPERAS[$k]}"); done
entrega "$SEG_KITS" 8.0 0.3 0.3 0.2 0; ORDEN+=("$SEG_KITS")
lista=$(printf "'%s'," "${ORDEN[@]}"); lista=${lista%,}
codigos=$(mongo_q "print([$lista].map(n => db.entrega.findOne({'donacion._id': NumberLong(n)}).codigo).join(' '))" | tr -d '\r')
paradas=""; n=1; minutos=$((9 * 60))
for cod in $codigos; do
  paradas="$paradas${paradas:+,}{\"stopNumber\":$n,\"deliveryCode\":\"$cod\",\"estimatedArrivalTime\":\"${FECHA_RUTA}T$(printf '%02d:%02d' $((minutos / 60)) $((minutos % 60))):00-03:00\"}"
  n=$((n+1)); minutos=$((minutos + 15))
done
callback=$(cat <<JSON
{"request_id":"demo-$TAG-$(date +%s)","event_id":"demo-$TAG","event_type":"ROUTE_PLANNED","timestamp":"${FECHA_RUTA}T08:00:00-03:00",
 "data":{"routes":[{"truckId":"$PATENTE","assignedRouteId":"demo-$TAG-ruta","totalDistanceKm":18.5,"totalDurationMins":150,
   "estimatedStartTime":"${FECHA_RUTA}T08:30:00-03:00","estimatedEndTime":"${FECHA_RUTA}T11:00:00-03:00","stops":[${paradas}]}],
   "unassignedDeliveries":[]}}
JSON
)
# Logística exige la firma del planificador si el .env tiene PLANIFICACION_CLIENT_SECRET: se firma igual que él
secreto=$(grep -E '^PLANIFICACION_CLIENT_SECRET=' .env 2>/dev/null | cut -d= -f2- | tr -d '\r' || true)
firma=""
[ -n "$secreto" ] && firma="sha256=$(printf '%s' "$callback" | openssl dgst -sha256 -hmac "$secreto" | sed 's/^.*= //')"
codigo=$(printf '%s' "$callback" | curl -s -o /dev/null -w '%{http_code}' -X POST -H 'Content-Type: application/json; charset=utf-8' ${firma:+-H "X-Signature: $firma"} --data-binary @- "$LOGISTICA/rutas/planificacion")
echo "  ruta del $FECHA_RUTA con ${#ORDEN[@]} paradas (simulando la respuesta del planificador): HTTP $codigo"
echo "  hoja de ruta del chofer $CHOFER: HTTP $(curl -s -o /dev/null -w '%{http_code}' "$LOGISTICA/choferes/$CHOFER/ruta")"

# ---------- 8. Archivo con los usuarios y el modo de uso ----------
paso "Archivo $ARCHIVO_USUARIOS"
{
  cat <<TXT
DonaTrack · Demo del flujo 8, el flujo de error 3 y la parte III
Generado el $(date '+%d/%m/%Y %H:%M') por scripts/demo-flujo8-vm.sh. No subir al repo: tiene la clave.

Entrar en: $FRONT_URL/login
Clave de todos los usuarios de abajo: $DEMO_PASSWORD

ENTIDAD
  $ENTIDAD_MAIL    $ENTIDAD_NOMBRE (entidad $ENTIDAD)

DONANTES (cada uno tiene «Completitud I» al 50 % y sus camperas en la ruta)
TXT
  for k in "${!DONANTES[@]}"; do
    IFS='|' read -r nombre usuario _ <<<"${DONANTES[$k]}"
    extra=""; [ "$k" -eq 0 ] && extra="  · también tiene los kits #$SEG_KITS (flujo de error 3) y 5 meses de historial"
    printf '  %-32s %-16s camperas: donación #%s%s\n' "$(mail_de "$usuario")" "$nombre" "${CAMPERAS[$k]}" "$extra"
  done
  cat <<TXT

CHOFER Y ADMIN: tus cuentas de siempre (chofer $CHOFER_MAIL, camión $PATENTE).

MODO DE USO
 1. Chofer: «Iniciar recorrido». Las ${#ORDEN[@]} entregas pasan a «En traslado».
 2. Flujo 8 (n8n): la entidad entra a «Donaciones asignadas» y confirma la recepción de las camperas
    de UN donante (cada uno tiene su número de donación en la lista de arriba).
    -> ese donante completa «Completitud I», sube a Sostenedor, recibe la insignia y n8n la publica.
    Si n8n falla, probá con las camperas de otro donante: cada uno es un intento independiente.
    Para verlo: entrá como ese donante, a Incentivos (misiones e insignias).
 3. Flujo de error 3: el chofer marca la parada de los kits #$SEG_KITS como «No se pudo entregar».
 4. Ranking: el admin entra a Ranking y toca «Calcular ranking».
 5. Parte III (resiliencia): antes del paso 2, en la VM: docker compose stop incentivos-service.
    Confirmá unas camperas (la entrega se registra igual) y después: docker compose start incentivos-service.
    Avisá al grupo: incentivos queda caído para todos mientras tanto.

PARA EMPEZAR DE CERO (por ejemplo después de usar los 6 intentos o si se reinició donaciones):
  CHOFER_MAIL=$CHOFER_MAIL bash scripts/demo-flujo8-vm.sh
Cada corrida borra lo anterior y vuelve a crear todo: los números de donación cambian, así que mirá este archivo de nuevo.
TXT
} > "$ARCHIVO_USUARIOS"
chmod 600 "$ARCHIVO_USUARIOS" 2>/dev/null || true
echo "  listo: $(pwd)/$ARCHIVO_USUARIOS (usuarios, clave y modo de uso)"

paso "Listo"
echo "Mirá $ARCHIVO_USUARIOS para los usuarios, la clave y el orden de la demo."
