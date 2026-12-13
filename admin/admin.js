const $ = (id) => document.getElementById(id);
const CONFIG_KEY = 'boneco_admin_project';
let project = null;
let accessToken = null;

function message(text, bad = true) {
  $('notice').textContent = text;
  $('notice').style.color = bad ? '#ffaaa0' : '#8de2a7';
}
function baseUrl() { return project.url.replace(/\/$/, ''); }
function headers(token = null) {
  return { apikey: project.key, ...(token ? { Authorization: `Bearer ${token}` } : {}), 'Content-Type': 'application/json' };
}
async function manage(body) {
  const response = await fetch(`${baseUrl()}/functions/v1/manage-licenses`, {
    method: 'POST', headers: headers(accessToken), body: JSON.stringify(body),
  });
  const data = await response.json();
  if (!response.ok) throw new Error(data.error || 'Não foi possível concluir a solicitação.');
  return data;
}
function date(value) { return value ? new Date(value).toLocaleString('pt-BR') : '—'; }

async function loadLicenses() {
  const data = await manage({ action: 'list' });
  const rows = $('licenses');
  rows.replaceChildren();
  for (const item of data.licenses || []) {
    const row = document.createElement('tr');
    const state = item.revoked_at ? 'Bloqueada' : item.activated_at ? (new Date(item.expires_at) <= new Date() ? 'Expirada' : 'Ativa') : 'Disponível';
    const cells = [item.customer_name || '—', `${item.duration_days} dias`, date(item.activated_at), date(item.expires_at), state];
    for (const value of cells) {
      const cell = document.createElement('td');
      cell.textContent = value;
      if (value === 'Bloqueada' || value === 'Expirada') cell.className = 'badge bad';
      if (value === 'Disponível' || value === 'Ativa') cell.className = 'badge';
      row.append(cell);
    }
    const action = document.createElement('td');
    if (!item.revoked_at) {
      const button = document.createElement('button');
      button.className = 'revoke'; button.textContent = 'Bloquear';
      button.addEventListener('click', async () => {
        if (!confirm('Bloquear esta chave agora?')) return;
        try { await manage({ action: 'revoke', id: item.id }); await loadLicenses(); message('Chave bloqueada.', false); }
        catch (error) { message(error.message); }
      });
      action.append(button);
    }
    row.append(action); rows.append(row);
  }
}

function showPanel() {
  $('configCard').hidden = true;
  $('loginCard').hidden = true;
  $('panel').hidden = false;
  loadLicenses().catch((error) => message(error.message));
}

try { project = JSON.parse(localStorage.getItem(CONFIG_KEY) || 'null'); } catch {}
if (project?.url && project?.key) {
  $('projectUrl').value = project.url;
  $('publishableKey').value = project.key;
  $('loginCard').hidden = false;
}
$('saveConfig').addEventListener('click', () => {
  const url = $('projectUrl').value.trim();
  const key = $('publishableKey').value.trim();
  if (!/^https:\/\/[a-z0-9-]+\.supabase\.co\/?$/i.test(url) || key.length < 20) return message('Confira a URL do projeto e a publishable key.');
  project = { url, key };
  localStorage.setItem(CONFIG_KEY, JSON.stringify(project));
  $('loginCard').hidden = false;
  message('Configuração salva neste navegador.', false);
});
$('loginForm').addEventListener('submit', async (event) => {
  event.preventDefault();
  try {
    const response = await fetch(`${baseUrl()}/auth/v1/token?grant_type=password`, {
      method: 'POST', headers: headers(), body: JSON.stringify({ email: $('email').value.trim(), password: $('password').value }),
    });
    const data = await response.json();
    if (!response.ok) throw new Error(data.msg || data.message || 'E-mail ou senha inválidos.');
    accessToken = data.access_token;
    showPanel();
    message('Login realizado.', false);
  } catch (error) { message(error.message); }
});
$('createForm').addEventListener('submit', async (event) => {
  event.preventDefault();
  const button = event.submitter;
  button.disabled = true;
  try {
    const data = await manage({ action: 'create', customerName: $('customerName').value, days: Number($('days').value) });
    const box = $('newKey');
    box.hidden = false; box.replaceChildren();
    const code = document.createElement('strong'); code.textContent = data.key; box.append(code);
    const note = document.createElement('div'); note.textContent = `Válida por ${data.days} dias a partir da primeira ativação. Só poderá ser ativada em um aparelho.`; box.append(note);
    const copy = document.createElement('button'); copy.textContent = 'Copiar chave';
    copy.addEventListener('click', async () => { await navigator.clipboard.writeText(data.key); copy.textContent = 'Copiada'; });
    box.append(copy);
    $('createForm').reset(); $('days').value = 30;
    await loadLicenses(); message('Chave criada. Copie e envie para a pessoa.', false);
  } catch (error) { message(error.message); }
  finally { button.disabled = false; }
});
$('logout').addEventListener('click', () => { accessToken = null; $('panel').hidden = true; $('loginCard').hidden = false; message('Sessão encerrada.', false); });
