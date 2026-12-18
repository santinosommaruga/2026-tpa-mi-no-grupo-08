/* Seguimiento de entregas: mapa con Leaflet y las posiciones nuevas por WebSocket desde logística
   (/topic/rutas/{idRuta}). La posición inicial viene en los data-* de cada tarjeta */
(function () {
  "use strict";
  var contenedor = document.getElementById("mapa-seguimiento");
  if (!contenedor || typeof L === "undefined") return;

  var CENTRO_POR_DEFECTO = [-34.6037, -58.3816]; // CABA, si ningún camión informó posición todavía
  var tarjetas = document.querySelectorAll("[data-ruta-id]");

  // La vista se calcula antes de crear el mapa, si no hace el zoom y se ve borroso
  var posiciones = Array.prototype.filter.call(tarjetas, function (t) { return t.dataset.lat && t.dataset.lng; })
    .map(function (t) { return [Number(t.dataset.lat), Number(t.dataset.lng)]; });

  var recorridos = {};
  Array.prototype.forEach.call(tarjetas, function (t) {
    var recorrido = recorridos[t.dataset.rutaId] || (recorridos[t.dataset.rutaId] = { paradas: {} });
    if (t.dataset.depLat && t.dataset.depLng) recorrido.deposito = [Number(t.dataset.depLat), Number(t.dataset.depLng)];
    Array.prototype.forEach.call(t.querySelectorAll("[data-parada]"), function (p) {
      if (!p.dataset.lat || !p.dataset.lng) return;
      var previa = recorrido.paradas[p.dataset.numero];
      if (previa && previa.propia) return;
      recorrido.paradas[p.dataset.numero] = {
        numero: Number(p.dataset.numero),
        posicion: [Number(p.dataset.lat), Number(p.dataset.lng)],
        propia: p.dataset.propia === "true",
        codigo: p.dataset.codigo,
        direccion: p.dataset.direccion,
        hora: p.dataset.hora
      };
    });
  });
  Object.keys(recorridos).forEach(function (id) {
    if (recorridos[id].deposito) posiciones.push(recorridos[id].deposito);
    Object.keys(recorridos[id].paradas).forEach(function (n) { posiciones.push(recorridos[id].paradas[n].posicion); });
  });

  var mapa = L.map(contenedor);
  if (posiciones.length > 1) mapa.fitBounds(L.latLngBounds(posiciones), { padding: [40, 40], animate: false });
  else mapa.setView(posiciones.length === 1 ? posiciones[0] : CENTRO_POR_DEFECTO, posiciones.length === 1 ? 14 : 11, { animate: false });
  L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
    maxZoom: 19,
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
  }).addTo(mapa);

  var marcadores = {}; // idRuta -> marcador del camión

  function pin(clase, contenido) {
    return L.divIcon({ className: "pin-mapa " + clase, html: "<span>" + contenido + "</span>", iconSize: [28, 28], iconAnchor: [14, 14], popupAnchor: [0, -14] });
  }

  function popup(lineas) {
    var caja = document.createElement("div");
    lineas.filter(Boolean).forEach(function (texto, i) {
      var linea = document.createElement(i === 0 ? "strong" : "div");
      linea.textContent = texto;
      caja.appendChild(linea);
    });
    return caja;
  }

  var colorRecorrido = getComputedStyle(document.documentElement).getPropertyValue("--color-primary").trim() || "#e11d48";
  Object.keys(recorridos).forEach(function (id) {
    var recorrido = recorridos[id];
    var paradas = Object.keys(recorrido.paradas).map(function (n) { return recorrido.paradas[n]; })
      .sort(function (a, b) { return a.numero - b.numero; });
    var trazo = paradas.map(function (p) { return p.posicion; });
    if (recorrido.deposito) {
      trazo.unshift(recorrido.deposito);
      L.marker(recorrido.deposito, { icon: pin("pin-deposito", "🏭"), title: "Depósito" }).addTo(mapa)
        .bindPopup(popup(["Depósito", "Desde acá sale el camión"]));
    }
    if (trazo.length > 1) L.polyline(trazo, { color: colorRecorrido, weight: 3, opacity: 0.7, dashArray: "6 8" }).addTo(mapa);
    paradas.forEach(function (p) {
      var lineas = p.propia
        ? ["Parada " + p.numero + " · tu entrega " + (p.codigo || ""), p.direccion, p.hora && p.hora !== "-" ? "Llegada estimada " + p.hora : null]
        : ["Parada " + p.numero + " · otra entrega"];
      L.marker(p.posicion, { icon: pin(p.propia ? "pin-propia" : "", p.numero), zIndexOffset: p.propia ? 500 : 0, title: "Parada " + p.numero })
        .addTo(mapa).bindPopup(popup(lineas));
    });
  });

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
      marcadores[idRuta] = L.marker(posicion, { title: "Camión " + patente, zIndexOffset: 1000 }).addTo(mapa).bindPopup("🚚 Camión " + patente);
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
