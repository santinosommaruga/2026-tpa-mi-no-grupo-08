(function (window, document) {
  'use strict';

  var TEXTOS = window.TRADUCCIONES.textos;
  var ATRIBUTOS = ['placeholder', 'title', 'aria-label', 'alt'];
  var EXCLUIDOS = 'script, style, textarea, [translate="no"], .user-menu-name, .user-menu-username, ' +
    '.cell-nombre, .cell-telefono, .cell-mail, .cell-whatsapp';

  var FRASES = Object.keys(window.TRADUCCIONES.frases).sort(function (a, b) { return b.length - a.length; }).map(function (clave) {
    var patron = clave.replace(/[.*+?^$()|[\]\\]/g, '\\$&')
      .replace(/\{n\}/g, '([\\d.,]+)')
      .replace(/\{\}/g, '(.+?)');
    return { patron: new RegExp('^' + patron + '$', 'i'), traduccion: window.TRADUCCIONES.frases[clave] };
  });

  var EN_MINUSCULA = {};
  Object.keys(TEXTOS).forEach(function (clave) { EN_MINUSCULA[clave.toLowerCase()] = TEXTOS[clave]; });

  function buscarTexto(texto) {
    if (Object.prototype.hasOwnProperty.call(TEXTOS, texto)) return TEXTOS[texto];
    var minuscula = texto.toLowerCase();
    if (!Object.prototype.hasOwnProperty.call(EN_MINUSCULA, minuscula)) return null;
    var traduccion = EN_MINUSCULA[minuscula];
    if (texto === minuscula) return traduccion.toLowerCase();
    if (texto === texto.toUpperCase()) return traduccion.toUpperCase();
    return traduccion;
  }

  function buscarFrase(texto) {
    for (var i = 0; i < FRASES.length; i++) {
      var partes = FRASES[i].patron.exec(texto);
      if (!partes) continue;
      var traduccion = FRASES[i].traduccion.replace(/\{(\d)\}/g, function (_, n) { return traducir(partes[n]); });
      if (traduccion !== texto) return traduccion;
    }
    return null;
  }

  function buscarSinCostados(texto, separador) {
    var partes = separador.exec(texto);
    var centro = partes[2] && partes[2] !== texto && (buscarTexto(partes[2]) || buscarFrase(partes[2]));
    return centro ? partes[1] + centro + partes[3] : null;
  }

  function traducir(original) {
    var texto = original.replace(/\s+/g, ' ').trim();
    if (!/[a-záéíóúñ]/i.test(texto)) return original;

    var traduccion = buscarTexto(texto) || buscarFrase(texto);
    if (!traduccion) {
      traduccion = buscarSinCostados(texto, /^([^\p{L}\p{N}¿¡]*)(.*?)([^\p{L}\p{N}?!.)]*)$/u) ||
        buscarSinCostados(texto, /^([^\p{L}\p{N}]*)(.*?)([^\p{L}\p{N}]*)$/u);
      if (!traduccion) return original;
    }
    return /^\s*/.exec(original)[0] + traduccion + /\s*$/.exec(original)[0];
  }

  var idioma = 'es';
  try { idioma = localStorage.getItem('dt-lang') || 'es'; } catch (e) {}

  var originales = new WeakMap();

  function cambiar(nodo, clave, leer, escribir) {
    var guardado = originales.get(nodo) || {};
    var actual = leer();
    if (actual == null) return;
    if (idioma === 'en') {
      if (guardado[clave] && guardado[clave].en === actual) return;
      var ingles = traducir(actual);
      if (ingles === actual) return;
      guardado[clave] = { es: actual, en: ingles };
      originales.set(nodo, guardado);
      escribir(ingles);
    } else if (guardado[clave] && guardado[clave].en === actual) {
      escribir(guardado[clave].es);
    }
  }

  function excluido(elemento) { return !elemento || elemento.closest(EXCLUIDOS) !== null; }

  function procesarTexto(nodo) {
    if (excluido(nodo.parentElement)) return;
    cambiar(nodo, 'texto', function () { return nodo.data; }, function (t) { nodo.data = t; });
  }

  function procesarAtributo(elemento, atributo) {
    cambiar(elemento, atributo, function () { return elemento.getAttribute(atributo); },
      function (t) { elemento.setAttribute(atributo, t); });
  }

  function procesar(raiz) {
    if (raiz.nodeType === Node.TEXT_NODE) { procesarTexto(raiz); return; }
    if (raiz.nodeType !== Node.ELEMENT_NODE) return;
    var recorrido = document.createTreeWalker(raiz, NodeFilter.SHOW_ELEMENT | NodeFilter.SHOW_TEXT);
    for (var nodo = raiz; nodo; nodo = recorrido.nextNode()) {
      if (nodo.nodeType === Node.TEXT_NODE) procesarTexto(nodo);
      else for (var i = 0; i < ATRIBUTOS.length; i++) procesarAtributo(nodo, ATRIBUTOS[i]);
    }
  }

  var observador = new MutationObserver(function (cambios) {
    cambios.forEach(function (cambio) {
      if (cambio.type === 'childList') cambio.addedNodes.forEach(procesar);
      else if (cambio.type === 'characterData') procesarTexto(cambio.target);
      else procesarAtributo(cambio.target, cambio.attributeName);
    });
  });

  function observar() {
    observador.observe(document.documentElement, {
      childList: true, subtree: true, characterData: true, attributes: true, attributeFilter: ATRIBUTOS
    });
  }

  function cambiarIdioma(nuevo) {
    if (nuevo === idioma) return;
    idioma = nuevo;
    observador.disconnect();
    procesar(document.documentElement);
    if (idioma === 'en') observar();
  }

  if (idioma === 'en') {
    document.documentElement.lang = 'en';
    procesar(document.documentElement);
    observar();
  }

  ['alert', 'confirm'].forEach(function (nombre) {
    var nativo = window[nombre].bind(window);
    window[nombre] = function (mensaje) {
      return nativo(idioma === 'en' ? traducir(String(mensaje)) : mensaje);
    };
  });

  window.Traductor = { cambiarIdioma: cambiarIdioma, procesar: procesar, traducir: traducir };
})(window, document);
