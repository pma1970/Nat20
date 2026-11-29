// Interactive Canvas Offline Map Viewer (Zoom 1x..12x, Pan, Touch Pinch, Pins, Search, Rename, Local Image Import)
import { icon } from './icons.js';
import { esc } from './sections.js';
import { FAERUN_HD_LANDMARKS } from './compendium-data.js';
import { loadMapImageDataUrl } from './storage.js';

const imageCache = new Map();

export function renderMapsSection(vault, activeMap) {
  const maps = vault.maps || [];
  return `
    <div style="display:flex;flex-direction:column;flex:1;min-height:0;padding:12px 14px;gap:10px">
      <div class="row-scroll">
        ${maps.map(m => `<button class="chip ${activeMap && m.id === activeMap.id ? 'active' : ''}" data-action="select-map" data-id="${esc(m.id)}">${icon('map', 14)} ${esc(m.name)}</button>`).join('')}
        <button class="btn tonal sm" data-action="open-map-search">${icon('search', 14)} Luoghi & Pin</button>
        <button class="btn tonal sm" data-action="trigger-import-map">${icon('upload', 14)} Importa Mappa</button>
        ${activeMap ? `<button class="icon-btn sm" data-action="open-rename-map" title="Rinomina mappa">${icon('edit', 16)}</button>` : ''}
        ${activeMap && !activeMap.builtInKey ? `<button class="icon-btn sm danger" data-action="delete-map" data-id="${esc(activeMap.id)}" title="Elimina mappa">${icon('trash', 16)}</button>` : ''}
      </div>

      ${activeMap ? `
        <div class="row-between">
          <div>
            <strong style="color:var(--accent)">${esc(activeMap.regionSubtitle || activeMap.name)}</strong>
            <div style="font-size:11.5px;color:var(--text-muted)">Rotella / pizzica per zoom (fino a 12×) • Trascina per muoverti • Doppio clic per posizionare "Siamo qui" o un Pin</div>
          </div>
        </div>
        <div class="map-stage-wrap" id="map-stage-wrap">
          <canvas class="map-canvas" id="nat20-map-canvas"></canvas>
          <div class="map-zoom-badge" id="map-zoom-badge">100%</div>
          <div class="map-zoom-controls">
            <button class="icon-btn active" id="map-reset-btn" title="Centra / Reset zoom">${icon('target', 18)}</button>
            <button class="icon-btn" style="background:var(--surface);border-color:var(--border)" id="map-zoom-in" title="Zoom +">${icon('plus', 18)}</button>
            <button class="icon-btn" style="background:var(--surface);border-color:var(--border)" id="map-zoom-out" title="Zoom -">${icon('minus', 18)}</button>
          </div>
        </div>` : `<div class="card">Nessuna mappa disponibile.</div>`}
    </div>`;
}

export class MapCanvasController {
  constructor({ onRequestPinAt }) {
    this.onRequestPinAt = onRequestPinAt;
    this.scale = 1;
    this.offsetX = 0;
    this.offsetY = 0;
    this.currentMap = null;
    this.img = null;
    this.canvas = null;
    this.pointers = new Map();
    this.lastPinchDist = 0;
    this.dragging = false;
    this.lastPt = null;
    this.resizeObs = null;
  }

  async attach(canvas, mapObj, focusNorm = null) {
    this.canvas = canvas;
    const mapChanged = !this.currentMap || this.currentMap.id !== mapObj.id;
    this.currentMap = mapObj;
    if (mapChanged) {
      this.scale = 1;
      this.offsetX = 0;
      this.offsetY = 0;
    }

    const srcKey = mapObj.builtInKey === 'FAERUN_HD' ? (mapObj.assetPath || 'assets/maps/faerun_5e.jpg') : `idb:${mapObj.id}`;
    this.img = await this.loadImage(srcKey, mapObj);

    this.bindEvents();
    this.resizeCanvas();

    if (focusNorm) {
      this.focusOn(focusNorm.x, focusNorm.y, focusNorm.zoom || 3.2);
    } else {
      this.draw();
    }
  }

  async loadImage(key, mapObj) {
    if (imageCache.has(key)) return imageCache.get(key);
    let url = key;
    if (key.startsWith('idb:')) {
      url = await loadMapImageDataUrl(mapObj.id);
      if (!url) return null;
    }
    return new Promise((resolve) => {
      const img = new Image();
      img.onload = () => { imageCache.set(key, img); resolve(img); };
      img.onerror = () => resolve(null);
      img.src = url;
    });
  }

