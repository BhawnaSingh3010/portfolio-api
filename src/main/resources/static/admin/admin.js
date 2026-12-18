'use strict';
/*
 * Portfolio admin panel. Talks to the same-origin admin API with a Bearer JWT kept in sessionStorage
 * (cleared when the tab closes). Forms are generated from the SECTIONS schema below; all content is written
 * with textContent / input values, never innerHTML, so stored text cannot inject markup.
 */
const API = '/api/v1';
const $ = sel => document.querySelector(sel);

// ---------- schema: one entry per content type ----------
const SORT = { name: 'sortOrder', label: 'Sort order', type: 'number', hint: 'Lower numbers show first.' };
const SECTIONS = {
  profile: {
    label: 'Profile', path: '/admin/profile', singleton: true,
    hint: 'Hero, about and contact details.',
    fields: [
      { name: 'fullName', label: 'Full name', type: 'text', required: true },
      { name: 'headline', label: 'Headline', type: 'text', required: true },
      { name: 'statusText', label: 'Status badge', type: 'text' },
      { name: 'experienceYears', label: 'Years of experience', type: 'text', hint: 'Shown as text, e.g. ~3 or 3+' },
      { name: 'heroLead', label: 'Hero intro', type: 'textarea' },
      { name: 'typedPhrases', label: 'Rotating hero phrases', type: 'lines', hint: 'One per line.' },
      { name: 'about', label: 'About me', type: 'textarea', rows: 8, hint: 'Leave a blank line between paragraphs.' },
      { name: 'focus', label: 'Focus', type: 'text' },
      { name: 'location', label: 'Location', type: 'text' },
      { name: 'email', label: 'Email', type: 'text' },
      { name: 'linkedinUrl', label: 'LinkedIn URL', type: 'text', hint: 'Must start with https://' },
      { name: 'githubUrl', label: 'GitHub URL', type: 'text', hint: 'Must start with https://' },
      { name: 'openToWork', label: 'Open to work', type: 'checkbox' }
    ]
  },
  stats: {
    label: 'Stats', path: '/admin/stats', hint: 'The four numbers under the hero.',
    title: x => `${x.value} · ${x.label}`,
    fields: [{ name: 'value', label: 'Value', type: 'text', required: true, hint: 'e.g. 100+, ~3 yrs, <200 ms' },
             { name: 'label', label: 'Label', type: 'text', required: true }, SORT]
  },
  experience: {
    label: 'Experience', path: '/admin/experience',
    title: x => `${x.title} · ${x.company}`, sub: x => x.period,
    fields: [{ name: 'title', label: 'Role', type: 'text', required: true },
             { name: 'company', label: 'Company', type: 'text', required: true },
             { name: 'location', label: 'Location', type: 'text' },
             { name: 'period', label: 'Period', type: 'text', hint: 'e.g. Apr 2024 – Present' },
             { name: 'bullets', label: 'Bullet points', type: 'lines', rows: 8, hint: 'One per line.' }, SORT]
  },
  projects: {
    label: 'Projects', path: '/admin/projects',
    title: x => x.title, sub: x => x.summary, badge: x => (x.visible ? '' : 'hidden'),
    fields: [{ name: 'title', label: 'Title', type: 'text', required: true },
             { name: 'summary', label: 'Summary', type: 'textarea' },
             { name: 'status', label: 'Status badge', type: 'text', hint: 'e.g. IN PRODUCTION' },
             { name: 'metrics', label: 'Impact metrics', type: 'metrics', hint: 'One per line: value | label (max 4), e.g. −30% | onboarding time' },
             { name: 'highlights', label: 'Highlights', type: 'lines', rows: 6, hint: 'One per line.' },
             { name: 'tags', label: 'Tech tags', type: 'csv', hint: 'Comma-separated.' },
             { name: 'visible', label: 'Visible on the site', type: 'checkbox', default: true }, SORT]
  },
  skillGroups: {
    label: 'Skills', path: '/admin/skill-groups',
    title: x => x.name, sub: x => (x.skills || []).join(', '),
    fields: [{ name: 'name', label: 'Group name', type: 'text', required: true },
             { name: 'skills', label: 'Skills', type: 'csv', hint: 'Comma-separated.' }, SORT]
  },
  achievements: {
    label: 'Achievements', path: '/admin/achievements',
    title: x => `${x.icon || ''} ${x.title}`, sub: x => x.description,
    fields: [{ name: 'title', label: 'Title', type: 'text', required: true },
             { name: 'description', label: 'Description', type: 'textarea' },
             { name: 'icon', label: 'Icon (emoji)', type: 'text' }, SORT]
  },
  education: {
    label: 'Education', path: '/admin/education',
    title: x => x.degree, sub: x => `${x.institution} · ${x.period || ''}`,
    fields: [{ name: 'degree', label: 'Degree', type: 'text', required: true },
             { name: 'institution', label: 'Institution', type: 'text', required: true },
             { name: 'period', label: 'Period', type: 'text' },
             { name: 'grade', label: 'Grade', type: 'text' }, SORT]
  },
  resume: { label: 'Resume', resume: true, hint: 'Upload a new PDF (max 5 MB). The site\'s Download Resume button serves it.' }
};

