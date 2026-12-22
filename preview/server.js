const http = require("http");
const fs = require("fs");
const path = require("path");

const PORT = 8080;
const htmlPath = path.join(__dirname, "index.html");

const server = http.createServer((req, res) => {
  fs.readFile(htmlPath, (err, content) => {
    if (err) {
      res.writeHead(500);
      res.end("Error loading preview");
      return;
    }
    res.writeHead(200, { "Content-Type": "text/html; charset=utf-8" });
    res.end(content);
  });
});

server.listen(PORT, "127.0.0.1", () => {
  console.log(`RideMap preview running at http://localhost:${PORT}`);
});