  resizeCanvas() {
    if (!this.canvas) return;
    const rect = this.canvas.parentElement.getBoundingClientRect();
    const dpr = window.devicePixelRatio || 1;
    this.canvas.width = Math.max(1, Math.floor(rect.width * dpr));
    this.canvas.height = Math.max(1, Math.floor(rect.height * dpr));
    this.draw();
  }

  getDrawMetrics() {
    const w = this.canvas.width;
    const h = this.canvas.height;
    if (!this.img) return { baseW: w, baseH: h, drawW: w * this.scale, drawH: h * this.scale, left: 0, top: 0 };
    const ratio = this.img.naturalWidth / Math.max(1, this.img.naturalHeight);
    let baseW = w;
    let baseH = w / ratio;
    if (baseH > h) { baseH = h; baseW = h * ratio; }
    const drawW = baseW * this.scale;
    const drawH = baseH * this.scale;
    const maxX = Math.max(0, (drawW - w) / 2 + w * 0.25);
    const maxY = Math.max(0, (drawH - h) / 2 + h * 0.25);
    this.offsetX = Math.max(-maxX, Math.min(maxX, this.offsetX));
    this.offsetY = Math.max(-maxY, Math.min(maxY, this.offsetY));
    const left = (w - drawW) / 2 + this.offsetX;
    const top = (h - drawH) / 2 + this.offsetY;
    return { baseW, baseH, drawW, drawH, left, top };
  }

  focusOn(normX, normY, targetScale = 3.2) {
    if (!this.canvas) return;
    this.scale = Math.max(1, Math.min(12, targetScale));
    const w = this.canvas.width;
    const h = this.canvas.height;
    const m = this.getDrawMetrics();
    this.offsetX = (0.5 - normX) * m.drawW;
    this.offsetY = (0.5 - normY) * m.drawH;
    this.draw();
  }

  zoomBy(factor, cx = null, cy = null) {
    if (!this.canvas) return;
    const oldScale = this.scale;
    const newScale = Math.max(1, Math.min(12, oldScale * factor));
    const ratio = newScale / oldScale;
    const w = this.canvas.width;
    const h = this.canvas.height;
    const px = cx != null ? cx - w / 2 : 0;
    const py = cy != null ? cy - h / 2 : 0;
    this.offsetX = (this.offsetX - px) * ratio + px;
    this.offsetY = (this.offsetY - py) * ratio + py;
    this.scale = newScale;
    if (this.scale <= 1.01) { this.scale = 1; this.offsetX = 0; this.offsetY = 0; }
    this.draw();
  }

  draw() {
    if (!this.canvas) return;
    const ctx = this.canvas.getContext('2d');
    const w = this.canvas.width;
    const h = this.canvas.height;
    const dpr = window.devicePixelRatio || 1;
    ctx.clearRect(0, 0, w, h);
    ctx.fillStyle = '#0D111A';
    ctx.fillRect(0, 0, w, h);

    const m = this.getDrawMetrics();
    if (this.img) {
      ctx.imageSmoothingEnabled = true;
      ctx.imageSmoothingQuality = 'high';
      ctx.drawImage(this.img, m.left, m.top, m.drawW, m.drawH);
    } else {
      ctx.fillStyle = '#9AA2B6';
      ctx.font = `${14 * dpr}px sans-serif`;
      ctx.textAlign = 'center';
      ctx.fillText('Caricamento mappa...', w / 2, h / 2);
    }

    // Draw Pins
    const pins = (this.currentMap && this.currentMap.pins) || [];
    for (const pin of pins) {
      const px = m.left + pin.normX * m.drawW;
      const py = m.top + pin.normY * m.drawH;
      const r = (pin.isPartyLocation ? 12 : 8) * dpr;
      ctx.beginPath();
      ctx.arc(px, py, r + 3 * dpr, 0, Math.PI * 2);
      ctx.fillStyle = pin.isPartyLocation ? 'rgba(224,90,109,0.35)' : 'rgba(56,189,248,0.35)';
      ctx.fill();

      ctx.beginPath();
      ctx.arc(px, py, r, 0, Math.PI * 2);
      ctx.fillStyle = pin.isPartyLocation ? '#E05A6D' : '#38BDF8';
      ctx.fill();
      ctx.lineWidth = 2 * dpr;
      ctx.strokeStyle = '#FFFFFF';
      ctx.stroke();

      // Label pill
      ctx.font = `700 ${11.5 * dpr}px system-ui, sans-serif`;
      const tw = ctx.measureText(pin.title).width;
      const padX = 7 * dpr;
      const bh = 20 * dpr;
      const bx = px - tw / 2 - padX;
      const by = py + r + 5 * dpr;
      ctx.fillStyle = 'rgba(19,20,25,0.88)';
      ctx.beginPath();
      ctx.roundRect(bx, by, tw + padX * 2, bh, 6 * dpr);
      ctx.fill();
      ctx.fillStyle = '#FACC15';
      ctx.textAlign = 'center';
      ctx.textBaseline = 'middle';
      ctx.fillText(pin.title, px, by + bh / 2);
    }

    const badge = document.getElementById('map-zoom-badge');
    if (badge) badge.textContent = `${Math.round(this.scale * 100)}%`;
  }

