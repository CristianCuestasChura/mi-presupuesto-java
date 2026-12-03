'use strict';

const byId = id => document.getElementById(id);
const money = value => value === null || value === undefined ? 'Sin definir' :
  'Bs ' + Number(value).toLocaleString('es-BO', {minimumFractionDigits: 2, maximumFractionDigits: 2});
const names = {ALIMENTACION: 'Alimentación', TRANSPORTE: 'Transporte', EDUCACION: 'Educación',
  SALUD: 'Salud', ENTRETENIMIENTO: 'Entretenimiento'};
const categoryName = value => names[value] || value;
const tone = status => status === 'EXCEDIDO' ? 'danger' :
  status === 'CERCA DEL LÍMITE' ? 'warning' : status === 'OK' ? 'ok' : '';
let config;
let refreshToken = 0;

function notify(id, text, style = 'info') {
  const node = byId(id);
  node.textContent = text;
  node.className = 'notice ' + style;
  node.hidden = !text;
}

async function request(path, options = {}) {
  const response = await fetch('/api' + path, {...options, headers: {'Accept': 'application/json',
    ...(options.body ? {'Content-Type': 'application/json'} : {}), ...options.headers}});
  if (!response.ok) {
    let message = 'No se pudo completar la operación (' + response.status + ').';
    try { message = (await response.json()).error || message; } catch (_) { /* keep fallback */ }
    throw new Error(message);
  }
  return response;
}

async function json(path, options) {
  return (await request(path, options)).json();
}

function element(tag, text, className) {
  const node = document.createElement(tag);
  if (text !== undefined) node.textContent = text;
  if (className) node.className = className;
  return node;
}

function populate(select, categories) {
  for (const category of categories) {
    const option = element('option', categoryName(category));
    option.value = category;
    select.append(option);
  }
}

function renderSummary(rows, count) {
  const budgeted = rows.filter(row => row.budget !== null);
  const sum = (items, key) => items.reduce((total, row) => total + Number(row[key] || 0), 0);
  const remaining = sum(budgeted, 'remaining');
  byId('totalBudget').textContent = budgeted.length ? money(sum(budgeted, 'budget')) : 'Sin definir';
  byId('totalSpent').textContent = money(sum(rows, 'total'));
  byId('remaining').textContent = budgeted.length ? money(remaining) : 'Sin definir';
  byId('remaining').classList.toggle('negative', remaining < 0);
  byId('alerts').textContent = rows.filter(row => ['warning', 'danger'].includes(tone(row.status))).length;
  byId('expenseCount').textContent = count + ' movimientos registrados';
  const body = byId('summaryRows');
  body.replaceChildren();
  const chart = byId('chart');
  chart.replaceChildren();
  const max = Math.max(1, ...rows.map(row => Number(row.total)));
  for (const row of rows) {
    const tr = element('tr');
    for (const value of [categoryName(row.category), money(row.budget), money(row.total),
      row.remaining === null ? 'No aplica' : money(row.remaining)]) {
      tr.append(element('td', value));
    }
    const status = element('td');
    status.append(element('span', row.status, 'status ' + tone(row.status)));
    tr.append(status);
    body.append(tr);
    const chartRow = element('div', undefined, 'chart-row');
    const track = element('div', undefined, 'track');
    const bar = element('div', undefined, 'bar ' + tone(row.status));
    bar.style.width = (Number(row.total) / max * 100) + '%';
    track.append(bar);
    chartRow.append(element('span', categoryName(row.category)), track, element('strong', money(row.total)));
    chart.append(chartRow);
  }
}

function renderHistory(rows) {
  const body = byId('historyRows');
  body.replaceChildren();
  if (!rows.length) {
    const tr = element('tr');
    const td = element('td', 'No hay gastos para este periodo y filtro.', 'muted');
    td.colSpan = 4;
    tr.append(td);
    body.append(tr);
    return;
  }
  for (const row of [...rows].sort((a,b) => b.date.localeCompare(a.date))) {
    const tr = element('tr');
    for (const value of [row.date, row.description, categoryName(row.category), money(row.amount)]) {
      tr.append(element('td', value));
    }
    body.append(tr);
  }
}

