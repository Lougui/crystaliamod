// GD Request Bot : urne de tirage pondéré + filtres GDBrowser + bot de règles + dashboard + overlay OBS.
const fs = require('fs');
const path = require('path');
const http = require('http');
const express = require('express');
const { Server } = require('socket.io');
const { createChat } = require('./chat');

const CONFIG_FILE = path.join(__dirname, 'config.json');
const BLACKLIST_FILE = path.join(__dirname, 'blacklist_ids.json');
const STATE_FILE = path.join(__dirname, 'state.json');
const NEW_LIVE_AFTER_HOURS = 8; // si le programme n'a pas tourné depuis 8 h, on repart sur un live tout neuf

// ---------------------------------------------------------------- Fichiers JSON
function readJSON(file, fallback) {
  try {
    return JSON.parse(fs.readFileSync(file, 'utf8').replace(/^﻿/, ''));
  } catch (err) {
    if (err.code === 'ENOENT') return fallback;
    console.error(`\n[ERREUR] ${path.basename(file)} est invalide : ${err.message}`);
    console.error('Vérifie les virgules et les guillemets (tu peux coller le fichier sur https://jsonlint.com).\n');
    process.exit(1);
  }
}
function writeJSON(file, data) {
  fs.writeFileSync(file, JSON.stringify(data, null, 2));
}

const config = readJSON(CONFIG_FILE, null);
if (!config) {
  console.error('[ERREUR] config.json introuvable.');
  process.exit(1);
}
const F = config.filters || {};
const R = config.rules_bot || {};
const COOLDOWN_MS = (config.requests?.user_cooldown_minutes ?? 15) * 60000;

function loadBlacklist() {
  const list = readJSON(BLACKLIST_FILE, []);
  return new Set((Array.isArray(list) ? list : []).map(String));
}

function freshState() {
  return { urn: [], current: null, played: [], cooldowns: {}, safeMode: false, updatedAt: Date.now() };
}
let state = { ...freshState(), ...readJSON(STATE_FILE, {}) };
if (Date.now() - (state.updatedAt || 0) > NEW_LIVE_AFTER_HOURS * 3600000) {
  state = { ...freshState(), safeMode: state.safeMode || false };
}
function saveState() {
  const now = Date.now();
  for (const [k, until] of Object.entries(state.cooldowns)) if (until < now) delete state.cooldowns[k];
  state.updatedAt = now;
  writeJSON(STATE_FILE, state);
}

// ---------------------------------------------------------------- Serveur web
const app = express();
const server = http.createServer(app);
const io = new Server(server);
app.use(express.static(path.join(__dirname, 'public')));
app.get('/', (req, res) => res.redirect('/admin'));
app.get('/admin', (req, res) => res.sendFile(path.join(__dirname, 'public', 'admin.html')));
app.get('/overlay', (req, res) => res.sendFile(path.join(__dirname, 'public', 'overlay.html')));

let chatStatus = 'Démarrage…';
const logs = [];
function log(type, text) {
  const entry = { time: Date.now(), type, text };
  logs.push(entry);
  if (logs.length > 80) logs.shift();
  console.log(`[${new Date().toLocaleTimeString('fr-FR')}] ${type.toUpperCase().padEnd(6)} ${text}`);
  io.emit('log', entry);
}

function publicState() {
  return {
    urn: state.urn,
    current: state.current,
    playedCount: state.played.length,
    safeMode: state.safeMode,
    chatStatus,
    overlay: config.overlay || {},
  };
}
function broadcast() {
  saveState();
  io.emit('state', publicState());
}

// ---------------------------------------------------------------- Chat
const chat = createChat(config, log);
chat.on('status', (s) => {
  chatStatus = s;
  log('info', s);
  io.emit('state', publicState());
});
chat.on('message', (msg) => handleChatMessage(msg).catch((err) => log('error', err.stack || String(err))));

function say(text) {
  chat.say(String(text).replace(/\s+/g, ' ').trim());
}
function short(s, max = 40) {
  s = String(s || '');
  return s.length > max ? s.slice(0, max - 1) + '…' : s;
}

