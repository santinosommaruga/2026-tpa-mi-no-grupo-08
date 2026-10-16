/* ============================================================
   DonaTrack · Seguimiento de entregas en tiempo real
   - Mapa con Leaflet + OpenStreetMap con la última posición de cada camión
   - Recibe las posiciones nuevas por WebSocket (SockJS + STOMP) desde logisticas-service:
     /topic/rutas/{idRuta} → { rutaId, patenteCamion, latitud, longitud, ultimaActualizacion }
   Los datos iniciales vienen en los atributos data-* de cada tarjeta [data-ruta-id] (los arma Thymeleaf).
   ============================================================ */
(function () {
  "use strict";
  var contenedor = document.getElementById("mapa-seguimiento");
  if (!contenedor || typeof L === "undefined") return;

  var CENTRO_POR_DEFECTO = [-34.6037, -58.3816]; // CABA, si ningún camión informó posición todavía
  var tarjetas = document.querySelectorAll("[data-ruta-id]");

  // La vista inicial se calcula antes de crear el mapa: así arranca directo en los camiones,
  // sin cargar primero el zoom general y después saltar (se veía borroso durante la animación)
  var posiciones = Array.prototype.filter.call(tarjetas, function (t) { return t.dataset.lat && t.dataset.lng; })
    .map(function (t) { return [Number(t.dataset.lat), Number(t.dataset.lng)]; });
  var mapa = L.map(contenedor);
  if (posiciones.length > 1) mapa.fitBounds(L.latLngBounds(posiciones), { padding: [40, 40], animate: false });
  else mapa.setView(posiciones.length === 1 ? posiciones[0] : CENTRO_POR_DEFECTO, posiciones.length === 1 ? 14 : 11, { animate: false });
  L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
    maxZoom: 19,
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
  }).addTo(mapa);

  var marcadores = {}; // idRuta -> marcador del camión

  function formatearFecha(iso) {
    if (!iso) return "Sin datos del GPS todavía";
    var fecha = new Date(iso);
    return isNaN(fecha) ? iso : fecha.toLocaleString("es-AR", { day: "2-digit", month: "2-digit", hour: "2-digit", minute: "2-digit" });
  }

  function ubicar(idRuta, patente, lat, lng) {
    if (lat == null || lng == null || lat === "" || lng === "") return;
    var posicion = [Number(lat), Number(lng)];
    if (marcadores[idRuta]) {
      marcadores[idRuta].setLatLng(posicion);
    } else {
      marcadores[idRuta] = L.marker(posicion, { title: "Camión " + patente }).addTo(mapa).bindPopup("🚚 Camión " + patente);
    }
  }

  // Posiciones iniciales
  Array.prototype.forEach.call(tarjetas, function (t) {
    ubicar(t.dataset.rutaId, t.dataset.patente, t.dataset.lat, t.dataset.lng);
    var boton = t.querySelector("[data-ver-en-mapa]");
    if (boton) {
      boton.addEventListener("click", function () {
        var m = marcadores[t.dataset.rutaId];
        if (m) { mapa.setView(m.getLatLng(), 15); m.openPopup(); }
      });
    }
  });
  // Actualizaciones en vivo
  var wsUrl = contenedor.dataset.wsUrl;
  if (!wsUrl || tarjetas.length === 0 || typeof SockJS === "undefined" || typeof Stomp === "undefined") return;
  var estado = document.getElementById("estado-conexion");
  var cliente = Stomp.over(new SockJS(wsUrl));
  cliente.debug = null;
  cliente.connect({}, function () {
    if (estado) estado.textContent = "🟢 Recibiendo posiciones en tiempo real";
    Array.prototype.forEach.call(tarjetas, function (t) {
      cliente.subscribe("/topic/rutas/" + t.dataset.rutaId, function (mensaje) {
        var u = JSON.parse(mensaje.body);
        ubicar(u.rutaId, u.patenteCamion, u.latitud, u.longitud);
        var ultima = t.querySelector("[data-ultima]");
        if (ultima) ultima.textContent = formatearFecha(u.ultimaActualizacion);
        var coords = t.querySelector("[data-coordenadas]");
        if (coords) coords.textContent = Number(u.latitud).toFixed(5) + ", " + Number(u.longitud).toFixed(5);
      });
    });
  }, function () {
    if (estado) estado.textContent = "⚪ Sin conexión en tiempo real: se muestra la última posición conocida";
  });
})();
