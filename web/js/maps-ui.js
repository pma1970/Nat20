// Interactive Canvas Offline Map Viewer (Zoom 1x..12x, Pan, Touch Pinch, Detailed Vector Atlases, Pins, Search, Rename, Local Image Import)
import { icon } from './icons.js';
import { esc } from './sections.js';
import { BUILT_IN_ATLAS_SPECS } from './compendium-data.js';
import { loadMapImageDataUrl } from './storage.js';

const imageCache = new Map();

function getAtlasSpec(mapObj) {
  return mapObj && mapObj.builtInKey ? (BUILT_IN_ATLAS_SPECS[mapObj.builtInKey] || null) : null;
}

function isLandmarkVisibleAtZoom(lm, scale, selectedLandmark) {
  if (selectedLandmark && selectedLandmark.name === lm.name) return true;
  if (lm.kind === 'METROPOLIS' || lm.kind === 'SEA' || lm.kind === 'REGION') return true;
  if (lm.kind === 'CITY' || lm.kind === 'LANDMARK') return scale >= 1.35;
  return scale >= 1.9;
}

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
          <div id="map-landmark-banner" style="display:none;position:absolute;left:12px;bottom:12px;max-width:min(360px,calc(100% - 70px));background:rgba(19,20,25,0.92);color:#F2F4F8;border:1px solid var(--accent-border);border-radius:12px;padding:9px 12px;font-size:12px;box-shadow:0 8px 24px rgba(0,0,0,0.45);z-index:5"></div>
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
    this.atlasSpec = null;
    this.selectedLandmark = null;
    this.img = null;
    this.canvas = null;
    this.pointers = new Map();
    this.lastPinchDist = 0;
    this.dragging = false;
    this.moved = false;
    this.lastPt = null;
    this.resizeObs = null;
  }

  async attach(canvas, mapObj, focusNorm = null) {
    this.canvas = canvas;
    const mapChanged = !this.currentMap || this.currentMap.id !== mapObj.id;
    this.currentMap = mapObj;
    this.atlasSpec = getAtlasSpec(mapObj);
    if (mapChanged) {
      this.scale = 1;
      this.offsetX = 0;
      this.offsetY = 0;
      this.selectedLandmark = null;
      this.updateLandmarkBanner();
    }

    if (this.atlasSpec) {
      this.img = null;
    } else {
      this.img = await this.loadImage(`idb:${mapObj.id}`, mapObj);
    }

    this.bindEvents();
    this.resizeCanvas();

    if (focusNorm) {
      this.focusOn(focusNorm.x, focusNorm.y, focusNorm.zoom || 3.2);
    } else {
      this.draw();
    }
  }

  updateLandmarkBanner() {
    const el = document.getElementById('map-landmark-banner');
    if (!el) return;
    const lm = this.selectedLandmark;
    if (!lm) {
      el.style.display = 'none';
      return;
    }
    el.style.display = 'block';
    el.innerHTML = `<div style="display:flex;justify-content:space-between;align-items:center;gap:8px"><strong style="color:#FACC15">${esc(lm.name)}</strong><span style="font-size:11px;color:#9AA2B6">${esc(lm.subtitle || '')}</span></div>${lm.description ? `<div style="margin-top:4px;color:#E2E6F0">${esc(lm.description)}</div>` : ''}`;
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
    let ratio = null;
    if (this.atlasSpec) {
      ratio = this.atlasSpec.aspectRatio;
    } else if (this.img) {
      ratio = this.img.naturalWidth / Math.max(1, this.img.naturalHeight);
    }
    if (!ratio) return { baseW: w, baseH: h, drawW: w * this.scale, drawH: h * this.scale, left: 0, top: 0 };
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

  drawVectorAtlas(ctx, m, dpr) {
    const spec = this.atlasSpec;
    const dark = !document.body.classList.contains('theme-light');
    const seaColor = dark ? '#0E1A2B' : '#C5DCE6';
    const gridColor = dark ? '#1A2D44' : '#AECBD8';
    const landColor = dark ? '#22252D' : '#EBE0C8';
    const coastStroke = dark ? '#5D7694' : '#8C7B60';
    const forestColor = dark ? '#1C3028' : '#C8D6B4';
    const desertColor = dark ? '#332B20' : '#E3D0A8';
    const riverColor = dark ? '#28537A' : '#77ACC4';
    const roadColor = dark ? '#B5925B' : '#8C6239';
    const mountainColor = dark ? '#565E70' : '#9E8D76';
    const textMain = dark ? '#F2F4F8' : '#1F1C18';
    const textMuted = dark ? '#9AA2B6' : '#574F43';

    const tx = (nx) => m.left + nx * m.drawW;
    const ty = (ny) => m.top + ny * m.drawH;
    const drawPoly = (poly) => {
      ctx.beginPath();
      poly.points.forEach(([px, py], i) => {
        if (i === 0) ctx.moveTo(tx(px), ty(py));
        else ctx.lineTo(tx(px), ty(py));
      });
      if (poly.closed) ctx.closePath();
    };

    // Sea fill
    ctx.fillStyle = seaColor;
    ctx.fillRect(0, 0, this.canvas.width, this.canvas.height);

    // Subtle cartographic grid
    ctx.strokeStyle = gridColor;
    ctx.lineWidth = 1 * dpr;
    for (let i = 1; i <= 9; i++) {
      const f = i / 10;
      ctx.beginPath(); ctx.moveTo(tx(f), ty(0)); ctx.lineTo(tx(f), ty(1)); ctx.stroke();
      ctx.beginPath(); ctx.moveTo(tx(0), ty(f)); ctx.lineTo(tx(1), ty(f)); ctx.stroke();
    }

    // Landmasses with soft coastal shallow-water halo
    const shallowWater = dark ? 'rgba(42,76,114,0.34)' : 'rgba(139,192,212,0.42)';
    for (const poly of spec.landMasses) {
      drawPoly(poly);
      ctx.strokeStyle = shallowWater;
      ctx.lineWidth = 9 * dpr * Math.min(this.scale, 2.2);
      ctx.lineJoin = 'round';
      ctx.stroke();
      ctx.fillStyle = landColor;
      ctx.fill();
      ctx.strokeStyle = coastStroke;
      ctx.lineWidth = 2 * dpr * Math.min(this.scale, 2.2);
      ctx.stroke();
    }

    // Deserts / Moorlands
    ctx.fillStyle = desertColor;
    for (const poly of spec.deserts) { drawPoly(poly); ctx.fill(); }

    // Forests
    ctx.fillStyle = forestColor;
    for (const poly of spec.forests) { drawPoly(poly); ctx.fill(); }

    // Rivers & Inland Seas
    for (const poly of spec.rivers) {
      drawPoly(poly);
      if (poly.closed) {
        ctx.fillStyle = riverColor;
        ctx.fill();
        ctx.strokeStyle = coastStroke;
        ctx.lineWidth = 1.4 * dpr;
        ctx.stroke();
      } else {
        ctx.strokeStyle = riverColor;
        ctx.lineWidth = 2.4 * dpr * Math.min(this.scale, 2);
        ctx.lineCap = 'round';
        ctx.stroke();
      }
    }

    // Trade Roads (dashed golden-brown)
    ctx.save();
    ctx.strokeStyle = roadColor;
    ctx.lineWidth = 1.6 * dpr * Math.min(this.scale, 2);
    ctx.setLineDash([5 * dpr, 4 * dpr]);
    for (const poly of spec.roads) { drawPoly(poly); ctx.stroke(); }
    ctx.restore();

    // Mountain Peaks (two-tone shaded peaks)
    const peak = 8 * dpr * Math.min(this.scale, 2.2);
    for (const [mx, my] of spec.mountains) {
      const cx = tx(mx), cy = ty(my);
      ctx.beginPath();
      ctx.moveTo(cx, cy - peak);
      ctx.lineTo(cx + peak * 0.9, cy + peak * 0.65);
      ctx.lineTo(cx - peak * 0.9, cy + peak * 0.65);
      ctx.closePath();
      ctx.fillStyle = dark ? 'rgba(86,94,112,0.75)' : 'rgba(158,141,118,0.72)';
      ctx.fill();
      ctx.beginPath();
      ctx.moveTo(cx, cy - peak);
      ctx.lineTo(cx + peak * 0.9, cy + peak * 0.65);
      ctx.lineTo(cx + peak * 0.05, cy + peak * 0.65);
      ctx.closePath();
      ctx.fillStyle = dark ? 'rgba(57,64,80,0.68)' : 'rgba(119,104,84,0.65)';
      ctx.fill();
      ctx.beginPath();
      ctx.moveTo(cx, cy - peak);
      ctx.lineTo(cx + peak * 0.9, cy + peak * 0.65);
      ctx.lineTo(cx - peak * 0.9, cy + peak * 0.65);
      ctx.closePath();
      ctx.strokeStyle = mountainColor;
      ctx.lineWidth = 1.2 * dpr;
      ctx.stroke();
    }

    // Map border frame & subtle compass rose
    ctx.strokeStyle = coastStroke;
    ctx.lineWidth = 2 * dpr;
    ctx.strokeRect(tx(0), ty(0), m.drawW, m.drawH);

    const ccx = tx(0.09), ccy = ty(0.11);
    const cr = 14 * dpr * Math.min(this.scale, 1.8);
    ctx.beginPath(); ctx.arc(ccx, ccy, cr, 0, Math.PI * 2);
    ctx.strokeStyle = coastStroke; ctx.lineWidth = 1.3 * dpr; ctx.stroke();
    ctx.beginPath(); ctx.moveTo(ccx, ccy - cr * 1.25); ctx.lineTo(ccx, ccy + cr * 1.25);
    ctx.strokeStyle = roadColor; ctx.lineWidth = 1.8 * dpr; ctx.stroke();
    ctx.beginPath(); ctx.moveTo(ccx - cr, ccy); ctx.lineTo(ccx + cr, ccy);
    ctx.strokeStyle = coastStroke; ctx.lineWidth = 1.2 * dpr; ctx.stroke();
    ctx.fillStyle = roadColor;
    ctx.font = `700 ${9.5 * dpr}px Georgia, serif`;
    ctx.textAlign = 'center';
    ctx.textBaseline = 'bottom';
    ctx.fillText('N', ccx, ccy - cr * 1.3);

    // Landmarks (progressive zoom LOD for crisp readability)
    for (const lm of spec.landmarks) {
      if (!isLandmarkVisibleAtZoom(lm, this.scale, this.selectedLandmark)) continue;
      const lx = tx(lm.x), ly = ty(lm.y);
      const isSelected = this.selectedLandmark && this.selectedLandmark.name === lm.name;
      if (lm.kind === 'SEA' || lm.kind === 'REGION') {
        ctx.font = `italic 600 ${(lm.kind === 'SEA' ? 11.5 : 10.5) * dpr}px Georgia, serif`;
        ctx.fillStyle = lm.kind === 'SEA' ? (dark ? '#7FB3D5' : '#2C5C78') : (isSelected ? '#FACC15' : textMuted);
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.fillText(lm.name, lx, ly);
      } else {
        const dotR = (lm.kind === 'METROPOLIS' ? 5.2 : lm.kind === 'CITY' ? 4 : 3.2) * dpr;
        ctx.beginPath();
        ctx.arc(lx, ly, dotR + (isSelected ? 2.5 * dpr : 0), 0, Math.PI * 2);
        ctx.fillStyle = isSelected ? '#FACC15' : (lm.kind === 'METROPOLIS' ? '#E05A6D' : lm.kind === 'LANDMARK' ? '#B68CFF' : '#F5B041');
        ctx.fill();
        ctx.lineWidth = 1.5 * dpr;
        ctx.strokeStyle = dark ? '#0D111A' : '#FFFDF8';
        ctx.stroke();

        ctx.font = `${lm.kind === 'METROPOLIS' ? '700' : '600'} ${(lm.kind === 'METROPOLIS' ? 11 : 10) * dpr}px system-ui, sans-serif`;
        const tw = ctx.measureText(lm.name).width;
        const pad = 4 * dpr;
        const bh = 15 * dpr;
        const bx = lx - tw / 2 - pad;
        const by = ly - dotR - bh - 3 * dpr;
        ctx.fillStyle = dark ? 'rgba(13,17,26,0.78)' : 'rgba(255,253,248,0.82)';
        ctx.beginPath();
        ctx.roundRect(bx, by, tw + pad * 2, bh, 4 * dpr);
        ctx.fill();
        ctx.fillStyle = isSelected ? '#FACC15' : textMain;
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.fillText(lm.name, lx, by + bh / 2);
      }
    }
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
    if (this.atlasSpec) {
      this.drawVectorAtlas(ctx, m, dpr);
    } else if (this.img) {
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
        this.moved = false;
        this.lastPt = { x: e.clientX, y: e.clientY };
      } else if (this.pointers.size === 2) {
        this.dragging = false;
        this.moved = true;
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
        const dx = e.clientX - this.lastPt.x;
        const dy = e.clientY - this.lastPt.y;
        if (Math.hypot(dx, dy) > 3) this.moved = true;
        this.offsetX += dx * dpr;
        this.offsetY += dy * dpr;
        this.lastPt = { x: e.clientX, y: e.clientY };
        this.draw();
      }
    });

    const endPtr = (e) => {
      const wasTap = !this.moved && this.pointers.size === 1 && e.type === 'pointerup';
      this.pointers.delete(e.pointerId);
      if (this.pointers.size < 2) this.lastPinchDist = 0;
      if (this.pointers.size === 0) { this.dragging = false; this.lastPt = null; }
      if (wasTap && this.atlasSpec) {
        const rect = c.getBoundingClientRect();
        const dpr = window.devicePixelRatio || 1;
        const px = (e.clientX - rect.left) * dpr;
        const py = (e.clientY - rect.top) * dpr;
        const m = this.getDrawMetrics();
        let best = null;
        let bestDist = 26 * dpr;
        for (const lm of this.atlasSpec.landmarks) {
          if (!isLandmarkVisibleAtZoom(lm, this.scale, this.selectedLandmark)) continue;
          const d = Math.hypot(px - (m.left + lm.x * m.drawW), py - (m.top + lm.y * m.drawH));
          if (d < bestDist) { bestDist = d; best = lm; }
        }
        this.selectedLandmark = best;
        this.updateLandmarkBanner();
        this.draw();
      }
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
  const spec = getAtlasSpec(mapObj);
  return spec ? spec.landmarks : [];
}