// ---------------------------------------------------------------- Filtres GDBrowser
function normalize(s) {
  return String(s || '').toLowerCase().normalize('NFD').replace(/[̀-ͯ]/g, '');
}
function escapeRegex(s) {
  return s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
}
// Cherche un mot "entier" (évite que "ban" bloque "banana" ou que "corn" bloque "unicorn").
function findWord(text, words) {
  const t = normalize(text);
  for (const w of words || []) {
    const word = normalize(w).trim();
    if (!word) continue;
    const re = new RegExp(`(^|[^a-z0-9])${escapeRegex(word)}($|[^a-z0-9])`);
    if (re.test(t)) return w;
  }
  return null;
}

async function gdbrowser(pathname) {
  const base = String(F.gdbrowser_url || 'https://gdbrowser.com').replace(/\/+$/, '');
  const res = await fetch(base + pathname, {
    headers: { 'User-Agent': 'GD-Request-Bot/1.0 (local stream tool)' },
    signal: AbortSignal.timeout(10000),
  });
  const body = (await res.text()).trim();
  if (body === '-1' || body === '') return null; // "-1" = introuvable / aucun résultat pour GDBrowser
  if (!res.ok) throw new Error(`HTTP ${res.status}`);
  return JSON.parse(body);
}

// Renvoie { ok: true, level, warn } ou { ok: false, reason }
async function checkLevel(id) {
  let level;
  try {
    level = await gdbrowser(`/api/level/${id}`);
  } catch (err) {
    log('error', `GDBrowser (niveau ${id}) : ${err.message}`);
    return { ok: false, reason: "couldn't reach GDBrowser, try again in a moment" };
  }
  if (!level || typeof level !== 'object' || !level.id) return { ok: false, reason: "this level doesn't exist" };

  const stars = Number(level.stars) || 0;
  const objects = Number(level.objects) || 0;
  const likes = Number(level.likes) || 0;
  const downloads = Number(level.downloads) || 0;
  const difficulty = String(level.difficulty || 'Unknown');

  if (state.safeMode && stars <= 0) return { ok: false, reason: 'Safe Mode is ON, only rated levels are accepted right now' };
  if (F.max_objects && objects > F.max_objects) return { ok: false, reason: `too many objects (${objects.toLocaleString('en-US')} > ${F.max_objects.toLocaleString('en-US')})` };
  if ((F.excluded_difficulties || []).some((d) => normalize(d) === normalize(difficulty))) return { ok: false, reason: `${difficulty} levels are not accepted` };
  if (F.reject_disliked !== false && (level.disliked || likes < 0)) return { ok: false, reason: 'this level is disliked' };
  const badWord = findWord(`${level.name}\n${level.description}\n${level.author}`, F.blacklist_words);
  if (badWord) return { ok: false, reason: 'the title, description or creator contains a banned word' };

  let comments;
  try {
    comments = await gdbrowser(`/api/comments/${id}?count=${Math.max(1, F.comments_to_check || 20)}`);
  } catch (err) {
    log('error', `GDBrowser (commentaires ${id}) : ${err.message}`);
    return { ok: false, reason: "couldn't check the level's comments, try again in a moment" };
  }
  if (Array.isArray(comments)) {
    for (const c of comments) {
      const hit = findWord(c.content, F.comment_alert_words);
      if (hit) {
        log('info', `Niveau ${id} refusé : commentaire de ${c.username} contient "${hit}" → ${short(c.content, 120)}`);
        return { ok: false, reason: 'recent comments flag this level (NSFW/troll)' };
      }
    }
  }

  const warn = stars <= 0 && downloads < (F.warn_max_downloads ?? 500);
  return {
    ok: true,
    warn,
    level: {
      id: String(level.id),
      name: String(level.name || '?'),
      creator: String(level.author || '-'),
      difficulty,
      stars,
      objects,
      likes,
      downloads,
    },
  };
}

// ---------------------------------------------------------------- Urne
const pendingIds = new Set();
const pendingUsers = new Set();

function userKey(msg) {
  return String(msg.userId || msg.user).toLowerCase();
}

