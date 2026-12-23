// Instruments de gemmologie vus par l'oculaire, dessinés sur un canevas 2D.
const TAU = 2 * Math.PI;
export function eyepiece(c, R, draw) { // rond de l'oculaire avec monture en laiton
  c.save(); c.beginPath(); c.arc(0, 0, R, 0, TAU); c.clip(); draw(); const v = c.createRadialGradient(0, 0, R * 0.55, 0, 0, R); v.addColorStop(0, 'rgba(0,0,0,0)'); v.addColorStop(1, 'rgba(0,0,0,.72)'); c.fillStyle = v; c.fillRect(-R, -R, 2 * R, 2 * R);
  const g = c.createRadialGradient(-R * 0.45, -R * 0.55, 0, -R * 0.45, -R * 0.55, R * 0.8); g.addColorStop(0, 'rgba(255,255,255,.16)'); g.addColorStop(1, 'rgba(255,255,255,0)'); c.fillStyle = g; c.fillRect(-R, -R, 2 * R, 2 * R); c.restore();
  const b = c.createLinearGradient(-R, -R, R, R); b.addColorStop(0, '#fff0c4'); b.addColorStop(0.3, '#c9973f'); b.addColorStop(0.55, '#7a5420'); b.addColorStop(0.8, '#e6c06e'); b.addColorStop(1, '#8b6428');
  c.strokeStyle = b; c.lineWidth = R * 0.105; c.beginPath(); c.arc(0, 0, R * 1.045, 0, TAU); c.stroke(); c.strokeStyle = 'rgba(0,0,0,.55)'; c.lineWidth = R * 0.012; c.beginPath(); c.arc(0, 0, R * 0.995, 0, TAU); c.stroke();
  c.strokeStyle = 'rgba(40,24,6,.35)'; c.lineWidth = R * 0.008; for (let i = 0; i < 180; i++) { const a = i / 180 * TAU; c.beginPath(); c.moveTo(Math.cos(a) * R * 1.075, Math.sin(a) * R * 1.075); c.lineTo(Math.cos(a) * R * 1.096, Math.sin(a) * R * 1.096); c.stroke(); }
}
/** Réfractomètre : au-dessus de l'indice la plage est sombre, en dessous elle est claire ; deux ombres si la pierre dédouble. */
export function refractometer(c, R, n1, n2, angle, font) {
  const lo = 1.40, hi = 1.82, y = (n) => R * 0.92 - (n - lo) / (hi - lo) * R * 1.84, s = Math.sin(angle) ** 2, nb = n1 + (n2 - n1) * s;
  eyepiece(c, R, () => {
    const g = c.createLinearGradient(0, -R, 0, R); g.addColorStop(0, '#2c2607'); g.addColorStop(1, '#5a4d10'); c.fillStyle = g; c.fillRect(-R, -R, 2 * R, 2 * R);
    const l = c.createLinearGradient(0, y(n1), 0, R); l.addColorStop(0, '#ffe25a'); l.addColorStop(1, '#f2b81f'); c.fillStyle = 'rgba(255,214,70,.55)'; c.fillRect(-R, y(nb), 2 * R, 2 * R); c.fillStyle = l; c.fillRect(-R, y(Math.min(n1, nb)), 2 * R, 2 * R);
    c.fillStyle = c.strokeStyle = '#1b1503'; c.textBaseline = 'middle'; c.font = `${R * 0.082}px ${font}`;
    for (let i = 140; i <= 182; i++) { const n = i / 100, yy = y(n), big = i % 5 === 0, dark = n > nb; c.strokeStyle = c.fillStyle = dark ? '#ffe89a' : '#1b1503'; c.lineWidth = big ? R * 0.012 : R * 0.006; c.beginPath(); c.moveTo(-R * 0.10, yy); c.lineTo(-R * 0.10 - (big ? 0.22 : 0.11) * R, yy); c.stroke(); if (big) { c.textAlign = 'left'; c.fillText(n.toFixed(2).replace('.', ','), R * 0.0, yy); } }
  });
}
export function wave(l) { // longueur d'onde (nm) → rvb
  let r = 0, g = 0, b = 0; if (l < 440) { r = (440 - l) / 60; b = 1; } else if (l < 490) { g = (l - 440) / 50; b = 1; } else if (l < 510) { g = 1; b = (510 - l) / 20; } else if (l < 580) { r = (l - 510) / 70; g = 1; } else if (l < 645) { r = 1; g = (645 - l) / 65; } else r = 1;
  const f = l < 420 ? 0.3 + 0.7 * (l - 380) / 40 : l > 680 ? 0.3 + 0.7 * (720 - l) / 40 : 1; return [r, g, b].map((v) => Math.round(255 * Math.pow(Math.max(0, v * f), 0.8)));
}
/** Spectroscope : bandes = [longueur d'onde, largeur, force 0..1, brillante?]. */
export function spectroscope(c, w, h, bands, font) {
  const a = 400, z = 700, X = (l) => (l - a) / (z - a) * w; c.save(); c.beginPath(); c.roundRect(0, 0, w, h, h * 0.12); c.clip();
  for (let x = 0; x < w; x++) { const l = a + x / w * (z - a); let k = 1; for (const [m, wd, s, up] of bands) if (!up) k *= 1 - s * Math.exp(-(((l - m) / (wd / 2)) ** 4)); const [r, g, b] = wave(l); c.fillStyle = `rgb(${r * k},${g * k},${b * k})`; c.fillRect(x, 0, 1.5, h); }
  for (const [m, wd, s, up] of bands) if (up) { c.fillStyle = `rgba(255,150,150,${s})`; c.shadowColor = '#ff3030'; c.shadowBlur = 18; c.fillRect(X(m) - wd / 2, 0, wd, h); c.shadowBlur = 0; }
  const v = c.createLinearGradient(0, 0, 0, h); v.addColorStop(0, 'rgba(0,0,0,.75)'); v.addColorStop(0.18, 'rgba(0,0,0,0)'); v.addColorStop(0.82, 'rgba(0,0,0,0)'); v.addColorStop(1, 'rgba(0,0,0,.75)'); c.fillStyle = v; c.fillRect(0, 0, w, h); c.restore();
  c.strokeStyle = '#d6b872'; c.lineWidth = 1.5; c.beginPath(); c.roundRect(0, 0, w, h, h * 0.12); c.stroke();
  c.fillStyle = '#d9d2bb'; c.font = `11px ${font}`; c.textAlign = 'center'; for (let l = 420; l <= 680; l += 10) { const big = l % 50 === 0; c.fillRect(X(l) - 0.5, h + 5, 1, big ? 10 : 5); if (big) c.fillText(l, X(l), h + 28); }
}