async function refresh() {
  const month = byId('month').value;
  if (!month) return;
  const token = ++refreshToken;
  const query = '?month=' + encodeURIComponent(month);
  try {
    const [summary, allExpenses] = await Promise.all([json('/summary' + query), json('/expenses' + query)]);
    if (token !== refreshToken) return;
    renderSummary(summary, allExpenses.length);
    const filter = byId('filter').value;
    renderHistory(filter ? allExpenses.filter(row => row.category === filter) : allExpenses);
    notify('globalMessage', '');
  } catch (error) {
    if (token === refreshToken) notify('globalMessage', error.message, 'danger');
  }
}

async function submit(form, messageId, action) {
  const button = form.querySelector('button[type=submit]');
  button.disabled = true;
  notify(messageId, '');
  try { await action(); } catch (error) { notify(messageId, error.message, 'danger'); }
  finally { button.disabled = false; }
}

async function showReport(format) {
  try {
    const response = await request('/summary?month=' + encodeURIComponent(byId('month').value) +
      '&format=' + format, {headers: {'Accept': format === 'text' ? 'text/plain' : 'application/json'}});
    byId('reportTitle').textContent = 'Resumen mensual · ' + format.toUpperCase();
    byId('reportContent').textContent = await response.text();
    byId('reportDialog').showModal();
  } catch (error) { notify('globalMessage', error.message, 'danger'); }
}

async function init() {
  try {
    config = await json('/config');
    byId('author').textContent = config.author;
    byId('month').value = config.today.slice(0, 7);
    byId('expenseDate').value = config.today;
    byId('maxAmount').textContent = 'Máximo por gasto: ' + money(config.maxExpense);
    byId('alertThreshold').textContent = 'Umbral de alerta: ' + config.alertPercent + ' %';
    for (const id of ['expenseCategory', 'budgetCategory', 'filter']) populate(byId(id), config.categories);
    await refresh();
  } catch (error) { notify('globalMessage', 'No se pudo conectar con el servidor local. ' + error.message, 'danger'); }
}

byId('month').addEventListener('change', refresh);
byId('filter').addEventListener('change', refresh);
byId('budgetForm').addEventListener('submit', event => {
  event.preventDefault();
  submit(event.currentTarget, 'budgetMessage', async () => {
    const result = await json('/budgets', {method: 'POST', body: JSON.stringify({
      category: byId('budgetCategory').value, amount: byId('budgetAmount').value})});
    notify('budgetMessage', 'Presupuesto guardado: ' + categoryName(result.category) + ' · ' + money(result.budget), 'ok');
    byId('budgetAmount').value = '';
    await refresh();
  });
});
byId('expenseForm').addEventListener('submit', event => {
  event.preventDefault();
  submit(event.currentTarget, 'expenseMessage', async () => {
    const result = await json('/expenses', {method: 'POST', body: JSON.stringify({
      category: byId('expenseCategory').value, amount: byId('expenseAmount').value,
      date: byId('expenseDate').value, description: byId('expenseDescription').value})});
    notify('expenseMessage', 'Gasto registrado. Total de la categoría: ' + money(result.total) +
      (result.alert ? ' · ALERTA: ' + result.alert : ''), result.alert ? tone(result.alert) : 'ok');
    byId('expenseAmount').value = '';
    byId('expenseDescription').value = '';
    byId('month').value = result.expense.date.slice(0, 7);
    await refresh();
  });
});
byId('reportText').addEventListener('click', () => showReport('text'));
byId('reportJson').addEventListener('click', () => showReport('json'));
byId('closeReport').addEventListener('click', () => byId('reportDialog').close());
document.querySelectorAll('nav a').forEach(link => link.addEventListener('click', () => {
  document.querySelectorAll('nav a').forEach(item => item.classList.remove('active'));
  link.classList.add('active');
}));
init();