async function handleRequest(msg, arg) {
  const at = `@${msg.user}`;
  const key = userKey(msg);
  if (!/^\d{1,10}$/.test(arg || '') || Number(arg) <= 0) {
    say(`${at} Usage: !req <LevelID> (numbers only, e.g. !req 128).`);
    return;
  }
  const id = String(Number(arg));

  const mine = state.urn.find((e) => e.userKey === key);
  if (mine) return say(`${at} You already have a level in the pot ("${short(mine.name, 30)}"). 1 level at a time!`);
  if (pendingUsers.has(key)) return;
  const until = state.cooldowns[key];
  if (until && until > Date.now()) {
    const min = Math.ceil((until - Date.now()) / 60000);
    return say(`${at} Your level was just played, you can request again in ${min} min.`);
  }
  if (loadBlacklist().has(id)) return reject(msg, id, 'this level is blacklisted');
  if (state.urn.some((e) => e.id === id) || pendingIds.has(id)) return reject(msg, id, 'it is already in the pot');
  if (state.played.includes(id)) return reject(msg, id, 'it was already played this stream');

  pendingIds.add(id);
  pendingUsers.add(key);
  try {
    const result = await checkLevel(id);
    if (!result.ok) return reject(msg, id, result.reason);
    // Re-vérifie après l'attente réseau (l'état a pu changer entre-temps).
    if (state.urn.some((e) => e.userKey === key || e.id === id)) return;

    const entry = {
      ...result.level,
      user: msg.user,
      userKey: key,
      tickets: 1,
      warn: result.warn,
      addedAt: Date.now(),
    };
    state.urn.push(entry);
    broadcast();
    log('req', `+ "${entry.name}" (${id}) par ${entry.creator}, demandé par ${msg.user}${entry.warn ? ' ⚠️ à vérifier' : ''}`);
    say(`${at} ✅ "${short(entry.name, 32)}" by ${short(entry.creator, 20)} (${id}) is in the pot! ${state.urn.length} level(s) in. Good luck!`);
  } finally {
    pendingIds.delete(id);
    pendingUsers.delete(key);
  }
}

function reject(msg, id, reason) {
  log('reject', `${msg.user} → ${id} refusé : ${reason}`);
  say(`@${msg.user} ❌ Level ${id} rejected: ${reason}.`);
}

function drawLevel() {
  if (!state.urn.length) return { error: "L'urne est vide." };
  const pool = state.urn.map((e) => e.name);
  const total = state.urn.reduce((sum, e) => sum + e.tickets, 0);
  let r = Math.random() * total;
  let index = state.urn.length - 1;
  for (let i = 0; i < state.urn.length; i++) {
    r -= state.urn[i].tickets;
    if (r < 0) { index = i; break; }
  }
  const [winner] = state.urn.splice(index, 1);
  const chance = Math.round((winner.tickets / total) * 100);
  for (const e of state.urn) e.tickets += 1; // les perdants gagnent un ticket
  state.current = { ...winner, pickedAt: Date.now(), chance };
  state.played.push(winner.id);
  state.cooldowns[winner.userKey] = Date.now() + COOLDOWN_MS;
  io.emit('draw', { winner: state.current, pool, remaining: state.urn.length }); // avant l'état : l'overlay cache le gagnant pendant la roulette
  broadcast();
  log('draw', `🎲 "${winner.name}" (${winner.id}) tiré au sort, demandé par ${winner.user} (${winner.tickets} ticket(s), ${chance}% de chances)`);
  say(`@${winner.user} Your level "${short(winner.name, 40)}" (${winner.id}) was picked!`);
  return { winner: state.current };
}

function removeFromUrn(id) {
  const i = state.urn.findIndex((e) => e.id === String(id));
  if (i === -1) return null;
  const [entry] = state.urn.splice(i, 1);
  broadcast();
  return entry;
}

function setSafeMode(on, by) {
  state.safeMode = Boolean(on);
  broadcast();
  log('info', `Safe Mode ${state.safeMode ? 'ACTIVÉ' : 'désactivé'} (${by})`);
}

// ---------------------------------------------------------------- Bot de règles
let lastRulesAt = 0;
let messagesSinceReminder = 0;
let lastReminderAt = Date.now();
const triggerPhrases = (R.trigger_phrases || []).map(normalize);
const loneIdRegex = new RegExp(`^\\s*#?\\d{${R.lone_id_min_digits || 8},${R.lone_id_max_digits || 9}}\\s*$`);

function maybeExplainRules(msg) {
  const text = normalize(msg.text);
  const asks = triggerPhrases.some((p) => p && text.includes(p)) || loneIdRegex.test(msg.text);
  if (!asks) return;
  const cooldown = (R.cooldown_seconds ?? 20) * 1000;
  if (Date.now() - lastRulesAt < cooldown) return;
  lastRulesAt = Date.now();
  say(`@${msg.user} ${R.message}`);
}

