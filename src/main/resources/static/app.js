// Shared helpers for the CareerBoost frontend.
// Same origin when served by Spring Boot; falls back to localhost:8080 when opened as a file.
const API = location.protocol.startsWith('http') ? '' : 'http://localhost:8080';

const session = {
  _get(k) { try { return localStorage.getItem(k); } catch { return null; } },
  get token() { return this._get('cb_token'); },
  get email() { return this._get('cb_email'); },
  get role() { return this._get('cb_role'); },
  save(auth) {
    try {
      localStorage.setItem('cb_token', auth.token);
      localStorage.setItem('cb_email', auth.email);
      localStorage.setItem('cb_role', auth.role);
    } catch { /* storage blocked */ }
  },
  clear() { try { ['cb_token', 'cb_email', 'cb_role'].forEach(k => localStorage.removeItem(k)); } catch { } }
};

async function api(path, { method = 'GET', body } = {}) {
  const headers = { 'Content-Type': 'application/json' };
  if (session.token) headers.Authorization = 'Bearer ' + session.token;
  let res;
  try {
    res = await fetch(API + path, { method, headers, body: body ? JSON.stringify(body) : undefined });
  } catch {
    throw new Error('Серверге қосылу мүмкін емес. Backend іске қосылғанын тексеріңіз.');
  }
  if (res.status === 401 && session.token) {
    session.clear();
    location.href = 'login.html';
    throw new Error('Сессия аяқталды, қайта кіріңіз');
  }
  const text = await res.text();
  let data = null;
  try { data = text ? JSON.parse(text) : null; } catch { data = null; }
  if (!res.ok) {
    const FIELD = { email: 'Email', password: 'Құпиясөз', title: 'Лауазым', fullName: 'Аты-жөні', summary: 'Өзі туралы', skills: 'Дағдылар' };
    const KNOWN = {
      'Invalid credentials': 'Email немесе құпиясөз қате',
      'Email already registered': 'Бұл email тіркелген',
      'Resume not found': 'Резюме табылмады',
      'Access denied': 'Рұқсат жоқ'
    };
    let msg = (data && (KNOWN[data.error] || data.error)) || ('Қате: ' + res.status);
    if (data && data.fields) msg = Object.entries(data.fields).map(([f, m]) => (FIELD[f] || f) + ': ' + m).join(' · ');
    throw new Error(msg);
  }
  return data;
}

function showMessage(el, text, ok = false) {
  el.textContent = text;
  el.className = 'msg ' + (ok ? 'ok' : 'err');
  el.hidden = !text;
}

function formData(form) {
  return Object.fromEntries(new FormData(form).entries());
}

function initials(name) {
  return (name || '?').trim().split(/\s+/).slice(0, 2).map(p => p[0] || '').join('').toUpperCase() || '?';
}

function toast(text, type = 'ok') {
  let box = document.querySelector('.toasts');
  if (!box) { box = document.createElement('div'); box.className = 'toasts'; document.body.append(box); }
  const t = document.createElement('div');
  t.className = 'toast ' + type;
  const ic = document.createElement('span'); ic.className = 'ic'; ic.textContent = type === 'err' ? '!' : '✓';
  const tx = document.createElement('span'); tx.textContent = text;
  t.append(ic, tx);
  box.append(t);
  setTimeout(() => { t.classList.add('out'); setTimeout(() => t.remove(), 300); }, 2800);
}

// sticky top bar gets a border once the page is scrolled
addEventListener('scroll', () => document.querySelector('.topbar')?.classList.toggle('scrolled', scrollY > 4), { passive: true });
