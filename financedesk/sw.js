const CACHE = "nt-financedesk-v1";
const FILES = [
  "Billbook Main.html",
  "billbook-main.manifest.json",
  "Billbook Presets.html",
  "billbook-presets.manifest.json",
  "Export Machine.html",
  "export-machine.manifest.json",
  "Insights.html",
  "insights.manifest.json",
  "Payment Configuration Engine.html",
  "payment-configuration-engine.manifest.json",
  "Sheet.html",
  "sheet.manifest.json",
  "favicon.svg"
];

self.addEventListener("install", (e) => {
  e.waitUntil(caches.open(CACHE).then((c) => c.addAll(FILES)).then(() => self.skipWaiting()));
});

self.addEventListener("activate", (e) => {
  e.waitUntil(
    caches.keys()
      .then((keys) => Promise.all(keys.filter((k) => k !== CACHE).map((k) => caches.delete(k))))
      .then(() => self.clients.claim())
  );
});

function offlineResponse(req) {
  if (req.mode === "navigate") {
    const page = `<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>No internet</title><style>body{font-family:system-ui,sans-serif;display:flex;min-height:100vh;margin:0;align-items:center;justify-content:center;text-align:center;background:#0f172a;color:#e2e8f0;padding:24px}h1{font-size:1.4rem;margin:0 0 8px}p{color:#94a3b8;margin:0}button{margin-top:18px;padding:12px 20px;border:0;border-radius:10px;background:#38bdf8;color:#0f172a;font-weight:700;font-size:1rem;cursor:pointer}</style></head><body><div><h1>No internet connection</h1><p>Please turn on internet to load this page.</p><button onclick="location.reload()">Try again</button></div></body></html>`;
    return new Response(page, { status: 503, headers: { "Content-Type": "text/html; charset=utf-8" } });
  }
  return new Response("", { status: 503 });
}

self.addEventListener("fetch", (e) => {
  if (e.request.method !== "GET") return;
  e.respondWith(
    caches.match(e.request, { ignoreSearch: true }).then((cached) => {
      if (cached) return cached.redirected ? new Response(cached.body, cached) : cached;
      return fetch(e.request).then((resp) => {
        if (resp.ok && resp.type === "basic") {
          const copy = resp.clone();
          caches.open(CACHE).then((c) => c.put(e.request, copy));
        }
        return resp;
      });
    }).catch(() => offlineResponse(e.request))
  );
});
