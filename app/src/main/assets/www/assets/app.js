const $ = (selector) => document.querySelector(selector);
const $$ = (selector) => [...document.querySelectorAll(selector)];

const FEATURE_LABELS = {
  fanshoot_sensitivity: 'Fanshoot Sensibilidade',
  recoil_control: 'Reduzir recuo',
  aim_precision: 'Aumentar precisão',
  input_lag: 'Retirar input lag',
};

const STORAGE_KEYS = {
  boneco: 'st_boneco_lento_enabled',
  proSettings: 'st_shinotrick_pro_settings',
  account: 'st_shinotrick_account',
};

const emptySettings = () => Object.fromEntries(Object.keys(FEATURE_LABELS).map((feature) => [feature, false]));

let account = null;
let settings = emptySettings();
let authMode = 'login';

function loadLocalState() {
  try {
    const savedSettings = JSON.parse(localStorage.getItem(STORAGE_KEYS.proSettings) || 'null');
    if (savedSettings && typeof savedSettings === 'object') {
      settings = { ...emptySettings(), ...savedSettings };
    }
  } catch {}
  try {
    const savedAccount = JSON.parse(localStorage.getItem(STORAGE_KEYS.account) || 'null');
    if (savedAccount && savedAccount.email) {
      account = savedAccount;
    }
  } catch {}
}

function saveLocalSettings() {
  try {
    localStorage.setItem(STORAGE_KEYS.proSettings, JSON.stringify(settings));
  } catch {}
}

function saveLocalAccount() {
  try {
    if (account) localStorage.setItem(STORAGE_KEYS.account, JSON.stringify(account));
    else localStorage.removeItem(STORAGE_KEYS.account);
  } catch {}
}

function selectTab(name) {
  $$('.tabs button').forEach((button) => {
    const selected = button.dataset.page === name;
    button.classList.toggle('selected', selected);
    button.setAttribute('aria-selected', String(selected));
  });
  const isPro = name === 'pro';
  $('#bonecoContent').style.display = isPro ? 'none' : '';
  $('#proPanel').classList.toggle('visible', isPro);
}

function paintAccount() {
  $('#accountSummary').textContent = account ? `Conta: ${account.email}` : 'Shinotrick Pro liberado';
  $('#accountButton').textContent = account ? 'Minha conta' : 'Vincular conta';
  $('#accountFields').hidden = !!account;
  $('#signedInPanel').hidden = !account;
  if (account) $('#signedInEmail').textContent = account.email;
}

function paintToggle(feature, enabled) {
  const button = document.querySelector(`[data-feature="${feature}"]`);
  if (!button) return;
  button.classList.toggle('on', !!enabled);
  button.setAttribute('aria-checked', String(!!enabled));
  const state = button.querySelector('.toggle-state');
  if (state) state.textContent = enabled ? 'ATIVADO' : 'DESATIVADO';
}

function paintAllToggles() {
  Object.keys(FEATURE_LABELS).forEach((feature) => paintToggle(feature, settings[feature]));
}

function showToast(message) {
  const toast = $('#toast');
  toast.textContent = message;
  toast.classList.add('show');
  window.clearTimeout(showToast.timer);
  showToast.timer = window.setTimeout(() => toast.classList.remove('show'), 3200);
}

