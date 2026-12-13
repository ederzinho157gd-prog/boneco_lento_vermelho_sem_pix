const $ = (selector) => document.querySelector(selector);
const licenseConfig = window.BONECO_LICENSE_CONFIG || {};
const licenseMessages = {
  invalid_key: 'Essa chave não é válida. Confira o código e tente novamente.',
  already_used: 'Essa chave já foi ativada em outro aparelho. Peça uma nova chave ao administrador.',
  expired: 'O prazo dessa chave terminou. Peça uma nova chave ao administrador.',
  revoked: 'Essa chave foi bloqueada pelo administrador.',
  service_unavailable: 'Não foi possível validar agora. Confira sua internet e tente de novo.',
  invalid_request: 'Não foi possível identificar este aparelho. Feche e abra o app novamente.',
};

function installId() {
  if (window.BonecoAndroid?.getInstallId) return window.BonecoAndroid.getInstallId();
  let id = localStorage.getItem('boneco_install_id');
  if (!id) {
    id = crypto.randomUUID();
    localStorage.setItem('boneco_install_id', id);
  }
  return id;
}

async function validateLicense(key) {
  if (!licenseConfig.supabaseUrl || !licenseConfig.publishableKey) {
    return { valid: false, reason: 'service_unavailable' };
  }
  try {
    const response = await fetch(`${licenseConfig.supabaseUrl.replace(/\/$/, '')}/functions/v1/activate-license`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', apikey: licenseConfig.publishableKey },
      body: JSON.stringify({ key, deviceId: installId() }),
    });
    return await response.json();
  } catch {
    return { valid: false, reason: 'service_unavailable' };
  }
}

function showGate(message = '') {
  $('#licenseGate').hidden = false;
  $('#bonecoContent').hidden = true;
  const output = $('#licenseMessage');
  output.textContent = message;
  output.className = `license-message${message ? ' error' : ''}`;
}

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

async function enterApp(key) {
  const result = await validateLicense(key);
  if (!result.valid) {
    const message = licenseMessages[result.reason] || 'Chave não autorizada.';
    localStorage.removeItem('boneco_license_key');
    showGate(message);
    return false;
  }
  localStorage.setItem('boneco_license_key', key.trim().toUpperCase());
  $('#licenseGate').hidden = true;
  $('#bonecoContent').hidden = false;
  $('#licenseMessage').textContent = '';
  setupBonecoSwitch();
  return true;
}

document.addEventListener('DOMContentLoaded', async () => {
  $('licenseForm').addEventListener('submit', async (event) => {
    event.preventDefault();
    const button = $('licenseSubmit');
    button.disabled = true;
    button.textContent = 'VALIDANDO…';
    await enterApp($('licenseKey').value);
    button.disabled = false;
    button.textContent = 'ATIVAR CHAVE';
  });

  const savedKey = localStorage.getItem('boneco_license_key');
  if (!savedKey) showGate();
  else await enterApp(savedKey);
});
