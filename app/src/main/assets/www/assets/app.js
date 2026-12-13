const $ = (selector) => document.querySelector(selector);
function setupBonecoSwitch() {
  const sw = $('#switch');
  if (!sw) return;
  const power = sw.querySelector('.power');
  const status = $('#status');
  const label = $('#switchLabel');
  const hint = $('#hint');
  let ignoreClick = false;
  let dragging = false;
  const setState = (on) => {
    sw.classList.toggle('on', on);
    sw.setAttribute('aria-checked', String(on));
    status.textContent = on ? 'ATIVADO' : 'DESATIVADO';
    status.classList.toggle('on', on);
    label.textContent = on ? 'ON' : 'OFF';
    hint.textContent = on ? 'Boneco lento ativado' : 'Toque para ativar';
    try { localStorage.setItem('boneco_lento_enabled', String(on)); } catch {}
  };
  try { setState(localStorage.getItem('boneco_lento_enabled') === 'true'); } catch { setState(false); }
  sw.addEventListener('click', (event) => {
    if (ignoreClick) { ignoreClick = false; return; }
    if (event.target.closest('.power')) return;
    setState(!sw.classList.contains('on'));
  });
  sw.addEventListener('keydown', (event) => {
    if (event.key === 'Enter' || event.key === ' ') { event.preventDefault(); setState(!sw.classList.contains('on')); }
  });
  power.addEventListener('pointerdown', (event) => {
    if (event.button !== undefined && event.button !== 0) return;
    event.preventDefault(); dragging = true; sw.classList.add('dragging'); power.setPointerCapture(event.pointerId);
  });
  power.addEventListener('pointermove', (event) => {
    if (!dragging) return;
    const track = sw.getBoundingClientRect();
    const knob = power.getBoundingClientRect();
    const pad = 12;
    const next = Math.max(pad, Math.min(track.width - knob.width - pad, event.clientX - track.left - knob.width / 2));
    power.style.left = `${next}px`;
    setState(next + knob.width / 2 >= track.width / 2);
  });
  const finishDrag = (event) => {
    if (!dragging) return;
    dragging = false; sw.classList.remove('dragging');
    if (power.hasPointerCapture(event.pointerId)) power.releasePointerCapture(event.pointerId);
    power.style.left = ''; ignoreClick = true; window.setTimeout(() => { ignoreClick = false; }, 450);
  };
  power.addEventListener('pointerup', finishDrag);
  power.addEventListener('pointercancel', finishDrag);
}
document.addEventListener('DOMContentLoaded', setupBonecoSwitch);
