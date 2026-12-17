(function () {
  var tema = null;
  try { tema = localStorage.getItem("dt-theme"); } catch (e) {}
  if (tema !== "dark" && tema !== "light") {
    tema = window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
  }
  document.documentElement.setAttribute("data-theme", tema);
})();
