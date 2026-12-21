var CACHE_NAME = "kazita-catalog-shell-v2";
var SHELL_ASSETS = [
  "./catalogo",
  "./catalogo.html",
  "./tarjeta.html",
  "./kazita-logo.png"
];

self.addEventListener("install", function (event) {
  event.waitUntil(
    caches.open(CACHE_NAME).then(function (cache) {
      return Promise.all(
        SHELL_ASSETS.map(function (asset) {
          return cache.add(asset).catch(function () { return null; });
        })
      );
    }).then(function () {
      return self.skipWaiting();
    })
  );
});

self.addEventListener("activate", function (event) {
  event.waitUntil(
    caches.keys().then(function (keys) {
      return Promise.all(
        keys.map(function (key) {
          if (key !== CACHE_NAME) {
            return caches.delete(key);
          }
          return null;
        })
      );
    }).then(function () {
      return self.clients.claim();
    })
  );
});

self.addEventListener("fetch", function (event) {
  var req = event.request;
  if (!req || req.method !== "GET") return;

  var url;
  try {
    url = new URL(req.url);
  } catch (e) {
    return;
  }

  var isSameOrigin = url.origin === self.location.origin;
  var isImage = req.destination === "image" || /\.(png|jpe?g|webp|gif|svg)$/i.test(url.pathname);
  if (!isSameOrigin && !isImage) return;

  event.respondWith(
    caches.open(CACHE_NAME).then(function (cache) {
      return cache.match(req).then(function (cached) {
        var networkPromise = fetch(req).then(function (networkRes) {
          if (networkRes && (networkRes.status === 200 || networkRes.type === "opaque")) {
            cache.put(req, networkRes.clone()).catch(function () {});
          }
          return networkRes;
        }).catch(function () {
          return cached;
        });
        return cached || networkPromise;
      });
    })
  );
});
