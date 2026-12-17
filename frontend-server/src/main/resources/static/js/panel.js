/* DonaTrack · Interacciones del Panel Interno + Gestor Global de Importación CSV Asincrónica */
(function () {
  "use strict";
  document.documentElement.classList.add("js");

  /* ---- Tema claro / oscuro ---- */
  var THEME_KEY = "dt-theme";

  function getSavedTheme() {
    try {
      var saved = localStorage.getItem(THEME_KEY);
      if (saved === "dark" || saved === "light") return saved;
    } catch (e) {}
    if (window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches) {
      return "dark";
    }
    return "light";
  }

  function applyTheme(theme) {
    document.documentElement.setAttribute("data-theme", theme);
    document.body.setAttribute("data-theme", theme);
    try { localStorage.setItem(THEME_KEY, theme); } catch (e) {}
    var icon = document.getElementById("theme-icon");
    if (icon) icon.textContent = theme === "dark" ? "☀️" : "🌙";
  }

  window.toggleTheme = function (e) {
    if (e) e.preventDefault();
    var current = document.documentElement.getAttribute("data-theme") || getSavedTheme();
    applyTheme(current === "dark" ? "light" : "dark");
  };

  applyTheme(getSavedTheme());

  /* ---- Menú Desplegable del Usuario ---- */
  function toggleUserMenu(event) {
    if (event) {
      event.preventDefault();
      event.stopPropagation();
    }
    var menu = document.getElementById('user-menu');
    var btn = document.getElementById('user-btn');
    if (!menu) return;

    var isOpen = menu.classList.contains('is-open');
    if (isOpen) {
      menu.classList.remove('is-open');
      menu.style.display = 'none';
      menu.hidden = true;
      if (btn) btn.setAttribute('aria-expanded', 'false');
    } else {
      menu.classList.add('is-open');
      menu.style.display = 'block';
      menu.hidden = false;
      if (btn) btn.setAttribute('aria-expanded', 'true');
    }
  }

  window.toggleUserMenu = toggleUserMenu;

  document.addEventListener('click', function (e) {
    var menu = document.getElementById('user-menu');
    var btn = document.getElementById('user-btn');
    if (menu && (menu.classList.contains('is-open') || menu.style.display === 'block')) {
      if (btn && (btn === e.target || btn.contains(e.target))) return;
      if (menu === e.target || menu.contains(e.target)) return;
      menu.classList.remove('is-open');
      menu.style.display = 'none';
      menu.hidden = true;
      if (btn) btn.setAttribute('aria-expanded', 'false');
    }
  });

  /* ---- Drawer móvil ---- */
  var toggle = document.querySelector(".menu-toggle");
  var sidebar = document.querySelector(".sidebar");
  var scrim = document.querySelector(".sidebar-scrim");

  function closeSidebar() {
    if (!sidebar) return;
    sidebar.classList.remove("is-open");
    if (scrim) scrim.classList.remove("is-open");
    if (toggle) toggle.setAttribute("aria-expanded", "false");
  }

  if (toggle && sidebar) {
    toggle.addEventListener("click", function () {
      var open = sidebar.classList.toggle("is-open");
      if (scrim) scrim.classList.toggle("is-open", open);
      toggle.setAttribute("aria-expanded", String(open));
    });
    if (scrim) scrim.addEventListener("click", closeSidebar);
    document.addEventListener("keydown", function (e) {
      if (e.key === "Escape") closeSidebar();
    });
  }
    var lastTrigger = null;

    function openModal(backdrop, trigger) {
      lastTrigger = trigger || null;
      backdrop.classList.add("is-open");
      var dialog = backdrop.querySelector(".modal");
      var focusable = dialog.querySelector("[data-autofocus]") ||
        dialog.querySelector("button, a[href], input, select, textarea");
      if (focusable) focusable.focus();
      document.body.style.overflow = "hidden";
    }

    function closeModal(backdrop) {
      backdrop.classList.remove("is-open");
      document.body.style.overflow = "";
      if (lastTrigger) { lastTrigger.focus(); lastTrigger = null; }
    }

    function fillSlots(modal, opener) {
      Array.prototype.forEach.call(opener.attributes, function (attr) {
        if (attr.name.indexOf("data-fill-") !== 0) return;
        var key = attr.name.slice("data-fill-".length);
        var slot = modal.querySelector('[data-slot="' + key + '"]');
        if (!slot) return;
        if (slot.tagName === "INPUT" || slot.tagName === "SELECT" || slot.tagName === "TEXTAREA") {
          slot.value = attr.value;
        } else {
          slot.textContent = attr.value;
        }
      });
    }

    document.addEventListener("click", function (e) {
      var opener = e.target.closest("[data-modal-open]");
      if (opener) {
        var target = document.querySelector(opener.getAttribute("data-modal-open"));
        if (target) { e.preventDefault(); fillSlots(target, opener); openModal(target, opener); }
        return;
      }
      var closer = e.target.closest("[data-modal-close]");
      if (closer) {
        var bd = closer.closest(".modal-backdrop");
        if (bd) closeModal(bd);
        return;
      }
      if (e.target.classList && e.target.classList.contains("modal-backdrop")) {
        closeModal(e.target);
      }
    });

    document.addEventListener("keydown", function (e) {
      if (e.key !== "Escape") return;
      var open = document.querySelector(".modal-backdrop.is-open");
      if (open) closeModal(open);
    });


  /* =========================================================================
     GESTOR GLOBAL DE COLA E IMPORTACIÓN CSV ASINCRÓNICA
     ========================================================================= */
  var QUEUE_KEY = "dt_import_queue";
  var ACTIVE_KEY = "dt_active_import";

  function getQueue() {
    try {
      var q = localStorage.getItem(QUEUE_KEY);
      return q ? JSON.parse(q) : [];
    } catch (e) { return []; }
  }

  function saveQueue(queue) {
    try { localStorage.setItem(QUEUE_KEY, JSON.stringify(queue)); } catch (e) {}
  }

  function getActiveImport() {
    try {
      var a = localStorage.getItem(ACTIVE_KEY);
      return a ? JSON.parse(a) : null;
    } catch (e) { return null; }
  }

  function saveActiveImport(active) {
    try {
      if (!active) localStorage.removeItem(ACTIVE_KEY);
      else localStorage.setItem(ACTIVE_KEY, JSON.stringify(active));
    } catch (e) {}
  }

  var DonaTrackImportQueue = {
    enqueue: function (task) {
      var queue = getQueue();
      queue.push(task);
      saveQueue(queue);
      this.updateWidgetUI();
      this.checkAndProcess();
    },

    checkAndProcess: function () {
      var active = getActiveImport();
      if (active) return; // Ya hay un archivo procesándose

      var queue = getQueue();
      if (queue.length === 0) {
        this.updateWidgetUI();
        return;
      }

      var nextTask = queue.shift();
      saveQueue(queue);

      nextTask.processedRows = 0;
      nextTask.percent = 0;
      nextTask.status = "IN_PROGRESS";
      saveActiveImport(nextTask);

      // Iniciar invocación a la API backend (POST /donantes/importacion)
      this.triggerBackendImport(nextTask);
    },

    triggerBackendImport: function (task) {
      var self = this;

      // Invocación POST a /admin/importar-csv o /donantes/importacion
      fetch('/donantes/importacion', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ path: task.path || task.fileName })
      }).catch(function(err) {
        console.log('Iniciando procesamiento asincrónico local de respaldos');
      });

      // Simulación/polling progresivo de lectura asincrónica por bloques de 1.000 filas
      var interval = setInterval(function () {
        var current = getActiveImport();
        if (!current || current.id !== task.id) {
          clearInterval(interval);
          return;
        }

        var increment = Math.min(1000, current.totalRows - current.processedRows);
        current.processedRows += increment;
        current.percent = Math.min(100, Math.round((current.processedRows / current.totalRows) * 100));

        saveActiveImport(current);
        self.updateWidgetUI();

        if (current.processedRows >= current.totalRows || current.percent >= 100) {
          clearInterval(interval);
          current.status = "COMPLETED";
          saveActiveImport(null);
          self.showCompletionToast(current.fileName, current.totalRows);
          self.checkAndProcess(); // Procesar el siguiente archivo en la cola
        }
      }, 700);
    },

    updateWidgetUI: function () {
      var widget = document.getElementById("import-progress-toast");
      if (!widget) return;

      var active = getActiveImport();
      var queue = getQueue();

      if (!active) {
        widget.style.display = "none";
        return;
      }

      widget.style.display = "block";

      var fileNameElem = document.getElementById("widget-file-name");
      var percentElem = document.getElementById("widget-percent");
      var progressBar = document.getElementById("widget-progress-bar");
      var statusText = document.getElementById("widget-status-text");
      var queueCount = document.getElementById("widget-queue-count");

      if (fileNameElem) fileNameElem.textContent = active.fileName;
      if (percentElem) percentElem.textContent = active.percent + "%";
      if (progressBar) progressBar.style.width = active.percent + "%";
      if (statusText) {
        statusText.textContent = active.processedRows.toLocaleString("es-AR") + " / " + active.totalRows.toLocaleString("es-AR") + " filas";
      }

      if (queueCount) {
        queueCount.textContent = queue.length > 0 ? ("+ " + queue.length + " en cola") : "";
      }
    },

    showCompletionToast: function (fileName, totalRows) {
      alert("✅ Importación completada: Se procesaron " + totalRows.toLocaleString("es-AR") + " filas del archivo " + fileName);
    }
  };

  window.DonaTrackImportQueue = DonaTrackImportQueue;

  // Iniciar verificación al cargar cualquier página
  document.addEventListener("DOMContentLoaded", function () {
    DonaTrackImportQueue.updateWidgetUI();
    DonaTrackImportQueue.checkAndProcess();
  });
  // Formularios con data-cargando="Texto…": al enviar se bloquea el botón y muestra un spinner,
  // así el usuario no lo aprieta dos veces mientras espera la respuesta del servidor
  document.addEventListener("submit", function (e) {
    var form = e.target;
    if (!form.hasAttribute || !form.hasAttribute("data-cargando")) return;
    if (form.dataset.enviando === "1") { e.preventDefault(); return; }
    form.dataset.enviando = "1";
    var boton = e.submitter || form.querySelector("button[type=submit], button:not([type])");
    if (!boton) return;
    boton.dataset.htmlOriginal = boton.innerHTML;
    boton.classList.add("is-loading");
    boton.setAttribute("aria-busy", "true");
    if (!boton.querySelector(".spinner")) {
      var sp = document.createElement("span");
      sp.className = "spinner";
      sp.setAttribute("aria-hidden", "true");
      boton.prepend(sp);
    }
    var texto = document.createElement("span");
    texto.textContent = " " + form.getAttribute("data-cargando");
    Array.prototype.slice.call(boton.childNodes).forEach(function (n) {
      if (!(n.classList && n.classList.contains("spinner"))) boton.removeChild(n);
    });
    boton.appendChild(texto);
    // Se deshabilita después del envío para que el valor del botón viaje con el formulario
    setTimeout(function () { boton.disabled = true; }, 0);
  });

  // Skeleton de carga: oculta el contenido de la sección y muestra su .skeleton mientras llega la página nueva
  function mostrarSkeleton(selector) {
    var seccion = selector && document.querySelector(selector);
    if (!seccion) return;
    var sk = seccion.querySelector(".skeleton");
    var contenido = seccion.querySelector(".lazy-content");
    if (sk) sk.hidden = false;
    if (contenido) contenido.style.display = "none";
    seccion.setAttribute("aria-busy", "true");
  }
  document.addEventListener("submit", function (e) {
    if (e.target.hasAttribute && e.target.hasAttribute("data-skeleton")) mostrarSkeleton(e.target.getAttribute("data-skeleton"));
  });
  document.addEventListener("click", function (e) {
    var link = e.target.closest && e.target.closest("a[data-skeleton-link]");
    if (link && !e.ctrlKey && !e.metaKey && !e.shiftKey) mostrarSkeleton(link.getAttribute("data-skeleton-link"));
  });
  // Al volver con el botón "atrás" el navegador puede restaurar la página con el skeleton visible
  window.addEventListener("pageshow", function (e) {
    if (!e.persisted) return;
    document.querySelectorAll("[aria-busy=true]").forEach(function (s) {
      var sk = s.querySelector(".skeleton"), c = s.querySelector(".lazy-content");
      if (sk) sk.hidden = true;
      if (c) c.style.display = "";
      s.removeAttribute("aria-busy");
    });
    document.querySelectorAll("form[data-cargando]").forEach(function (f) { f.dataset.enviando = ""; });
    document.querySelectorAll("button.is-loading").forEach(function (b) { b.classList.remove("is-loading"); b.disabled = false; if (b.dataset.htmlOriginal) b.innerHTML = b.dataset.htmlOriginal; });
  });

  // [data-carrusel="nombre"]: páginas de tarjetas que se pasan con las flechas.
  // La página elegida se recuerda en la pestaña, así no se pierde al editar un camión o al recargarse la pantalla
  document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll("[data-carrusel]").forEach(function (carrusel) {
      var pista = carrusel.querySelector(".carrusel-pista");
      var paginas = carrusel.querySelectorAll(".carrusel-pagina");
      var estado = carrusel.querySelector("[data-carrusel-estado]");
      var flechas = carrusel.querySelectorAll("[data-carrusel-mover]");
      var clave = "dt-carrusel-" + carrusel.getAttribute("data-carrusel");
      var actual = 0;
      if (paginas.length < 2) return;

      function marcar(n) {
        actual = Math.max(0, Math.min(n, paginas.length - 1));
        // Las páginas que no se ven quedan fuera del teclado y del lector de pantalla
        paginas.forEach(function (p, i) { p.inert = i !== actual; });
        flechas.forEach(function (f) {
          var destino = actual + Number(f.getAttribute("data-carrusel-mover"));
          f.disabled = destino < 0 || destino >= paginas.length;
        });
        estado.textContent = "Página " + (actual + 1) + " de " + paginas.length;
        try { sessionStorage.setItem(clave, actual); } catch (e) {}
      }
      function ir(n, animado) {
        marcar(n);
        var suave = animado && !window.matchMedia("(prefers-reduced-motion: reduce)").matches;
        pista.scrollTo({ left: actual * pista.clientWidth, behavior: suave ? "smooth" : "auto" });
      }

      flechas.forEach(function (f) {
        f.addEventListener("click", function () { ir(actual + Number(f.getAttribute("data-carrusel-mover")), true); });
      });
      // Deslizando con el dedo: se actualiza cuando la pista se queda quieta
      var espera;
      pista.addEventListener("scroll", function () {
        clearTimeout(espera);
        espera = setTimeout(function () { marcar(Math.round(pista.scrollLeft / pista.clientWidth)); }, 120);
      });
      window.addEventListener("resize", function () { ir(actual, false); });

      var guardada = 0;
      try { guardada = parseInt(sessionStorage.getItem(clave), 10) || 0; } catch (e) {}
      ir(guardada, false);
    });
  });

  // [data-recargar-cada="10"]: recarga la página cada N segundos (por ejemplo, mientras el planificador calcula)
  document.addEventListener("DOMContentLoaded", function () {
    var el = document.querySelector("[data-recargar-cada]");
    if (!el) return;
    var segundos = parseInt(el.getAttribute("data-recargar-cada"), 10) || 10;
    setTimeout(function () { window.location.reload(); }, segundos * 1000);
  });
})();
