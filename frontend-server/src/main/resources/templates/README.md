# DonaTrack — Maquetado de Interfaz de Usuario (Entrega 4)

## Cómo verlo

- Opción 1: abrir `index.html` directamente en el navegador. Toda la navegación es relativa.
- Opción 2: servirlo con Node para una URL local:

```bash
node server.js
```

y abrir <http://localhost:8123>.

Desde la landing se navega a todo el sitio. En **Iniciar sesión** se elige el perfil (Donante / Entidad / Admin)
y el botón lleva al panel correspondiente (la autenticación es simulada, es un maquetado estático).

## Estructura

```
fornt-dsi/
├── index.html                  REQ 1  Landing page pública
├── mapa-donaciones.html        REQ 2  Mapa de donaciones entregadas (público)
├── registro.html               REQ 3  Registro de donantes y entidades beneficiarias
├── login.html                  REQ 4  Inicio de sesión (donante / entidad / admin)
├── donante/
│   ├── dashboard.html          Hub de navegación del rol
│   ├── mis-donaciones.html     REQ 5  Filtrar donaciones por estado / categoría / subcategoría
│   ├── entidades.html          REQ 6  Entidades beneficiarias registradas
│   ├── incentivos.html         REQ 7  Misiones, categoría e insignias
│   ├── notificaciones.html     REQ 8  Notificaciones al donante
│   ├── seguimiento.html        REQ 9  Mapa de entregas activas (camión, ubicación, últ. actualización)
│   └── perfil.html             Perfil del donante (referenciado por el menú de los bocetos)
├── entidad/
│   ├── dashboard.html          Hub de navegación del rol
│   ├── necesidades.html        REQ 10 Registro de necesidades materiales
│   ├── donaciones-asignadas.html REQ 11 Estado de donaciones asignadas
│   ├── confirmar-recepcion.html  REQ 12 Confirmación de recepción con fotos
│   ├── notificaciones.html     REQ 13 Notificaciones a la entidad
│   └── seguimiento.html        REQ 14 Mapa de entregas activas hacia la entidad
├── admin/
│   ├── dashboard.html          Hub de navegación del rol
│   ├── registrar-donacion.html REQ 15 Registro de donantes y donaciones en depósito
│   ├── deposito.html           REQ 16 Donaciones en depósito / marcar vencidas
│   ├── asignacion.html         REQ 17 Asignación con ranking de algoritmos
│   ├── camiones.html           REQ 18 Administración de camiones y entregas
│   ├── ranking.html            REQ 19 Ranking mensual de donantes + historial
│   └── importar-csv.html       REQ 20 Importación masiva de donantes por CSV
├── css/
│   ├── tokens.css              Design tokens (colores, tipografía, espaciado, radios, sombras, motion)
│   └── styles.css              Base + layout + componentes (mobile-first)
└── js/
    └── app.js                  Interacciones del maquetado (drawer, modales, toasts, tabs, skeletons)
```

## Cómo se cumplen las Consideraciones para el Maquetado

- **UI orientada a la usabilidad**: patrones convencionales (sidebar + topbar, cards, tablas con filtros arriba,
  acciones primarias a la derecha), estados vacíos y confirmaciones para acciones destructivas
  (heurísticas de Nielsen: visibilidad del estado, prevención de errores, reconocimiento antes que recuerdo).
- **Arquitectura de navegación optimizada**: jerarquía de 3 niveles máximo
  (Landing/Login → Dashboard del rol → Sección), sidebar por rol con `aria-current`, breadcrumbs en las secciones.
- **Familiaridad del diseño**: componentes y comportamientos tomados de Material Design
  (app bar, navigation drawer, chips de estado, botones con jerarquía primario/outline/texto, snackbars/toasts).
- **Microcopy y ayudas visuales**: todos los campos con `label`, `placeholder` de ejemplo y textos de ayuda
  (`.hint`); `title`/tooltips en estados y acciones; hints de onboarding en los flujos críticos
  (p. ej. segmentación automática por subcategoría, pérdida de racha, procesamiento en segundo plano del CSV).
- **Gestión de estados e interacciones**: toda acción responde con toasts no intrusivos (`aria-live="polite"`),
  banners contextuales y modales de confirmación para acciones irreversibles (vencimiento, asignación, recepción).
- **Indicadores asincrónicos**: skeleton screens en listados y spinners en botones para latencias simuladas
  mayores a 300 ms (aplicar filtros, confirmar, re-ejecutar algoritmos).
- **Layout adaptable (responsive)**: mobile-first con CSS Grid/Flexbox y media queries
  (breakpoints 720 px y 1024 px); el sidebar colapsa a drawer con scrim en pantallas chicas.
- **Integridad funcional cross-device**: sin scroll horizontal de página en 360/1280 px (verificado);
  las tablas anchas scrollean dentro de su propio contenedor (`.table-wrap`), nada se superpone ni distorsiona.
- **Cumplimiento WCAG (AA)**: HTML semántico (landmarks `header/nav/main/footer`, headings jerárquicos,
  `fieldset/legend`, `caption` y `scope` en tablas), skip-links, foco visible (`:focus-visible`),
  roles y atributos ARIA (tabs, dialogs, progressbar, `aria-live`, `aria-expanded`), contrastes AA
  en la paleta de tokens y `prefers-reduced-motion`.
- **Interacción móvil optimizada**: área táctil mínima de 48×48 px en botones, ítems de menú, paginación,
  inputs y controles (token `--hit-area`).
- **Estilo visual unificado**: `css/tokens.css` define los design tokens (colores de marca y semánticos,
  estados del ciclo de vida de la donación, tipografía, escala de espaciado de 4 px, radios, sombras y motion)
  que consumen todos los componentes.