// ---------- API client ----------
let token = sessionStorage.getItem('adminToken');

async function api(path, options = {}) {
  const headers = { ...(options.headers || {}) };
  if (token) headers.Authorization = `Bearer ${token}`;
  if (options.json !== undefined) {
    headers['Content-Type'] = 'application/json';
    options.body = JSON.stringify(options.json);
  }
  const res = await fetch(API + path, { ...options, headers });
  if (res.status === 401 && path !== '/auth/login') { logout('Your session expired. Please sign in again.'); throw new Error('unauthorized'); }
  if (!res.ok) {
    let problem = {};
    try { problem = await res.json(); } catch { /* not JSON */ }
    const fieldErrors = problem.errors ? Object.entries(problem.errors).map(([f, m]) => `${f}: ${m}`).join('\n') : '';
    throw new Error(fieldErrors || problem.detail || `Request failed (${res.status})`);
  }
  return res.status === 204 ? null : res.json();
}

// ---------- auth ----------
$('#login-form').addEventListener('submit', async e => {
  e.preventDefault();
  const f = new FormData(e.target);
  $('#login-error').textContent = '';
  try {
    const r = await api('/auth/login', { method: 'POST', json: { username: f.get('username'), password: f.get('password') } });
    token = r.accessToken;
    sessionStorage.setItem('adminToken', token);
    e.target.reset();
    showApp();
  } catch (err) {
    $('#login-error').textContent = err.message;
  }
});

function logout(message) {
  token = null;
  sessionStorage.removeItem('adminToken');
  $('#app-view').hidden = true;
  $('#login-view').hidden = false;
  $('#login-error').textContent = message || '';
}
$('#logout').addEventListener('click', () => logout());

// ---------- navigation ----------
let current = 'profile';

function showApp() {
  $('#login-view').hidden = true;
  $('#app-view').hidden = false;
  const tabs = $('#tabs');
  tabs.replaceChildren(...Object.entries(SECTIONS).map(([key, s]) => {
    const b = el('button', { type: 'button', text: s.label });
    b.dataset.key = key;
    b.addEventListener('click', () => open(key));
    return b;
  }));
  open(current);
}

async function open(key) {
  current = key;
  const s = SECTIONS[key];
  document.querySelectorAll('#tabs button').forEach(b => b.classList.toggle('active', b.dataset.key === key));
  $('#section-title').textContent = s.label;
  $('#section-hint').textContent = s.hint || '';
  $('#add').hidden = !!(s.singleton || s.resume);
  const box = $('#content');
  box.replaceChildren(el('p', { className: 'muted', text: 'Loading…' }));
  try {
    if (s.resume) return renderResume(box);
    if (s.singleton) {
      const data = await api(s.path);
      const btn = el('button', { type: 'button', className: 'primary', text: 'Edit profile' });
      btn.addEventListener('click', () => edit(key, data));
      return box.replaceChildren(card(data.fullName, data.headline, '', btn));
    }
    const items = await api(s.path);
    if (!items.length) return box.replaceChildren(el('p', { className: 'muted', text: 'Nothing here yet. Use + Add.' }));
    box.replaceChildren(...items.map(item => {
      const editBtn = el('button', { type: 'button', text: 'Edit' });
      editBtn.addEventListener('click', () => edit(key, item));
      const delBtn = el('button', { type: 'button', className: 'danger', text: 'Delete' });
      delBtn.addEventListener('click', () => remove(key, item));
      return card(s.title(item), s.sub ? s.sub(item) : '', s.badge ? s.badge(item) : '', editBtn, delBtn);
    }));
  } catch (err) {
    if (err.message !== 'unauthorized') box.replaceChildren(el('p', { className: 'error', text: err.message }));
  }
}
$('#add').addEventListener('click', () => edit(current, null));

function card(title, sub, badge, ...buttons) {
  const h = el('h3', { text: title || '' });
  if (badge) h.append(el('span', { className: 'badge', text: badge }));
  return el('div', { className: 'card item' }, [
    el('div', {}, [h, el('p', { text: sub || '' })]),
    el('div', { className: 'actions' }, buttons)
  ]);
}

// ---------- editor ----------
let editing = null;

function edit(key, item) {
  const s = SECTIONS[key];
  editing = { key, id: item && item.id };
  $('#editor-title').textContent = `${item ? 'Edit' : 'Add'} ${s.label.toLowerCase()}`;
  $('#editor-error').textContent = '';
  $('#editor-fields').replaceChildren(...s.fields.map(f => field(f, item ? item[f.name] : undefined)));
  $('#editor').showModal();
}

