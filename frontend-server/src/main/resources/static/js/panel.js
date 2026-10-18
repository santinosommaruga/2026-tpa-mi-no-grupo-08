/* ============================================================
   DonaTrack · Interacciones de los paneles (admin, donante, entidad)
   y de las páginas públicas del maquetado (legal, registro, mapa).
   - Drawer de navegación en móvil
   - Modales accesibles (Escape, click en backdrop, foco)
   - Toasts no intrusivos (aria-live)
   - Tabs WAI-ARIA
   - Skeleton screens / spinners para latencias simuladas (>300 ms)
   - Ayudas menores de formularios
   La landing y el login usan app.js.
   ============================================================ */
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

  /* ---------- Drawer móvil ---------- */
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

  /* ---------- Toasts ---------- */
  var region = document.querySelector(".toast-region");
  if (!region) {
    region = document.createElement("div");
    region.className = "toast-region";
    region.setAttribute("aria-live", "polite");
    document.body.appendChild(region);
  }

  window.showToast = function (message, type) {
    var toast = document.createElement("div");
    toast.className = "toast " + (type || "success");
    toast.setAttribute("role", "status");
    var icons = { success: "✓", error: "⚠", info: "ℹ" };
    toast.innerHTML =
      '<span aria-hidden="true">' + (icons[type] || icons.success) + "</span>" +
      "<p style=\"margin:0\">" + message + "</p>" +
      '<button type="button" class="t-close" aria-label="Cerrar notificación">✕</button>';
    toast.querySelector(".t-close").addEventListener("click", function () {
      toast.remove();
    });
    region.appendChild(toast);
    window.setTimeout(function () { toast.remove(); }, 6000);
  };

  /* Disparadores declarativos: data-toast="mensaje" data-toast-type="success" */
  document.addEventListener("click", function (e) {
    var el = e.target.closest("[data-toast]");
    if (!el) return;
    if (el.tagName === "A" && el.getAttribute("href") === "#") e.preventDefault();
    var spin = el.hasAttribute("data-spin");
    if (spin && el.classList.contains("btn")) {
      el.classList.add("is-loading");
      el.setAttribute("aria-busy", "true");
      window.setTimeout(function () {
        el.classList.remove("is-loading");
        el.removeAttribute("aria-busy");
        window.showToast(el.getAttribute("data-toast"), el.getAttribute("data-toast-type") || "success");
      }, 700);
    } else {
      window.showToast(el.getAttribute("data-toast"), el.getAttribute("data-toast-type") || "success");
    }
  });

  /* ---------- Modales ---------- */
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

  /* Relleno dinámico de modales: data-fill-<clave> en el disparador
     completa el elemento [data-slot="<clave>"] dentro del modal.
     En inputs/selects asigna value; en el resto, texto. data-badge
     actualiza la clase del slot marcado con data-slot-badge. */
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
      if (slot.hasAttribute("data-slot-badge") && opener.hasAttribute("data-badge")) {
        slot.className = "badge " + opener.getAttribute("data-badge");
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

  /* Confirmación dentro de modal: cierra + toast */
  document.addEventListener("click", function (e) {
    var btn = e.target.closest("[data-modal-confirm]");
    if (!btn) return;
    var bd = btn.closest(".modal-backdrop");
    btn.classList.add("is-loading");
    btn.setAttribute("aria-busy", "true");
    window.setTimeout(function () {
      btn.classList.remove("is-loading");
      btn.removeAttribute("aria-busy");
      if (bd) closeModal(bd);
      window.showToast(btn.getAttribute("data-modal-confirm"), btn.getAttribute("data-toast-type") || "success");
    }, 800);
  });

  /* ---------- Tabs (WAI-ARIA) ---------- */
  document.querySelectorAll("[role='tablist']").forEach(function (list) {
    var tabs = Array.prototype.slice.call(list.querySelectorAll("[role='tab']"));
    function activate(tab) {
      tabs.forEach(function (t) {
        var selected = t === tab;
        t.setAttribute("aria-selected", String(selected));
        t.tabIndex = selected ? 0 : -1;
        var panel = document.getElementById(t.getAttribute("aria-controls"));
        if (panel) panel.hidden = !selected;
      });
      tab.focus();
    }
    tabs.forEach(function (tab) {
      tab.addEventListener("click", function () { activate(tab); });
      tab.addEventListener("keydown", function (e) {
        var i = tabs.indexOf(tab);
        if (e.key === "ArrowRight") { e.preventDefault(); activate(tabs[(i + 1) % tabs.length]); }
        if (e.key === "ArrowLeft")  { e.preventDefault(); activate(tabs[(i - 1 + tabs.length) % tabs.length]); }
        if (e.key === "Home") { e.preventDefault(); activate(tabs[0]); }
        if (e.key === "End")  { e.preventDefault(); activate(tabs[tabs.length - 1]); }
      });
    });
  });

  /* ---------- Skeleton screens (carga simulada) ---------- */
  document.querySelectorAll("[data-skeleton]").forEach(function (wrap) {
    var skeleton = wrap.querySelector(".skeleton");
    var content = wrap.querySelector(".lazy-content");
    if (!skeleton || !content) return;
    content.setAttribute("data-loading", "true");
    skeleton.hidden = false;
    window.setTimeout(function () {
      skeleton.hidden = true;
      content.removeAttribute("data-loading");
    }, Number(wrap.getAttribute("data-skeleton")) || 900);
  });

  /* ---------- Inputs de archivo: feedback del nombre (delegado,
     también funciona en bloques de bienes clonados) ---------- */
  document.addEventListener("change", function (e) {
    var input = e.target.closest(".dropzone input[type='file']");
    if (!input) return;
    var out = document.querySelector(input.getAttribute("data-output") || "");
    var names = Array.prototype.map.call(input.files, function (f) { return f.name; }).join(", ");
    if (out) out.textContent = names ? "Seleccionado: " + names : "";
    if (names) window.showToast("Archivo agregado: " + names, "info");
  });

  /* ---------- Zoom de los mapas (+ / − / centrar) ---------- */
  var MAPA_W = 1269, MAPA_H = 952; // tamaño natural de img/mapa-gta.jpg
  document.querySelectorAll(".map-zoom").forEach(function (ctrl) {
    var frame = ctrl.closest(".map-frame");
    if (!frame) return;
    function applyZoom() {
      // Siempre se fija un tamaño explícito equivalente a "cover" × zoom.
      // (Resetear a "" haría caer el background-size en el de la clase base.)
      var z = parseFloat(frame.dataset.zoom || "1");
      var s = Math.max(frame.clientWidth / MAPA_W, frame.clientHeight / MAPA_H) * z;
      frame.style.backgroundSize = Math.round(MAPA_W * s) + "px " + Math.round(MAPA_H * s) + "px";
    }
    ctrl.querySelectorAll("button").forEach(function (btn) {
      btn.addEventListener("click", function () {
        var label = btn.getAttribute("aria-label") || "";
        var z = parseFloat(frame.dataset.zoom || "1");
        if (label.indexOf("Acercar") === 0) z = Math.min(4, z * 1.5);
        else if (label.indexOf("Alejar") === 0) z = Math.max(1, z / 1.5);
        else z = 1;
        frame.dataset.zoom = String(z);
        applyZoom();
      });
    });
    window.addEventListener("resize", applyZoom);
  });

  /* ---------- Bienes repetibles: agregar / quitar bloques ---------- */
  document.addEventListener("click", function (e) {
    var btn = e.target.closest("[data-add-bien]");
    if (!btn) return;
    var container = document.querySelector(btn.getAttribute("data-add-bien"));
    if (!container) return;
    var blocks = container.querySelectorAll(".bien-block");
    var last = blocks[blocks.length - 1];
    var n = blocks.length + 1;
    var clone = last.cloneNode(true);
    // los selects/fechas personalizados clonados pierden sus listeners:
    // se restaura el control nativo y se vuelve a mejorar al final
    clone.querySelectorAll(".dt-wrap").forEach(function (w) {
      var nativo = w.querySelector("select, input");
      if (nativo) {
        nativo.hidden = false;
        if (nativo.tagName === "SELECT" && /-native$/.test(nativo.id)) nativo.id = nativo.id.replace(/-native$/, "");
        if (nativo.classList.contains("dt-date-input")) {
          nativo.classList.remove("dt-date-input");
          nativo.readOnly = false;
          nativo.type = "date";
          nativo.removeAttribute("aria-haspopup");
          nativo.removeAttribute("aria-expanded");
        }
        w.parentNode.insertBefore(nativo, w);
      }
      w.remove();
    });
    // ids únicos para mantener la asociación label/for y aria-describedby
    clone.querySelectorAll("[id]").forEach(function (el) {
      var viejo = el.id, nuevo = viejo + "-b" + n;
      el.id = nuevo;
      var lab = clone.querySelector('label[for="' + viejo + '"]');
      if (lab) lab.setAttribute("for", nuevo);
      var desc = clone.querySelector('[aria-describedby="' + viejo + '"]');
      if (desc) desc.setAttribute("aria-describedby", nuevo);
    });
    clone.querySelectorAll("[data-output]").forEach(function (el) {
      el.setAttribute("data-output", el.getAttribute("data-output") + "-b" + n);
    });
    clone.querySelectorAll("input").forEach(function (el) {
      el.value = el.type === "number" ? (el.min || "1") : "";
    });
    clone.querySelectorAll("select").forEach(function (el) { el.selectedIndex = 0; });
    clone.querySelectorAll("textarea").forEach(function (el) { el.value = ""; });
    clone.querySelectorAll("p[aria-live]").forEach(function (el) { el.textContent = ""; });
    var titulo = clone.querySelector(".bien-head h3");
    if (titulo) titulo.textContent = "Bien " + n;
    var head = clone.querySelector(".bien-head");
    if (head && !head.querySelector("[data-remove-bien]")) {
      var rm = document.createElement("button");
      rm.type = "button";
      rm.className = "btn btn-danger-outline btn-sm";
      rm.setAttribute("data-remove-bien", "");
      rm.textContent = "✕ Quitar bien";
      head.appendChild(rm);
    }
    last.insertAdjacentElement("afterend", clone);
    clone.querySelectorAll("select.input").forEach(enhanceSelect);
    clone.querySelectorAll('input[type="date"]').forEach(enhanceDate);
    clone.scrollIntoView({ behavior: "smooth", block: "center" });
    window.showToast("Se agregó el Bien " + n + " a la carga.", "success");
  });
  document.addEventListener("click", function (e) {
    var rm = e.target.closest("[data-remove-bien]");
    if (!rm) return;
    rm.closest(".bien-block").remove();
    window.showToast("Se quitó el bien de la carga.", "info");
  });

  /* ---------- Notificaciones: marcar leída (demo) ---------- */
  document.addEventListener("click", function (e) {
    var btn = e.target.closest("[data-mark-read]");
    if (!btn) return;
    var item = btn.closest(".notif");
    if (item) {
      var read = item.classList.toggle("is-read");
      btn.textContent = read ? "Marcar como no leída" : "Marcar como leída";
      window.showToast(read ? "Notificación marcada como leída." : "Notificación marcada como no leída.", "info");
    }
  });
  document.addEventListener("click", function (e) {
    var all = e.target.closest("[data-mark-all-read]");
    if (!all) return;
    document.querySelectorAll(".notif").forEach(function (n) {
      n.classList.add("is-read");
      var b = n.querySelector("[data-mark-read]");
      if (b) b.textContent = "Marcar como no leída";
    });
    window.showToast("Todas las notificaciones fueron marcadas como leídas.", "success");
  });

  /* ============================================================
     SELECT PERSONALIZADO Y DATE PICKER (componentes reutilizables)
     Mejora progresiva: reemplazan a todos los <select class="input">
     e <input type="date"> del sitio manteniendo el control nativo
     oculto para conservar la semántica del formulario.
     ============================================================ */
  var dtAbierto = null; // popup abierto actualmente

  function dtCerrarAbierto() {
    if (dtAbierto) { dtAbierto.close(); dtAbierto = null; }
  }
  document.addEventListener("click", function (e) {
    if (dtAbierto && !e.target.closest(".dt-wrap")) dtCerrarAbierto();
  });
  document.addEventListener("keydown", function (e) {
    if (e.key === "Escape" && dtAbierto) {
      var t = dtAbierto.trigger;
      dtCerrarAbierto();
      t.focus();
    }
  });

  /* ---------- Select personalizado (combobox + listbox) ---------- */
  function enhanceSelect(sel) {
    if (sel.closest(".dt-wrap")) return; // ya mejorado
    var wrap = document.createElement("div");
    wrap.className = "dt-wrap";
    if (sel.getAttribute("style")) {
      wrap.setAttribute("style", sel.getAttribute("style"));
      sel.removeAttribute("style");
    }
    sel.parentNode.insertBefore(wrap, sel);
    wrap.appendChild(sel);
    sel.hidden = true;

    var btn = document.createElement("button");
    btn.type = "button";
    btn.className = "input dt-btn";
    btn.setAttribute("role", "combobox");
    btn.setAttribute("aria-haspopup", "listbox");
    btn.setAttribute("aria-expanded", "false");
    if (sel.id) { btn.id = sel.id; sel.id = sel.id + "-native"; }
    if (sel.hasAttribute("aria-describedby")) btn.setAttribute("aria-describedby", sel.getAttribute("aria-describedby"));
    if (sel.hasAttribute("title")) btn.setAttribute("title", sel.getAttribute("title"));
    btn.innerHTML = '<span class="dt-value"></span>';
    wrap.appendChild(btn);

    var pop = document.createElement("div");
    pop.className = "dt-pop";
    pop.hidden = true;
    var list = document.createElement("ul");
    list.className = "dt-list";
    list.setAttribute("role", "listbox");
    pop.appendChild(list);
    wrap.appendChild(pop);

    function sincronizar() {
      var opt = sel.options[sel.selectedIndex];
      btn.querySelector(".dt-value").textContent = opt ? opt.textContent : "";
    }
    sel._dtSync = sincronizar;

    function elegir(i) {
      sel.selectedIndex = i;
      sel.dispatchEvent(new Event("change", { bubbles: true }));
      sincronizar();
      cerrar();
      btn.focus();
    }
    function construir() {
      list.innerHTML = "";
      Array.prototype.forEach.call(sel.options, function (opt, i) {
        var li = document.createElement("li");
        li.className = "dt-option";
        li.setAttribute("role", "option");
        li.tabIndex = -1;
        li.setAttribute("aria-selected", String(i === sel.selectedIndex));
        li.textContent = opt.textContent;
        li.addEventListener("click", function () { elegir(i); });
        li.addEventListener("keydown", function (e) {
          var items = list.children;
          if (e.key === "ArrowDown") { e.preventDefault(); (items[i + 1] || items[0]).focus(); }
          else if (e.key === "ArrowUp") { e.preventDefault(); (items[i - 1] || items[items.length - 1]).focus(); }
          else if (e.key === "Home") { e.preventDefault(); items[0].focus(); }
          else if (e.key === "End") { e.preventDefault(); items[items.length - 1].focus(); }
          else if (e.key === "Enter" || e.key === " ") { e.preventDefault(); elegir(i); }
          else if (e.key === "Tab") { cerrar(); }
        });
        list.appendChild(li);
      });
    }
    function abrir() {
      dtCerrarAbierto();
      construir();
      pop.hidden = false;
      btn.setAttribute("aria-expanded", "true");
      dtAbierto = { trigger: btn, close: cerrar };
      var actual = list.children[sel.selectedIndex] || list.children[0];
      if (actual) actual.focus();
    }
    function cerrar() {
      pop.hidden = true;
      btn.setAttribute("aria-expanded", "false");
      if (dtAbierto && dtAbierto.trigger === btn) dtAbierto = null;
    }
    btn.addEventListener("click", function () { pop.hidden ? abrir() : cerrar(); });
    btn.addEventListener("keydown", function (e) {
      if (e.key === "ArrowDown" || e.key === "ArrowUp") { e.preventDefault(); abrir(); }
    });
    sincronizar();
  }

  /* ---------- Date picker personalizado ---------- */
  var DT_MESES = ["enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"];
  var DT_DIAS = ["lu", "ma", "mi", "ju", "vi", "sá", "do"];
  function dtPad(n) { return (n < 10 ? "0" : "") + n; }
  function dtFormatear(d) { return dtPad(d.getDate()) + "/" + dtPad(d.getMonth() + 1) + "/" + d.getFullYear(); }
  function dtParsear(v) {
    var m = /^(\d{4})-(\d{2})-(\d{2})$/.exec(v);
    if (m) return new Date(+m[1], +m[2] - 1, +m[3]);
    m = /^(\d{2})\/(\d{2})\/(\d{4})$/.exec(v);
    if (m) return new Date(+m[3], +m[2] - 1, +m[1]);
    return null;
  }

  function enhanceDate(input) {
    if (input.closest(".dt-wrap")) return;
    var wrap = document.createElement("div");
    wrap.className = "dt-wrap";
    if (input.getAttribute("style")) {
      wrap.setAttribute("style", input.getAttribute("style"));
      input.removeAttribute("style");
    }
    input.parentNode.insertBefore(wrap, input);
    wrap.appendChild(input);
    input.type = "text";
    input.readOnly = true;
    input.classList.add("dt-date-input");
    input.setAttribute("aria-haspopup", "dialog");
    input.setAttribute("aria-expanded", "false");
    if (!input.placeholder) input.placeholder = "dd/mm/aaaa";
    var inicial = dtParsear(input.value);
    if (inicial) input.value = dtFormatear(inicial);
    input._dtSync = function () {
      var d = dtParsear(input.value);
      input.value = d ? dtFormatear(d) : "";
    };

    var pop = document.createElement("div");
    pop.className = "dt-pop dt-cal";
    pop.hidden = true;
    pop.setAttribute("role", "dialog");
    pop.setAttribute("aria-label", "Elegir fecha");
    wrap.appendChild(pop);
    var vista; // primer día del mes visible

    function render() {
      var seleccionada = dtParsear(input.value);
      var hoy = new Date();
      var y = vista.getFullYear(), mo = vista.getMonth();
      var html = '<div class="dt-cal-head">'
        + '<span class="dt-cal-title" aria-live="polite">' + DT_MESES[mo] + " de " + y + "</span>"
        + '<button type="button" class="dt-cal-nav" data-nav="-1" aria-label="Mes anterior">↑</button>'
        + '<button type="button" class="dt-cal-nav" data-nav="1" aria-label="Mes siguiente">↓</button>'
        + '</div><div class="dt-cal-grid">';
      DT_DIAS.forEach(function (d) { html += '<span class="dt-cal-dow" aria-hidden="true">' + d + ".</span>"; });
      var offset = (new Date(y, mo, 1).getDay() + 6) % 7; // semana desde lunes
      var inicio = new Date(y, mo, 1 - offset);
      for (var i = 0; i < 42; i++) {
        var d = new Date(inicio.getFullYear(), inicio.getMonth(), inicio.getDate() + i);
        var fuera = d.getMonth() !== mo;
        var esSel = seleccionada && d.toDateString() === seleccionada.toDateString();
        var esHoy = d.toDateString() === hoy.toDateString();
        html += '<button type="button" class="dt-cal-day' + (fuera ? " is-outside" : "") + (esHoy ? " is-today" : "") + '"'
          + ' data-date="' + d.getFullYear() + "-" + dtPad(d.getMonth() + 1) + "-" + dtPad(d.getDate()) + '"'
          + ' aria-pressed="' + (esSel ? "true" : "false") + '"'
          + ' aria-label="' + d.getDate() + " de " + DT_MESES[d.getMonth()] + " de " + d.getFullYear() + '">'
          + d.getDate() + "</button>";
      }
      html += '</div><div class="dt-cal-foot">'
        + '<button type="button" class="btn btn-ghost btn-sm" data-cal="borrar">Borrar</button>'
        + '<button type="button" class="btn btn-ghost btn-sm" data-cal="hoy">Hoy</button></div>';
      pop.innerHTML = html;
    }
    function abrir() {
      dtCerrarAbierto();
      var base = dtParsear(input.value) || new Date();
      vista = new Date(base.getFullYear(), base.getMonth(), 1);
      render();
      pop.hidden = false;
      input.setAttribute("aria-expanded", "true");
      dtAbierto = { trigger: input, close: cerrar };
      var primero = pop.querySelector(".dt-cal-nav");
      if (primero) primero.focus();
    }
    function cerrar() {
      pop.hidden = true;
      input.setAttribute("aria-expanded", "false");
      if (dtAbierto && dtAbierto.trigger === input) dtAbierto = null;
    }
    input.addEventListener("click", function () { pop.hidden ? abrir() : cerrar(); });
    input.addEventListener("keydown", function (e) {
      if (e.key === "Enter" || e.key === " " || e.key === "ArrowDown") { e.preventDefault(); abrir(); }
    });
    pop.addEventListener("click", function (e) {
      var nav = e.target.closest("[data-nav]");
      if (nav) {
        vista = new Date(vista.getFullYear(), vista.getMonth() + Number(nav.getAttribute("data-nav")), 1);
        render();
        return;
      }
      var dia = e.target.closest("[data-date]");
      if (dia) {
        input.value = dtFormatear(dtParsear(dia.getAttribute("data-date")));
        cerrar();
        input.focus();
        return;
      }
      var accion = e.target.closest("[data-cal]");
      if (accion) {
        input.value = accion.getAttribute("data-cal") === "hoy" ? dtFormatear(new Date()) : "";
        cerrar();
        input.focus();
      }
    });
  }

  /* Inicialización + resincronización al resetear formularios */
  document.querySelectorAll("select.input").forEach(enhanceSelect);
  document.querySelectorAll('input[type="date"]').forEach(enhanceDate);
  document.addEventListener("reset", function (e) {
    window.setTimeout(function () {
      e.target.querySelectorAll("select.input, .dt-date-input").forEach(function (el) {
        if (el._dtSync) el._dtSync();
      });
    }, 0);
  }, true);

  /* ---------- Popups del mapa (demo) ---------- */
  document.querySelectorAll("[data-popup-target]").forEach(function (marker) {
    marker.addEventListener("click", function () {
      var frame = marker.closest(".map-frame");
      var popup = document.querySelector(marker.getAttribute("data-popup-target"));
      if (!frame || !popup) return;
      frame.querySelectorAll(".map-popup").forEach(function (p) {
        if (p !== popup) p.hidden = true;
      });
      popup.hidden = !popup.hidden;
    });
  });
  document.querySelectorAll(".map-popup [data-popup-close]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      btn.closest(".map-popup").hidden = true;
    });
  });
})();
