/* ============================================================
   DonaTrack · Script de Internacionalización (i18n), Tema y Telemetría
   Archivo: resources/static/js/app.js
   ============================================================ */

(function (window, document) {
  'use strict';

  // ============================================================
  // 1. DICCIONARIO BILINGÜE COMPLETO (Español / Inglés)
  // ============================================================
  var translations = {
    es: {
      skip_link: "Saltar al contenido principal",
      nav_delivered: "Ver donaciones entregadas",
      nav_donations_on_way: "Ver donaciones en camino",
      nav_register: "Registrarse",
      nav_login: "Iniciar sesión",
      nav_panel: "Ir a mi panel",
      nav_main_aria: "Navegación principal",
      aria_main_nav: "Navegación principal",
      lang_btn_aria: "Seleccionar idioma de la aplicación",
      aria_lang_btn: "Seleccionar idioma de la aplicación",
      theme_toggle_aria: "Cambiar modo oscuro o claro",
      aria_theme_toggle: "Cambiar modo oscuro o claro",

      hero_title: "Conectamos donaciones con quienes más lo necesitan",
      hero_desc: "DonaTrack es la plataforma de UTN Solidaria para gestionar, rastrear y dar transparencia a cada donación, desde el depósito hasta la entidad beneficiaria.",
      hero_sub: "DonaTrack es la plataforma de UTN Solidaria para gestionar, rastrear y dar transparencia a cada donación, desde el depósito hasta la entidad beneficiaria.",
      hero_btn_donor: "Registrarme como donante",
      hero_btn_entity: "Soy una entidad beneficiaria",
      hero_btn_map: "Ver donaciones en camino",

      stats_section_aria: "Impacto de la plataforma",
      stat_delivered: "Donaciones entregadas",
      stat_entities: "Entidades beneficiarias",
      stat_donors: "Donantes activos",
      stat_this_month: "Donaciones este mes",

      featured_title: "Donaciones destacadas del último mes",
      featured_sub: "Estas son algunas de las donaciones entregadas recientemente. Hacé clic en “Ver fotos” para ver más detalles.",
      card_view_photos: "Ver fotos",
      aria_card_photos: "Abre el mapa con el detalle de esta entrega",

      map_title: "Donaciones en camino",
      map_sub: "Visualizá dónde se encuentran las donaciones en camino en tiempo real. Hacé clic en un marcador para ver los detalles.",
      map_interactive_title: "Mapa interactivo de donaciones entregadas",
      map_interactive_hint: "Cada marcador representa una entrega realizada",
      map_full: "Ver mapa completo",
      map_link_full: "Ver mapa completo →",
      aria_map_link: "Abrir el mapa interactivo de donaciones en camino",
      map_scroll_hint: "Hacé clic para interactuar con el mapa",
      truck_in_transit: "Camión en camino",
      destacadas_empty_title: "Aún no se han realizado donaciones",
      destacadas_empty_desc: "Sé el primero en colaborar para que las donaciones comiencen a llegar a quienes más lo necesitan.",
      destacadas_empty_btn: "Registrarme como donante",
      carousel_prev_aria: "Donación anterior",
      carousel_next_aria: "Siguiente donación",

      participate_title: "¿Cómo querés participar?",
      participate_sub: "Accedé según tu rol en la plataforma.",
      role_donor_title: "Soy donante",
      role_donor_desc: "Registrate para hacer donaciones, seguir su estado y ver tu impacto en la comunidad.",
      role_donor_btn: "Registrarme como donante",
      role_entity_title: "Soy entidad beneficiaria",
      role_entity_desc: "Registrá tu organización para recibir donaciones y declarar tus necesidades materiales.",
      role_entity_btn: "Registrar mi organización",
      role_account_title: "Ya tengo cuenta",
      role_account_desc: "Iniciá sesión como donante, entidad beneficiaria o administrador del sistema.",
      role_account_btn: "Iniciar sesión",

      footer_copy: "© 2026 DonaTrack · UTN Solidaria · FRBA",
      login_back_home: "← Volver al inicio",
      auth_welcome_desc: "Tu participación hace la diferencia. Iniciá sesión para ver el estado de tus donaciones, seguir las entregas en el mapa y mucho más.",
      login_title: "Iniciar sesión",
      login_subtitle: "Seleccioná tu perfil para acceder",
      profile_donor: "Donante",
      profile_entity: "Entidad",
      profile_admin: "Admin",
      profile_legend: "Perfil de acceso",
      login_label_user: "Usuario / Correo electrónico",
      login_label_pass: "Contraseña",
      login_remember: "Recordarme",
      login_forgot: "¿Olvidaste tu contraseña?",
      login_btn: "Iniciar sesión →",
      login_or_continue: "O continuar con",
      login_no_account: "¿No tenés cuenta?",
      login_register_link: "Registrate",
      alert_bad_credentials: "Usuario o contraseña incorrectos.",
      alert_unauthorized: "Iniciá sesión para acceder a este recurso.",
      alert_logout: "Ha cerrado sesión correctamente.",
      auth_welcome_title: "Inicio de sesión",
      login_label_email: "Correo electrónico",
      menu_profile: "Mi panel",
      menu_logout: "Cerrar sesión",
      user_menu_aria: "Menú de usuario",
      footer_legal: "Información legal",
      footer_privacy: "Política de privacidad",
      footer_terms: "Términos de uso",
      aria_footer_nav: "Información legal y términos",

      // Registro
      register_aside_title: "Sumate a DonaTrack",
      register_aside_desc: "Registrate y empezá a hacer la diferencia. Tu donación puede cambiar la realidad de muchas familias.",
      register_benefit1_title: "Seguí tus donaciones",
      register_benefit1_desc: "Rastreá el estado de cada donación en tiempo real.",
      register_benefit2_title: "Ganá insignias",
      register_benefit2_desc: "Completá misiones y subí de categoría como donante.",
      register_benefit3_title: "Recibí notificaciones",
      register_benefit3_desc: "Enterate cuando tu donación llegue a destino.",
      register_benefit4_title: "Seguí la entrega en el mapa",
      register_benefit4_desc: "Mirá en tiempo real el recorrido del camión.",
      register_title: "Crear cuenta",
      register_subtitle: "Completá los datos según tu tipo de perfil.",
      register_tab_donor: "Persona donante",
      register_tab_entity: "Entidad beneficiaria",
      register_tablist_aria: "Tipo de perfil",
      register_person_human: "Persona Humana",
      register_person_legal: "Persona Jurídica",
      register_already_account: "¿Ya tenés cuenta?",
      register_login_link: "Iniciá sesión",
      register_btn_donor: "＋ Registrarme",
      register_btn_entity: "＋ Registrar mi organización",
      register_contact_title: "Medios de contacto",
      register_banner_existing: "Si ya tenés usuario, iniciá sesión en lugar de registrarte nuevamente.",
      register_banner_entity_desc: "Las entidades beneficiarias son organizaciones sin fines de lucro (escuelas rurales, comedores, espacios de tutoría, entre otros) que se registran para recibir donaciones.",
    },

    en: {
      skip_link: "Skip to main content",
      nav_delivered: "View delivered donations",
      nav_donations_on_way: "View donations on the way",
      nav_register: "Register",
      nav_login: "Log in",
      nav_panel: "Go to my dashboard",
      nav_main_aria: "Main navigation",
      aria_main_nav: "Main navigation",
      lang_btn_aria: "Select application language",
      aria_lang_btn: "Select application language",
      theme_toggle_aria: "Toggle dark or light mode",
      aria_theme_toggle: "Toggle dark or light mode",

      hero_title: "Connecting donations with those who need them most",
      hero_desc: "DonaTrack is UTN Solidaria's platform to manage, track, and bring transparency to every donation, from warehouse to beneficiary organization.",
      hero_sub: "DonaTrack is UTN Solidaria's platform to manage, track, and bring transparency to every donation, from warehouse to beneficiary organization.",
      hero_btn_donor: "Register as a donor",
      hero_btn_entity: "I am a beneficiary organization",
      hero_btn_map: "View donations on the way",

      stats_section_aria: "Platform impact metrics",
      stat_delivered: "Donations delivered",
      stat_entities: "Beneficiary entities",
      stat_donors: "Active donors",
      stat_this_month: "Donations this month",

      featured_title: "Featured donations of the last month",
      featured_sub: "These are some of the recently delivered donations. Click “View photos” to see more details.",
      card_view_photos: "View photos",
      aria_card_photos: "Opens the map with details of this delivery",

      map_title: "Donations on the way",
      map_sub: "See where donations on the way are located in real time. Click on a marker to view details.",
      map_interactive_title: "Interactive map of donations on the way",
      map_interactive_hint: "Each marker represents an active delivery in transit",
      map_full: "View full map",
      map_link_full: "View full map →",
      aria_map_link: "Open the full interactive map of donations on the way",
      map_scroll_hint: "Click to interact with the map",
      truck_in_transit: "Truck on the way",
      destacadas_empty_title: "No donations have been made yet",
      destacadas_empty_desc: "Be the first to collaborate so donations start reaching those who need them most.",
      destacadas_empty_btn: "Register as a donor",
      carousel_prev_aria: "Previous donation",
      carousel_next_aria: "Next donation",

      participate_title: "How would you like to participate?",
      participate_sub: "Access according to your role on the platform.",
      role_donor_title: "I am a donor",
      role_donor_desc: "Register to make donations, track their status, and see your community impact.",
      role_donor_btn: "Register as a donor",
      role_entity_title: "I am a beneficiary organization",
      role_entity_desc: "Register your organization to receive donations and state your material needs.",
      role_entity_btn: "Register my organization",
      role_account_title: "I already have an account",
      role_account_desc: "Log in as a donor, beneficiary organization, or system administrator.",
      role_account_btn: "Log in",

      footer_copy: "© 2026 DonaTrack · UTN Solidaria · FRBA",
      login_back_home: "← Back to home",
      auth_welcome_desc: "Your involvement makes a difference. Log in to track your donations, follow deliveries on the map, and more.",
      login_title: "Log in",
      login_subtitle: "Select your profile to continue",
      profile_donor: "Donor",
      profile_entity: "Entity",
      profile_admin: "Admin",
      profile_legend: "Access profile",
      login_label_user: "Username / Email",
      login_label_pass: "Password",
      login_remember: "Remember me",
      login_forgot: "Forgot your password?",
      login_btn: "Log in →",
      login_or_continue: "Or continue with",
      login_no_account: "Don't have an account?",
      login_register_link: "Sign up",
      alert_bad_credentials: "Invalid username or password.",
      alert_unauthorized: "Please log in to access this resource.",
      alert_logout: "You have been logged out successfully.",
      auth_welcome_title: "Log in",
      login_label_email: "Email address",
      menu_profile: "My dashboard",
      menu_logout: "Log out",
      user_menu_aria: "User menu",
      footer_legal: "Legal information",
      footer_privacy: "Privacy policy",
      footer_terms: "Terms of use",
      aria_footer_nav: "Legal information and terms",

      // Registration
      register_aside_title: "Join DonaTrack",
      register_aside_desc: "Sign up and start making a difference. Your donation can change the reality of many families.",
      register_benefit1_title: "Track your donations",
      register_benefit1_desc: "Track the status of each donation in real time.",
      register_benefit2_title: "Earn badges",
      register_benefit2_desc: "Complete missions and level up as a donor.",
      register_benefit3_title: "Receive notifications",
      register_benefit3_desc: "Find out when your donation reaches its destination.",
      register_benefit4_title: "Follow delivery on the map",
      register_benefit4_desc: "Watch the truck route in real time.",
      register_title: "Create account",
      register_subtitle: "Fill in the details according to your profile type.",
      register_tab_donor: "Donor",
      register_tab_entity: "Beneficiary entity",
      register_tablist_aria: "Profile type",
      register_person_human: "Individual",
      register_person_legal: "Legal entity",
      register_already_account: "Already have an account?",
      register_login_link: "Log in",
      register_btn_donor: "＋ Register",
      register_btn_entity: "＋ Register my organization",
      register_contact_title: "Contact methods",
      register_banner_existing: "If you already have an account, log in instead of signing up again.",
      register_banner_entity_desc: "Beneficiary entities are non-profit organizations (rural schools, soup kitchens, tutoring spaces, etc.) that register to receive donations.",
    }
  };

  // Banderas vectoriales en SVG (Evita que Windows muestre letras AR o GB en vez de banderas)
  var SVG_FLAG_ES = '<svg class="flag-icon" viewBox="0 0 60 40" width="20" height="14" aria-hidden="true" style="border-radius:2px;vertical-align:middle;box-shadow:0 0 1px rgba(0,0,0,0.4);display:inline-block"><rect width="60" height="40" rx="2" fill="#74acdf"/><rect y="13.33" width="60" height="13.33" fill="#ffffff"/><circle cx="30" cy="20" r="4.5" fill="#f6b40e"/><circle cx="30" cy="20" r="2.5" fill="#855416"/></svg>';

  var SVG_FLAG_EN = '<svg class="flag-icon" viewBox="0 0 60 40" width="20" height="14" aria-hidden="true" style="border-radius:2px;vertical-align:middle;box-shadow:0 0 1px rgba(0,0,0,0.4);display:inline-block"><clipPath id="uk-clip-global"><rect width="60" height="40" rx="2"/></clipPath><g clip-path="url(#uk-clip-global)"><path d="M0,0 v40 h60 v-40 z" fill="#012169"/><path d="M0,0 L60,40 M60,0 L0,40" stroke="#fff" stroke-width="8"/><path d="M0,0 L60,40 M60,0 L0,40" stroke="#c8102e" stroke-width="4"/><path d="M30,0 v40 M0,20 h60" stroke="#fff" stroke-width="12"/><path d="M30,0 v40 M0,20 h60" stroke="#c8102e" stroke-width="7"/></g></svg>';

  // ============================================================
  // 2. GESTIÓN DE IDIOMA (i18n)
  // ============================================================
  function getStoredLang() {
    try {
      return localStorage.getItem('dt-lang') || 'es';
    } catch (e) {
      return 'es';
    }
  }

  var currentLang = getStoredLang();

  function applyLanguage(lang) {
    if (!translations[lang]) return;
    currentLang = lang;
    try {
      localStorage.setItem('dt-lang', lang);
    } catch (e) {}

    document.documentElement.lang = lang;

    // El resto de la página (todo lo que no tiene data-i18n) lo traduce traductor.js buscando cada texto
    if (window.Traductor) window.Traductor.cambiarIdioma(lang);

    // Traducir textos con data-i18n
    var i18nElements = document.querySelectorAll('[data-i18n]');
    i18nElements.forEach(function (el) {
      var key = el.getAttribute('data-i18n');
      if (translations[lang] && translations[lang][key]) {
        el.textContent = translations[lang][key];
      }
    });

    // Traducir aria-labels con data-i18n-aria
    var ariaElements = document.querySelectorAll('[data-i18n-aria]');
    ariaElements.forEach(function (el) {
      var key = el.getAttribute('data-i18n-aria');
      if (translations[lang] && translations[lang][key]) {
        el.setAttribute('aria-label', translations[lang][key]);
      }
    });

    // Actualizar bandera gráfica e inicial en el botón principal
    var flagEl = document.getElementById('current-flag');
    var langCodeEl = document.getElementById('current-lang-code');
    var langNameEl = document.getElementById('current-lang-name');

    if (flagEl) {
      flagEl.innerHTML = (lang === 'en') ? SVG_FLAG_EN : SVG_FLAG_ES;
    }
    if (langCodeEl) {
      langCodeEl.textContent = (lang === 'en') ? 'EN' : 'ES';
    }
    if (langNameEl) {
      langNameEl.textContent = (lang === 'en') ? 'English' : 'Español';
    }

    // Actualizar estilos activos en los items del dropdown
    var options = document.querySelectorAll('.dropdown-item[data-lang], .lang-option');
    options.forEach(function (opt) {
      if (opt.getAttribute('data-lang') === lang) {
        opt.classList.add('is-active');
      } else {
        opt.classList.remove('is-active');
      }
    });
  }

  function setLanguage(lang, event) {
    if (event) {
      event.preventDefault();
      event.stopPropagation();
    }
    applyLanguage(lang);
    var langMenu = document.getElementById('lang-menu');
    var langBtn = document.getElementById('lang-btn');
    if (langMenu) {
      langMenu.classList.remove('is-open');
      langMenu.hidden = true;
    }
    if (langBtn) {
      langBtn.setAttribute('aria-expanded', 'false');
    }
  }

  function toggleLangMenu(event) {
    if (event) {
      event.preventDefault();
      event.stopPropagation();
    }
    var langMenu = document.getElementById('lang-menu');
    var langBtn = document.getElementById('lang-btn');
    if (!langMenu) return;

    var isOpen = langMenu.classList.contains('is-open');
    if (isOpen) {
      langMenu.classList.remove('is-open');
      langMenu.hidden = true;
      if (langBtn) langBtn.setAttribute('aria-expanded', 'false');
    } else {
      langMenu.classList.add('is-open');
      langMenu.hidden = false;
      if (langBtn) langBtn.setAttribute('aria-expanded', 'true');
    }
  }

  // ============================================================
  // 3. GESTIÓN DE TEMA (Claro / Oscuro)
  // ============================================================
  function getSystemThemePreference() {
    try {
      if (window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches) {
        return 'dark';
      }
    } catch (e) {}
    return 'light';
  }

  function getStoredTheme() {
    try {
      return localStorage.getItem('dt-theme') || getSystemThemePreference();
    } catch (e) {
      return getSystemThemePreference();
    }
  }

  var currentTheme = getStoredTheme();

  function applyTheme(theme) {
    currentTheme = theme;
    document.documentElement.setAttribute('data-theme', theme);
    if (document.body) {
      document.body.setAttribute('data-theme', theme);
    }
    try {
      localStorage.setItem('dt-theme', theme);
    } catch (e) {}

    var themeIcon = document.getElementById('theme-icon');
    if (themeIcon) {
      themeIcon.textContent = (theme === 'dark') ? '☀️' : '🌙';
    }
  }

  function toggleTheme(event) {
    if (event) {
      event.preventDefault();
      event.stopPropagation();
    }
    var newTheme = (currentTheme === 'dark') ? 'light' : 'dark';
    applyTheme(newTheme);
  }

  // Escuchar cambios de preferencia en el sistema operativo si no hay elección manual
  try {
    if (window.matchMedia) {
      var mediaQuery = window.matchMedia('(prefers-color-scheme: dark)');
      var handler = function (e) {
        try {
          if (!localStorage.getItem('dt-theme')) {
            applyTheme(e.matches ? 'dark' : 'light');
          }
        } catch (err) {}
      };
      if (mediaQuery.addEventListener) {
        mediaQuery.addEventListener('change', handler);
      } else if (mediaQuery.addListener) {
        mediaQuery.addListener(handler);
      }
    }
  } catch (e) {}

  // ============================================================
  // 4. TELEMETRÍA Y VIÑETA DINÁMICA DEL CAMIÓN (Coordenadas Lat / Lng)
  // ============================================================
  /**
   * Proyecta latitud y longitud geográfica al viewport del mapa de Argentina.
   * Límites geográficos aproximados de Argentina (zoom 5):
   * Norte: -21.8° (Jujuy) | Sur: -55.0° (Tierra del Fuego)
   * Oeste: -74.0° (Cordillera) | Este: -53.5° (Misiones)
   */
  /**
   * Proyecta latitud y longitud geográfica al viewport del mapa centrado en Buenos Aires y AMBA.
   * Límites geográficos de la vista (según mapa_final.png):
   * Norte: -34.48° (Villa Adelina, José C. Paz, San Fernando)
   * Sur:   -34.75° (Isidro Casanova, Wilde, Lanús Este)
   * Oeste: -58.80° (Moreno, Merlo)
   * Este:  -58.25° (Costa y Río de la Plata frente a CABA)
   */
  function calcularPorcentajeBuenosAires(lat, lng) {
    var minLat = -34.75; // Sur
    var maxLat = -34.48; // Norte
    var minLng = -58.80; // Oeste
    var maxLng = -58.25; // Este

    var boundedLat = Math.max(minLat, Math.min(maxLat, lat));
    var boundedLng = Math.max(minLng, Math.min(maxLng, lng));

    var topPct = ((maxLat - boundedLat) / (maxLat - minLat)) * 100;
    var leftPct = ((boundedLng - minLng) / (maxLng - minLng)) * 100;

    return {
      top: Math.round(Math.max(6, Math.min(94, topPct))) + '%',
      left: Math.round(Math.max(6, Math.min(94, leftPct))) + '%'
    };
  }
  var calcularPorcentajeArgentina = calcularPorcentajeBuenosAires;

  /**
   * Crea o actualiza la viñeta del camión en el mapa dinámicamente cuando llegan coordenadas reales.
   * Si no se invoca esta función, la viñeta NO se muestra en el mapa.
   * @param {number} lat - Latitud decimal (ej: -34.6037 para Buenos Aires)
   * @param {number} lng - Longitud decimal (ej: -58.3816 para Buenos Aires)
   * @param {string} [textoOpcional] - Etiqueta informativa (ej: 'Camión #1042 · En viaje')
   * @param {boolean} [centrarMapaIframe=false] - Recentra el iframe de Google Maps en el camión
   */
  function actualizarPosicionCamion(lat, lng, textoOpcional, centrarMapaIframe) {
    if (typeof lat !== 'number' || typeof lng !== 'number') {
      console.warn('[DonaTrack] actualizarPosicionCamion requiere latitud y longitud numéricas.');
      return;
    }

    window.camionUltimaPosicion = {
      lat: lat,
      lng: lng,
      texto: textoOpcional || null,
      actualizadoEl: new Date()
    };

    var pos = calcularPorcentajeArgentina(lat, lng);
    var overlay = document.getElementById('map-truck-overlay');
    if (!overlay) return;

    var marker = document.getElementById('truck-sample-marker');
    if (!marker) {
      marker = document.createElement('div');
      marker.id = 'truck-sample-marker';
      marker.className = 'truck-marker-pin';
      marker.style.pointerEvents = 'auto';
      marker.onclick = function () {
        window.location.href = '/mapa-donaciones';
      };
      marker.innerHTML = '<span aria-hidden="true" style="font-size:1.25rem;">🚚</span> <span id="truck-marker-text">' +
          (textoOpcional || 'Camión en camino') + '</span>';
      overlay.appendChild(marker);
    }

    marker.style.left = pos.left;
    marker.style.top = pos.top;
    marker.title = 'Camión en tránsito: ' + lat.toFixed(4) + ', ' + lng.toFixed(4);

    if (textoOpcional) {
      var textEl = document.getElementById('truck-marker-text');
      if (textEl) {
        textEl.textContent = textoOpcional;
      }
    }

    if (centrarMapaIframe) {
      var iframe = document.getElementById('google-map-iframe');
      if (iframe) {
        var host = iframe.src.indexOf('openstreetmap') !== -1 ? 'osm' : 'g';
        if (host === 'osm') {
          var b1 = (lng - 1.5).toFixed(4), b2 = (lat - 1.5).toFixed(4), b3 = (lng + 1.5).toFixed(4), b4 = (lat + 1.5).toFixed(4);
          iframe.src = 'https://www.openstreetmap' + '.org/export/embed.html?bbox=' + b1 + '%2C' + b2 + '%2C' + b3 + '%2C' + b4 + '&layer=mapnik';
        } else {
          iframe.src = 'https://maps.google.com/maps?ll=' + lat + ',' + lng + '&z=12&t=m&output=embed';
        }
      }
    }

    console.info('[DonaTrack] Viñeta del camión actualizada:', { lat: lat, lng: lng, top: pos.top, left: pos.left });
  }


  // ============================================================
  // 4b. PROTECCIÓN DE SCROLL EN MAPA INTERACTIVO
  // ============================================================
  function activarMapaInteractividad(event) {
    var container = document.getElementById('map-frame-container');
    if (container) {
      container.classList.add('is-active');
    }
  }

  function desactivarMapaInteractividad() {
    var container = document.getElementById('map-frame-container');
    if (container) {
      container.classList.remove('is-active');
    }
  }


  // ============================================================

  // ============================================================
  // 3b. GESTIÓN DEL MENÚ DE USUARIO
  // ============================================================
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
      menu.hidden = true;
      if (btn) btn.setAttribute('aria-expanded', 'false');
    } else {
      // Si el menú de idioma está abierto, cerrarlo primero
      var langMenu = document.getElementById('lang-menu');
      if (langMenu) {
        langMenu.classList.remove('is-open');
        langMenu.hidden = true;
      }
      menu.classList.add('is-open');
      menu.hidden = false;
      if (btn) btn.setAttribute('aria-expanded', 'true');
    }
  }

  // 5. CARRUSEL DE DONACIONES DESTACADAS (Dinámico y Responsivo)
  // ============================================================
  var currentCarouselPositions = [];
  // Función que recalcula flechas y puntitos del carrusel que está en pantalla (cambia al actualizarlo)
  var reconstruirCarrusel = null;
  var escuchandoTamanio = false;

  function getCarouselPositions(track, slides) {
    if (!track || !slides || slides.length === 0) return [];
    var maxScroll = Math.max(0, track.scrollWidth - track.clientWidth);
    if (maxScroll <= 5) {
      return []; // Todas las cards entran en la pantalla actual
    }

    var positions = [];
    for (var i = 0; i < slides.length; i++) {
      var pos = slides[i].offsetLeft - track.offsetLeft;
      if (pos < maxScroll - 8) {
        positions.push(pos);
      } else {
        positions.push(maxScroll);
        break;
      }
    }
    return positions;
  }

  function carouselPrev() {
    var track = document.getElementById('featured-carousel-track');
    if (!track) return;
    var currentScroll = track.scrollLeft;
    var target = 0;
    for (var i = currentCarouselPositions.length - 1; i >= 0; i--) {
      if (currentCarouselPositions[i] < currentScroll - 8) {
        target = currentCarouselPositions[i];
        break;
      }
    }
    track.scrollTo({ left: target, behavior: 'smooth' });
  }

  function carouselNext() {
    var track = document.getElementById('featured-carousel-track');
    if (!track) return;
    var maxScroll = Math.max(0, track.scrollWidth - track.clientWidth);
    var currentScroll = track.scrollLeft;
    var target = maxScroll;
    for (var i = 0; i < currentCarouselPositions.length; i++) {
      if (currentCarouselPositions[i] > currentScroll + 8) {
        target = currentCarouselPositions[i];
        break;
      }
    }
    track.scrollTo({ left: target, behavior: 'smooth' });
  }

  function initFeaturedCarousel() {
    var track = document.getElementById('featured-carousel-track');
    var dotsContainer = document.getElementById('carousel-dots');
    var prevBtn = document.getElementById('carousel-prev-btn');
    var nextBtn = document.getElementById('carousel-next-btn');

    if (!track) return;
    var slides = track.querySelectorAll('.carousel-slide');
    if (!slides || slides.length === 0) return;

    function buildDotsAndState() {
      currentCarouselPositions = getCarouselPositions(track, slides);
      var maxScroll = Math.max(0, track.scrollWidth - track.clientWidth);

      // Si todas las cards entran en la pantalla actual (ej: 3 cards en desktop)
      if (currentCarouselPositions.length <= 1) {
        if (dotsContainer) {
          dotsContainer.innerHTML = '';
          dotsContainer.style.display = 'none';
        }
        if (prevBtn) {
          prevBtn.disabled = true;
          prevBtn.style.opacity = '0.35';
          prevBtn.style.cursor = 'default';
        }
        if (nextBtn) {
          nextBtn.disabled = true;
          nextBtn.style.opacity = '0.35';
          nextBtn.style.cursor = 'default';
        }
        return;
      }

      if (dotsContainer) {
        dotsContainer.style.display = 'flex';
        // Solo reconstruir si cambió la cantidad de posiciones necesarias
        if (dotsContainer.children.length !== currentCarouselPositions.length) {
          dotsContainer.innerHTML = '';
          currentCarouselPositions.forEach(function (pos, idx) {
            var dot = document.createElement('button');
            dot.type = 'button';
            dot.className = 'carousel-dot' + (idx === 0 ? ' is-active' : '');
            dot.setAttribute('aria-label', (currentLang === 'en' ? 'Go to slide ' : 'Ir a la posición ') + (idx + 1));
            dot.onclick = function () {
              track.scrollTo({ left: pos, behavior: 'smooth' });
            };
            dotsContainer.appendChild(dot);
          });
        }
      }

      updateActiveDot();
    }

    function updateActiveDot() {
      var currentScroll = track.scrollLeft;
      var maxScroll = Math.max(0, track.scrollWidth - track.clientWidth);

      if (currentCarouselPositions.length > 0 && dotsContainer) {
        var activeIndex = 0;
        var minDiff = Infinity;
        currentCarouselPositions.forEach(function (pos, idx) {
          var diff = Math.abs(pos - currentScroll);
          if (diff < minDiff) {
            minDiff = diff;
            activeIndex = idx;
          }
        });

        var dots = dotsContainer.querySelectorAll('.carousel-dot');
        dots.forEach(function (dot, idx) {
          dot.classList.toggle('is-active', idx === activeIndex);
        });
      }

      if (prevBtn) {
        prevBtn.disabled = currentScroll <= 4;
        prevBtn.style.opacity = prevBtn.disabled ? '0.45' : '1';
        prevBtn.style.cursor = prevBtn.disabled ? 'default' : 'pointer';
      }
      if (nextBtn) {
        nextBtn.disabled = currentScroll >= (maxScroll - 4);
        nextBtn.style.opacity = nextBtn.disabled ? '0.45' : '1';
        nextBtn.style.cursor = nextBtn.disabled ? 'default' : 'pointer';
      }
    }

    track.addEventListener('scroll', updateActiveDot, { passive: true });

       // Siempre se recalcula el carrusel que está en pantalla (el polling lo puede reemplazar)
       reconstruirCarrusel = buildDotsAndState;

       // Los escuchadores de la ventana se registran una sola vez, aunque el carrusel se rearme
       if (!escuchandoTamanio) {
         escuchandoTamanio = true;
         var resizeTimer;
         // Recalcular dinámicamente si el usuario cambia el tamaño de pantalla o rota el móvil
         window.addEventListener('resize', function () {
           clearTimeout(resizeTimer);
           resizeTimer = setTimeout(function () { if (reconstruirCarrusel) reconstruirCarrusel(); }, 150);
         }, { passive: true });
         // Recalcular cuando todas las imágenes y fuentes terminen de cargar
         window.addEventListener('load', function () { if (reconstruirCarrusel) reconstruirCarrusel(); });
       }
       buildDotsAndState();
  }
    // ============================================================
    // 5a. ACTUALIZACIÓN PERIÓDICA DEL CARRUSEL (polling)
    // ============================================================
    var INTERVALO_CARRUSEL_MS = 60000; // cada 60 segundos

    // "Huella" del carrusel: el texto de sus tarjetas. Si es igual, no hay nada nuevo que mostrar
    function huellaCarrusel(contenedor) {
      var track = contenedor.querySelector('#featured-carousel-track');
      return track ? track.textContent.replace(/\s+/g, ' ').trim() : '';
    }

    // Si el mouse está encima o el foco está adentro, no lo cambiamos: esperamos al próximo ciclo
    function alguienUsaElCarrusel(contenedor) {
      return contenedor.matches(':hover') || contenedor.contains(document.activeElement);
    }

    function actualizarCarrusel() {
      var actual = document.getElementById('destacadas-contenido');
      // Pestaña en segundo plano o alguien usándolo: no se consulta
      if (!actual || document.hidden || alguienUsaElCarrusel(actual)) return;

      fetch('/landing/donaciones-destacadas')
        .then(function (respuesta) {
          if (!respuesta.ok) throw new Error('HTTP ' + respuesta.status);
          return respuesta.text();
        })
        .then(function (html) {
          // Convertimos el HTML recibido en elementos, sin meterlo todavía en la página
          var molde = document.createElement('template');
          molde.innerHTML = html.trim();
          var nuevo = molde.content.querySelector('#destacadas-contenido');

          if (!nuevo || !nuevo.querySelector('.carousel-slide')) return; // vino vacío: dejamos el que está
          if (window.Traductor) window.Traductor.procesar(nuevo); // en inglés, para compararlo con lo que se ve
          if (huellaCarrusel(nuevo) === huellaCarrusel(actual)) return;   // no cambió nada
          if (alguienUsaElCarrusel(actual)) return;                       // empezó a usarlo mientras esperábamos

          actual.replaceWith(nuevo);
          applyLanguage(currentLang); // si la página está en inglés, traduce los textos nuevos
          initFeaturedCarousel();     // rearma flechas y puntitos para las tarjetas nuevas
        })
        .catch(function () {
          // Sin conexión o servidor caído: el carrusel queda como estaba y se reintenta en el próximo ciclo
        });
    }



  // ============================================================
  // 5b. GESTIÓN DE PESTAÑAS Y REGISTRO (registro.html)
  // ============================================================
  function switchRegisterTab(tabName) {
    var tabDonante = document.getElementById('tab-donante');
    var tabEntidad = document.getElementById('tab-entidad');
    var panelDonante = document.getElementById('panel-donante');
    var panelEntidad = document.getElementById('panel-entidad');

    if (!tabDonante || !tabEntidad || !panelDonante || !panelEntidad) return;

    if (tabName === 'entidad') {
      tabDonante.setAttribute('aria-selected', 'false');
      tabDonante.classList.remove('is-active');
      tabDonante.tabIndex = -1;

      tabEntidad.setAttribute('aria-selected', 'true');
      tabEntidad.classList.add('is-active');
      tabEntidad.tabIndex = 0;

      panelDonante.hidden = true;
      panelEntidad.hidden = false;
    } else {
      tabDonante.setAttribute('aria-selected', 'true');
      tabDonante.classList.add('is-active');
      tabDonante.tabIndex = 0;

      tabEntidad.setAttribute('aria-selected', 'false');
      tabEntidad.classList.remove('is-active');
      tabEntidad.tabIndex = -1;

      panelDonante.hidden = false;
      panelEntidad.hidden = true;
    }
  }

  function initRegisterPage() {
    if (!document.getElementById('tab-donante') && !document.getElementById('tab-entidad')) return;

    // Selector conmutador de Persona Humana y Persona Jurídica
    var switchRadios = document.querySelectorAll('[data-switch-group] input[type="radio"]');
    switchRadios.forEach(function (radio) {
      radio.addEventListener('change', function () {
        var showSelector = radio.getAttribute('data-show');
        var hideSelector = radio.getAttribute('data-hide');
        var showEl = showSelector ? document.querySelector(showSelector) : null;
        var hideEl = hideSelector ? document.querySelector(hideSelector) : null;
        if (showEl) showEl.hidden = false;
        if (hideEl) hideEl.hidden = true;
      });
    });

    // Deep-linking: evaluar hash actual en la URL (ej: registro.html#entidad)
    function checkHash() {
      if (window.location.hash === '#entidad' || window.location.hash === '#organizacion') {
        switchRegisterTab('entidad');
      } else if (window.location.hash === '#donante') {
        switchRegisterTab('donante');
      }
    }

    checkHash();
    window.addEventListener('hashchange', checkHash);
  }

  // ============================================================
  // 5. EXPORTACIÓN INMEDIATA A WINDOW
  // ============================================================
  window.carouselPrev = carouselPrev;
  window.carouselNext = carouselNext;
  window.toggleUserMenu = toggleUserMenu;
  window.switchRegisterTab = switchRegisterTab;
  window.toggleTheme = toggleTheme;
  window.applyTheme = applyTheme;
  window.toggleLangMenu = toggleLangMenu;
  window.setLanguage = setLanguage;
  window.applyLanguage = applyLanguage;
  window.actualizarPosicionCamion = actualizarPosicionCamion;
  window.activarMapaInteractividad = activarMapaInteractividad;
  window.desactivarMapaInteractividad = desactivarMapaInteractividad;
  window.calcularPorcentajeBuenosAires = calcularPorcentajeBuenosAires;

  // ============================================================
  // 6. INICIALIZACIÓN
  // ============================================================
  function initDonaTrack() {
    applyTheme(currentTheme);
    applyLanguage(currentLang);
    initFeaturedCarousel();
    initRegisterPage();

    // Solo en la landing (la única página con el carrusel)
    if (document.getElementById('destacadas-contenido')) {
      setInterval(actualizarCarrusel, INTERVALO_CARRUSEL_MS);
    }

    // Desactivar control del mapa al salir el cursor (restaurar scroll libre de página)
    var mapContainer = document.getElementById('map-frame-container');
    if (mapContainer) {
      mapContainer.addEventListener('mouseleave', function () {
        mapContainer.classList.remove('is-active');
      });
    }

    // Cierre del menú de usuario al hacer click fuera
    document.addEventListener('click', function (e) {
      var userMenu = document.getElementById('user-menu');
      var userBtn = document.getElementById('user-btn');
      if (!userMenu || !userBtn) return;
      if (userBtn === e.target || userBtn.contains(e.target)) return;
      if (!userMenu.contains(e.target)) {
        userMenu.classList.remove('is-open');
        userMenu.hidden = true;
        userBtn.setAttribute('aria-expanded', 'false');
      }
    });

    // Cierre del menú de idiomas al hacer click fuera
    document.addEventListener('click', function (e) {
      var langMenu = document.getElementById('lang-menu');
      var langBtn = document.getElementById('lang-btn');
      if (!langMenu || !langBtn) return;
      if (langBtn === e.target || langBtn.contains(e.target)) return;
      if (!langMenu.contains(e.target)) {
        langMenu.classList.remove('is-open');
        langMenu.hidden = true;
        langBtn.setAttribute('aria-expanded', 'false');
      }
    });
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initDonaTrack);
  } else {
    initDonaTrack();
  }

})(window, document);