  bindEvents() {
    const c = this.canvas;
    if (!c || c.dataset.bound) return;
    c.dataset.bound = '1';

    if (this.resizeObs) this.resizeObs.disconnect();
    this.resizeObs = new ResizeObserver(() => this.resizeCanvas());
    this.resizeObs.observe(c.parentElement);

    c.addEventListener('wheel', (e) => {
      e.preventDefault();
      const rect = c.getBoundingClientRect();
      const dpr = window.devicePixelRatio || 1;
      this.zoomBy(e.deltaY < 0 ? 1.25 : 0.8, (e.clientX - rect.left) * dpr, (e.clientY - rect.top) * dpr);
    }, { passive: false });

    c.addEventListener('pointerdown', (e) => {
      c.setPointerCapture(e.pointerId);
      this.pointers.set(e.pointerId, { x: e.clientX, y: e.clientY });
      if (this.pointers.size === 1) {
        this.dragging = true;
        this.lastPt = { x: e.clientX, y: e.clientY };
      } else if (this.pointers.size === 2) {
        this.dragging = false;
        const pts = [...this.pointers.values()];
        this.lastPinchDist = Math.hypot(pts[0].x - pts[1].x, pts[0].y - pts[1].y);
      }
    });

    c.addEventListener('pointermove', (e) => {
      if (!this.pointers.has(e.pointerId)) return;
      this.pointers.set(e.pointerId, { x: e.clientX, y: e.clientY });
      const dpr = window.devicePixelRatio || 1;
      if (this.pointers.size === 2) {
        const pts = [...this.pointers.values()];
        const dist = Math.hypot(pts[0].x - pts[1].x, pts[0].y - pts[1].y);
        if (this.lastPinchDist > 0) {
          const rect = c.getBoundingClientRect();
          const midX = ((pts[0].x + pts[1].x) / 2 - rect.left) * dpr;
          const midY = ((pts[0].y + pts[1].y) / 2 - rect.top) * dpr;
          this.zoomBy(dist / this.lastPinchDist, midX, midY);
        }
        this.lastPinchDist = dist;
      } else if (this.dragging && this.lastPt) {
        this.offsetX += (e.clientX - this.lastPt.x) * dpr;
        this.offsetY += (e.clientY - this.lastPt.y) * dpr;
        this.lastPt = { x: e.clientX, y: e.clientY };
        this.draw();
      }
    });

    const endPtr = (e) => {
      this.pointers.delete(e.pointerId);
      if (this.pointers.size < 2) this.lastPinchDist = 0;
      if (this.pointers.size === 0) { this.dragging = false; this.lastPt = null; }
    };
    c.addEventListener('pointerup', endPtr);
    c.addEventListener('pointercancel', endPtr);

    c.addEventListener('dblclick', (e) => {
      const rect = c.getBoundingClientRect();
      const dpr = window.devicePixelRatio || 1;
      const m = this.getDrawMetrics();
      const nx = ((e.clientX - rect.left) * dpr - m.left) / m.drawW;
      const ny = ((e.clientY - rect.top) * dpr - m.top) / m.drawH;
      if (nx >= 0 && nx <= 1 && ny >= 0 && ny <= 1) {
        this.onRequestPinAt(nx, ny);
      }
    });

    document.getElementById('map-zoom-in')?.addEventListener('click', () => this.zoomBy(1.4));
    document.getElementById('map-zoom-out')?.addEventListener('click', () => this.zoomBy(1 / 1.4));
    document.getElementById('map-reset-btn')?.addEventListener('click', () => {
      this.scale = 1; this.offsetX = 0; this.offsetY = 0; this.draw();
    });
  }
}

export function getLandmarksForMap(mapObj) {
  return mapObj && mapObj.builtInKey === 'FAERUN_HD' ? FAERUN_HD_LANDMARKS : [];
}
