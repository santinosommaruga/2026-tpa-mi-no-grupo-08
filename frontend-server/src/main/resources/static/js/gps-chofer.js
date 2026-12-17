(function () {
  'use strict';

  var INTERVALO_MS = 10000;
  var formulario = document.getElementById('form-ubicacion');
  var estado = document.getElementById('estado-gps');
  if (!formulario || !estado) return;

  var ultima = null;
  var enviada = null;
  var seguimiento = null;
  var temporizador = null;

  function mostrar(texto, tipo) {
    estado.textContent = texto;
    estado.className = 'banner banner-' + tipo;
  }

  function hora(fecha) {
    return fecha.toLocaleTimeString('es-AR', { hour: '2-digit', minute: '2-digit', second: '2-digit', hour12: false });
  }

  function detener() {
    if (seguimiento !== null) navigator.geolocation.clearWatch(seguimiento);
    clearInterval(temporizador);
    seguimiento = null;
  }

  function enviar() {
    if (!ultima || ultima === enviada) return;
    var posicion = ultima;
    var datos = new FormData(formulario);
    datos.set('latitud', posicion.coords.latitude);
    datos.set('longitud', posicion.coords.longitude);

    fetch(formulario.action, { method: 'POST', body: datos, credentials: 'same-origin' })
      .then(function (respuesta) {
        if (respuesta.redirected) {
          detener();
          mostrar('⚠ Tu sesión venció: volvé a iniciar sesión para seguir informando la ubicación.', 'warning');
        } else if (respuesta.ok) {
          enviada = posicion;
          mostrar('🛰️ Enviando la ubicación del camión. Última: ' + hora(new Date()), 'info');
        } else if (respuesta.status === 409) {
          detener();
          mostrar('El recorrido ya no está en curso: dejamos de enviar la ubicación.', 'info');
        } else {
          mostrar('⚠ No se pudo enviar la ubicación. Se vuelve a intentar sola.', 'warning');
        }
      })
      .catch(function () {
        mostrar('⚠ Sin conexión: la ubicación se envía cuando vuelva la señal.', 'warning');
      });
  }

  function errorGps(error) {
    if (error.code === error.PERMISSION_DENIED) {
      detener();
      mostrar('⚠ Activá el permiso de ubicación del navegador para que el camión se vea en el mapa.', 'warning');
    } else {
      mostrar('🛰️ Buscando señal de GPS…', 'info');
    }
  }

  function mantenerPantallaEncendida() {
    if ('wakeLock' in navigator) navigator.wakeLock.request('screen').catch(function () {});
  }

  if (!('geolocation' in navigator)) {
    mostrar('⚠ Este dispositivo no permite obtener la ubicación.', 'warning');
    return;
  }
  if (!window.isSecureContext) {
    mostrar('⚠ El GPS solo funciona si entrás al sitio por https.', 'warning');
    return;
  }

  mostrar('🛰️ Buscando señal de GPS…', 'info');
  seguimiento = navigator.geolocation.watchPosition(function (posicion) {
    var primera = ultima === null;
    ultima = posicion;
    if (primera) enviar();
  }, errorGps, { enableHighAccuracy: true, maximumAge: 5000, timeout: 20000 });
  temporizador = setInterval(enviar, INTERVALO_MS);

  mantenerPantallaEncendida();
  document.addEventListener('visibilitychange', function () {
    if (document.visibilityState === 'visible') {
      mantenerPantallaEncendida();
      enviar();
    }
  });
})();
