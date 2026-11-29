// Nat20 Offline-First PWA Service Worker
const CACHE_NAME = 'nat20-pwa-v10';
const ASSETS = [
  './',
  './index.html',
  './styles.css',
  './manifest.webmanifest',
  './assets/icon-192.png',
  './assets/icon-512.png',
  './assets/maps/faerun_5e.jpg',
  './assets/data/seed_characters.json',
  './assets/data/srd_5e_spells.json',
  './assets/data/srd_5e_creatures.json',
  './assets/data/srd_5e_items.json',
  './js/app.js',
  './js/icons.js',
  './js/dnd-logic.js',
  './js/compendium-data.js',
  './js/storage.js',
  './js/sections.js',
  './js/compendium-ui.js',
  './js/maps-ui.js',
  './js/modals.js'
];

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) => cache.addAll(ASSETS)).then(() => self.skipWaiting())
  );
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(keys.filter((k) => k !== CACHE_NAME).map((k) => caches.delete(k)))
    ).then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', (event) => {
  if (event.request.method !== 'GET') return;
  event.respondWith(
    caches.match(event.request).then((cached) => {
      if (cached) return cached;
      return fetch(event.request).then((resp) => {
        if (resp && resp.status === 200 && resp.type === 'basic') {
          const clone = resp.clone();
          caches.open(CACHE_NAME).then((cache) => cache.put(event.request, clone));
        }
        return resp;
      }).catch(() => caches.match('./index.html'));
    })
  );
});