function field(f, value) {
  let input;
  if (f.type === 'checkbox') {
    input = el('input', { type: 'checkbox', name: f.name });
    input.checked = value === undefined ? (f.default ?? false) : !!value;
    return el('label', { className: 'check' }, [input, document.createTextNode(f.label)]);
  }
  if (f.type === 'textarea' || f.type === 'lines' || f.type === 'metrics') {
    input = el('textarea', { name: f.name });
    input.rows = f.rows || 4;
    input.value = f.type === 'lines' ? (value || []).join('\n')
      : f.type === 'metrics' ? (value || []).map(m => `${m.value} | ${m.label}`).join('\n')
      : (value ?? '');
  } else {
    input = el('input', { name: f.name, type: f.type === 'number' ? 'number' : 'text' });
    input.value = f.type === 'csv' ? (value || []).join(', ') : (value ?? (f.type === 'number' ? 0 : ''));
  }
  if (f.required) input.required = true;
  const children = [document.createTextNode(f.label), input];
  if (f.hint) children.push(el('span', { className: 'hint', text: f.hint }));
  return el('label', {}, children);
}

function readForm(s) {
  const form = $('#editor-form');
  const out = {};
  for (const f of s.fields) {
    const input = form.elements[f.name];
    const v = input.type === 'checkbox' ? input.checked : input.value;
    if (f.type === 'checkbox') out[f.name] = v;
    else if (f.type === 'number') out[f.name] = Number(v) || 0;
    else if (f.type === 'lines') out[f.name] = v.split('\n').map(x => x.trim()).filter(Boolean);
    else if (f.type === 'csv') out[f.name] = v.split(',').map(x => x.trim()).filter(Boolean);
    else if (f.type === 'metrics') {
      out[f.name] = v.split('\n').map(x => x.trim()).filter(Boolean).map(line => {
        const i = line.indexOf('|');
        return i < 0 ? { value: line, label: '' } : { value: line.slice(0, i).trim(), label: line.slice(i + 1).trim() };
      });
    } else out[f.name] = v.trim() === '' ? null : v.trim();
  }
  return out;
}

$('#editor-form').addEventListener('submit', async e => {
  e.preventDefault();
  const s = SECTIONS[editing.key];
  const body = readForm(s);
  $('#editor-save').disabled = true;
  try {
    if (s.singleton) await api(s.path, { method: 'PUT', json: body });
    else if (editing.id) await api(`${s.path}/${editing.id}`, { method: 'PUT', json: body });
    else await api(s.path, { method: 'POST', json: body });
    $('#editor').close();
    toast('Saved. The site shows it on the next page load.');
    open(editing.key);
  } catch (err) {
    if (err.message !== 'unauthorized') $('#editor-error').textContent = err.message;
  } finally {
    $('#editor-save').disabled = false;
  }
});
$('#editor-cancel').addEventListener('click', () => $('#editor').close());

async function remove(key, item) {
  const s = SECTIONS[key];
  if (!confirm(`Delete "${s.title(item)}"? This cannot be undone.`)) return;
  try {
    await api(`${s.path}/${item.id}`, { method: 'DELETE' });
    toast('Deleted.');
    open(key);
  } catch (err) {
    if (err.message !== 'unauthorized') alert(err.message);
  }
}

// ---------- resume ----------
async function renderResume(box) {
  const data = await fetch(API + '/portfolio').then(r => r.json());
  const r = data.resume || {};
  const info = r.available
    ? `Current: ${r.fileName} · ${(r.sizeBytes / 1024).toFixed(0)} KB · uploaded ${new Date(r.uploadedAt).toLocaleString()}`
    : 'No resume uploaded yet.';
  const link = el('a', { text: 'Download current', href: API + '/resume' });
  const input = el('input', { type: 'file', accept: 'application/pdf,.pdf' });
  const btn = el('button', { type: 'button', className: 'primary', text: 'Upload PDF' });
  const err = el('p', { className: 'error' });
  btn.addEventListener('click', async () => {
    err.textContent = '';
    if (!input.files.length) { err.textContent = 'Choose a PDF first.'; return; }
    const fd = new FormData();
    fd.append('file', input.files[0]);
    btn.disabled = true;
    try {
      await api('/admin/resume', { method: 'POST', body: fd });
      toast('Resume updated.');
      open('resume');
    } catch (e) {
      if (e.message !== 'unauthorized') err.textContent = e.message;
    } finally {
      btn.disabled = false;
    }
  });
  box.replaceChildren(el('div', { className: 'card upload' }, [el('p', { text: info }), r.available ? link : el('span'), input, btn, err]));
}

// ---------- helpers ----------
function el(tag, props = {}, children = []) {
  const node = document.createElement(tag);
  for (const [k, v] of Object.entries(props)) {
    if (k === 'text') node.textContent = v;
    else node[k] = v;
  }
  node.append(...children);
  return node;
}

let toastTimer;
function toast(message) {
  const t = $('#toast');
  t.textContent = message;
  t.classList.add('show');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => t.classList.remove('show'), 2600);
}

// ---------- start ----------
if (token) showApp(); else logout();
