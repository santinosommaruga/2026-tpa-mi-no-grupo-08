/* DonaTrack · Aplica el tema guardado antes de pintar la página.
   Va en el <head>, antes de los CSS y sin defer: si no, en modo oscuro se ve un flash claro al navegar. */
(function () {
  var tema = null;
  try { tema = localStorage.getItem("dt-theme"); } catch (e) {}
  if (tema !== "dark" && tema !== "light") {
    tema = window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
  }
  document.documentElement.setAttribute("data-theme", tema);
})();