setInterval(() => {
  const interval = (R.reminder_interval_minutes ?? 12) * 60000;
  if (Date.now() - lastReminderAt < interval) return;
  if (messagesSinceReminder < (R.reminder_min_messages ?? 15)) return;
  lastReminderAt = Date.now();
  messagesSinceReminder = 0;
  say(R.reminder_message);
}, 15000);

// ---------------------------------------------------------------- Messages du chat
async function handleChatMessage(msg) {
  const text = String(msg.text || '').trim();
  if (!text) return;
  messagesSinceReminder++;

  const [cmd, arg] = text.split(/\s+/);
  const command = cmd.toLowerCase();

  if (command === '!req') return handleRequest(msg, arg);

  if (command === '!safemode') {
    if (!msg.isMod) return;
    const value = String(arg || '').toLowerCase();
    if (value !== 'on' && value !== 'off') return say(`@${msg.user} Usage: !safemode on / !safemode off`);
    setSafeMode(value === 'on', msg.user);
    return say(value === 'on'
      ? 'Safe Mode is ON: only rated levels (stars > 0) are accepted for now.'
      : 'Safe Mode is OFF: unrated levels are accepted again.');
  }

  if (text.startsWith('!')) return;
  maybeExplainRules(msg);
}

// ---------------------------------------------------------------- Actions du dashboard
io.on('connection', (socket) => {
  socket.emit('state', publicState());
  socket.emit('logs', logs);

  socket.on('draw', (ack) => {
    const result = drawLevel();
    if (typeof ack === 'function') ack(result);
  });
  socket.on('remove', (id) => {
    const entry = removeFromUrn(id);
    if (entry) log('info', `Retiré de l'urne : "${entry.name}" (${entry.id}) de ${entry.user}`);
  });
  socket.on('blacklist', (id) => {
    id = String(id);
    if (!/^\d+$/.test(id)) return;
    const list = loadBlacklist();
    list.add(id);
    writeJSON(BLACKLIST_FILE, [...list]);
    const entry = removeFromUrn(id);
    if (state.current && state.current.id === id) {
      state.current = null;
      broadcast();
    }
    log('info', `ID ${id} ajouté à la blacklist${entry ? ` (retiré de l'urne : "${entry.name}" de ${entry.user})` : ''}`);
  });
  socket.on('safemode', (on) => setSafeMode(on, 'dashboard'));
  socket.on('clearCurrent', () => {
    state.current = null;
    broadcast();
  });
  socket.on('newLive', () => {
    state = { ...freshState(), safeMode: state.safeMode };
    broadcast();
    log('info', 'Nouveau live : urne, niveaux joués et cooldowns remis à zéro.');
  });
  socket.on('simulate', (msg) => {
    if (!msg || !msg.text) return;
    const user = String(msg.user || 'TestViewer').slice(0, 30);
    log('info', `[simulation] ${user}: ${msg.text}`);
    handleChatMessage({ user, userId: 'sim:' + user.toLowerCase(), text: String(msg.text), isMod: Boolean(msg.isMod) })
      .catch((err) => log('error', err.stack || String(err)));
  });
});

// ---------------------------------------------------------------- Démarrage
const PORT = config.port || 3000;
const HOST = config.host || '127.0.0.1';
server.on('error', (err) => {
  if (err.code === 'EADDRINUSE') console.error(`\n[ERREUR] Le port ${PORT} est déjà utilisé. Le bot tourne peut-être déjà, ou change "port" dans config.json.\n`);
  else console.error(err);
  process.exit(1);
});
server.listen(PORT, HOST, () => {
  const base = `http://localhost:${PORT}`;
  console.log('\n==============================================');
  console.log('  GD Request Bot démarré');
  console.log(`  Dashboard : ${base}/admin`);
  console.log(`  Overlay   : ${base}/overlay  (Browser Source OBS 1920x1080)`);
  console.log('  Ferme cette fenêtre pour arrêter le bot.');
  console.log('==============================================\n');
  saveState();
  chat.start();
  // Sous Windows, ouvre directement le dashboard dans le navigateur.
  if (process.platform === 'win32') require('child_process').exec(`start "" "${base}/admin"`);
});
