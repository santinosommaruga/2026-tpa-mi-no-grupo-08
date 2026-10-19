/* DonaTrack · Interacciones del Panel Interno */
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
})();
