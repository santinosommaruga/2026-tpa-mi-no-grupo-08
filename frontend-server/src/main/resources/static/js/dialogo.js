(function () {
  "use strict";
  var contador = 0;

  function mostrar(opciones) {
    return new Promise(function (resolver) {
      var anterior = document.activeElement;
      var id = "dlg-" + (++contador);
      var fondo = document.createElement("div");
      fondo.className = "dlg-fondo";
      var caja = document.createElement("div");
      caja.className = "dlg-caja";
      caja.setAttribute("role", opciones.cancelar ? "alertdialog" : "dialog");
      caja.setAttribute("aria-modal", "true");
      caja.setAttribute("aria-labelledby", id + "-titulo");
      caja.setAttribute("aria-describedby", id + "-texto");

      if (opciones.icono) {
        var icono = document.createElement("span");
        icono.className = "dlg-icono" + (opciones.peligro ? " dlg-icono-peligro" : "");
        icono.setAttribute("aria-hidden", "true");
        icono.textContent = opciones.icono;
        caja.appendChild(icono);
      }
      var titulo = document.createElement("h2");
      titulo.id = id + "-titulo";
      titulo.className = "dlg-titulo";
      titulo.textContent = opciones.titulo;
      caja.appendChild(titulo);
      var texto = document.createElement("p");
      texto.id = id + "-texto";
      texto.className = "dlg-texto";
      texto.textContent = opciones.mensaje;
      caja.appendChild(texto);

      var acciones = document.createElement("div");
      acciones.className = "dlg-acciones";
      var cancelar = null;
      if (opciones.cancelar) {
        cancelar = document.createElement("button");
        cancelar.type = "button";
        cancelar.className = "btn btn-outline";
        cancelar.textContent = opciones.cancelar;
        acciones.appendChild(cancelar);
      }
      var aceptar = document.createElement("button");
      aceptar.type = "button";
      aceptar.className = "btn btn-primary" + (opciones.peligro ? " dlg-peligro" : "");
      aceptar.textContent = opciones.aceptar;
      acciones.appendChild(aceptar);
      caja.appendChild(acciones);
      fondo.appendChild(caja);

      var overflowPrevio = document.body.style.overflow;
      function cerrar(valor) {
        document.removeEventListener("keydown", teclado, true);
        fondo.remove();
        document.body.style.overflow = overflowPrevio;
        if (anterior && anterior.focus) anterior.focus();
        resolver(valor);
      }
      function teclado(e) {
        if (e.key === "Escape") {
          e.preventDefault();
          e.stopPropagation();
          cerrar(!opciones.cancelar);
        } else if (e.key === "Tab") {
          var botones = acciones.querySelectorAll("button");
          var primero = botones[0], ultimo = botones[botones.length - 1];
          if (e.shiftKey && document.activeElement === primero) { e.preventDefault(); ultimo.focus(); }
          else if (!e.shiftKey && document.activeElement === ultimo) { e.preventDefault(); primero.focus(); }
          else if (!caja.contains(document.activeElement)) { e.preventDefault(); primero.focus(); }
        }
      }
      aceptar.addEventListener("click", function () { cerrar(true); });
      if (cancelar) cancelar.addEventListener("click", function () { cerrar(false); });
      fondo.addEventListener("click", function (e) { if (e.target === fondo) cerrar(!opciones.cancelar); });
      document.addEventListener("keydown", teclado, true);

      document.body.appendChild(fondo);
      document.body.style.overflow = "hidden";
      (opciones.peligro && cancelar ? cancelar : aceptar).focus();
    });
  }

  window.DonaTrackDialogo = {
    confirmar: function (mensaje, opciones) {
      opciones = opciones || {};
      return mostrar({
        mensaje: mensaje,
        titulo: opciones.titulo || "¿Confirmás?",
        aceptar: opciones.aceptar || "Confirmar",
        cancelar: opciones.cancelar || "Cancelar",
        icono: opciones.icono || (opciones.peligro ? "🗑" : "❓"),
        peligro: !!opciones.peligro
      });
    },
    avisar: function (mensaje, opciones) {
      opciones = opciones || {};
      return mostrar({
        mensaje: mensaje,
        titulo: opciones.titulo || "Aviso",
        aceptar: opciones.aceptar || "Entendido",
        icono: opciones.icono || "ℹ️",
        peligro: !!opciones.peligro
      });
    }
  };

  document.addEventListener("submit", function (e) {
    var form = e.target;
    if (!form.matches || !form.matches("form[data-confirmar]")) return;
    if (form.dataset.confirmado === "si") return;
    e.preventDefault();
    var boton = e.submitter;
    window.DonaTrackDialogo.confirmar(form.dataset.confirmar, {
      titulo: form.dataset.confirmarTitulo,
      aceptar: form.dataset.confirmarBoton,
      peligro: form.hasAttribute("data-peligro")
    }).then(function (ok) {
      if (!ok) return;
      form.dataset.confirmado = "si";
      if (form.requestSubmit) form.requestSubmit(boton || undefined);
      else form.submit();
    });
  }, true);
})();
