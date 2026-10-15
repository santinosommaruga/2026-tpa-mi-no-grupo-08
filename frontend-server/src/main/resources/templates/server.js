// Servidor estático opcional para previsualizar las maquetas sin levantar Spring.
// Uso:  node server.js   →  http://localhost:8123
// Replica las rutas de Spring: /css, /js e /img se sirven desde ../static,
// y el resto (las páginas .html) desde esta carpeta (templates).
const http = require("http");
const fs = require("fs");
const path = require("path");

const ROOT = __dirname;
const STATIC = path.join(__dirname, "..", "static");
const PORT = 8123;
const MIME = {
  ".html": "text/html; charset=utf-8",
  ".css": "text/css; charset=utf-8",
  ".js": "text/javascript; charset=utf-8",
  ".png": "image/png",
  ".jpg": "image/jpeg",
  ".svg": "image/svg+xml",
};

http.createServer((req, res) => {
  let urlPath = decodeURIComponent(req.url.split("?")[0]);
  if (urlPath.endsWith("/")) urlPath += "index.html";
  const base = /^\/(css|js|img|images)\//.test(urlPath) ? STATIC : ROOT;
  const filePath = path.join(base, path.normalize(urlPath));
  if (!filePath.startsWith(path.normalize(base))) {
    res.writeHead(403); res.end("Forbidden"); return;
  }
  fs.readFile(filePath, (err, data) => {
    if (err) { res.writeHead(404); res.end("Not found: " + urlPath); return; }
    res.writeHead(200, { "Content-Type": MIME[path.extname(filePath).toLowerCase()] || "application/octet-stream" });
    res.end(data);
  });
}).listen(PORT, () => console.log("Maquetas DonaTrack en http://localhost:" + PORT));