function openAccount(mode = 'login') {
  authMode = mode;
  $('#accountDialogTitle').textContent = account ? 'CONTA VINCULADA' : (mode === 'register' ? 'CRIAR CONTA' : 'ENTRAR NA CONTA');
  $('#authModeHint').textContent = mode === 'register' ? 'Crie sua conta para salvar suas configurações.' : 'Entre para vincular suas preferências à sua conta.';
  $('#passwordConfirmation').hidden = mode !== 'register';
  $('#accountSubmit').textContent = mode === 'register' ? 'CRIAR CONTA' : 'ENTRAR';
  $('#accountModeToggle').textContent = mode === 'register' ? 'Já tenho conta. Entrar' : 'Ainda não tenho conta. Criar conta';
  if (!$('#accountDialog').open) $('#accountDialog').showModal();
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
    const wasOn = sw.classList.contains('on');
    sw.classList.toggle('on', on);
    sw.setAttribute('aria-checked', String(on));
    status.textContent = on ? 'ATIVADO' : 'DESATIVADO';
    status.classList.toggle('on', on);
    label.textContent = on ? 'ON' : 'OFF';
    hint.textContent = on ? 'Boneco lento ativado' : 'Toque para ativar';
    if (wasOn !== on) {
      try { localStorage.setItem(STORAGE_KEYS.boneco, String(on)); } catch {}
    }
  };

  try {
    setState(localStorage.getItem(STORAGE_KEYS.boneco) === 'true');
  } catch {
    setState(false);
  }

  sw.addEventListener('click', (event) => {
    if (ignoreClick) { ignoreClick = false; return; }
    if (event.target.closest('.power')) return;
    setState(!sw.classList.contains('on'));
  });

  sw.addEventListener('keydown', (event) => {
    if (event.key === 'Enter' || event.key === ' ') {
      event.preventDefault();
      setState(!sw.classList.contains('on'));
    }
  });

  power.addEventListener('pointerdown', (event) => {
    if (event.button !== undefined && event.button !== 0) return;
    event.preventDefault();
    dragging = true;
    sw.classList.add('dragging');
    power.setPointerCapture(event.pointerId);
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
    dragging = false;
    sw.classList.remove('dragging');
    if (power.hasPointerCapture(event.pointerId)) power.releasePointerCapture(event.pointerId);
    power.style.left = '';
    ignoreClick = true;
    window.setTimeout(() => { ignoreClick = false; }, 450);
  };

  power.addEventListener('pointerup', finishDrag);
  power.addEventListener('pointercancel', finishDrag);
}

function setup() {
  loadLocalState();
  setupBonecoSwitch();
  paintAccount();
  paintAllToggles();

  $$('.tabs button').forEach((button) => {
    button.addEventListener('click', () => selectTab(button.dataset.page));
  });

  // Top fingerprint button: removed previous social/pro unlock function, now shows only BY SHINOFFX
  $('#quickProButton').addEventListener('click', () => {
    showToast('BY SHINOFFX');
  });

  $('#accountButton').addEventListener('click', () => openAccount('login'));
  $('#accountModeToggle').addEventListener('click', () => openAccount(authMode === 'login' ? 'register' : 'login'));

  $('#accountForm').addEventListener('submit', (event) => {
    event.preventDefault();
    const email = $('#accountEmail').value.trim();
    const password = $('#accountPassword').value;
    if (authMode === 'register' && password !== $('#accountPasswordConfirm').value) {
      return showToast('As senhas não conferem.');
    }
    account = { email };
    saveLocalAccount();
    paintAccount();
    $('#accountDialog').close();
    $('#accountForm').reset();
    showToast(authMode === 'register' ? 'Conta criada e vinculada!' : 'Conta conectada!');
  });

  $('#logoutButton').addEventListener('click', () => {
    account = null;
    saveLocalAccount();
    paintAccount();
    $('#accountDialog').close();
    showToast('Você saiu da conta.');
  });

  $$('.pro-toggle').forEach((button) => {
    button.addEventListener('click', () => {
      const feature = button.dataset.feature;
      const enabled = button.getAttribute('aria-checked') !== 'true';
      settings[feature] = enabled;
      saveLocalSettings();
      paintToggle(feature, enabled);
      showToast(`${FEATURE_LABELS[feature]} ${enabled ? 'ativado' : 'desativado'}.`);
    });
  });

  $$('[data-close]').forEach((button) => {
    button.addEventListener('click', () => {
      const dialog = document.getElementById(button.dataset.close);
      if (dialog?.open) dialog.close();
    });
  });
}

document.addEventListener('DOMContentLoaded', setup);
