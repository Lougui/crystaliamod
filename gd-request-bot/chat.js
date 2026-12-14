// Connexion au chat : YouTube (lecture sans quota + envoi via l'API officielle) ou Twitch (tmi.js).
// Expose un objet qui émet :
//   'message' -> { user, userId, text, isMod }
//   'status'  -> texte d'état (affiché sur le dashboard)
// et une méthode say(text) pour écrire dans le chat.
const EventEmitter = require('events');

function createChat(config, log) {
  const platform = String(config.platform || 'none').toLowerCase();
  if (platform === 'youtube') return new YouTubeChat(config.youtube || {}, log);
  if (platform === 'twitch') return new TwitchChat(config.twitch || {}, log);
  return new OfflineChat(log);
}

// ---------------------------------------------------------------- Mode test (pas de chat)
class OfflineChat extends EventEmitter {
  constructor(log) { super(); this.log = log; }
  start() { this.emit('status', 'Mode test (platform = "none") : utilise le simulateur du dashboard'); }
  say(text) { this.log('bot', `[non envoyé, mode test] ${text}`); }
}

// ---------------------------------------------------------------- Twitch
class TwitchChat extends EventEmitter {
  constructor(cfg, log) {
    super();
    this.cfg = cfg;
    this.log = log;
    this.channel = String(cfg.channel || '').replace(/^#/, '').toLowerCase();
  }

  start() {
    const tmi = require('tmi.js');
    const hasIdentity = this.cfg.bot_username && this.cfg.oauth_token;
    let token = String(this.cfg.oauth_token || '');
    if (token && !token.startsWith('oauth:')) token = 'oauth:' + token;
    this.client = new tmi.Client({
      options: { skipUpdatingEmotesets: true },
      logger: { info() {}, warn() {}, error() {} },
      connection: { reconnect: true, secure: true },
      identity: hasIdentity ? { username: this.cfg.bot_username, password: token } : undefined,
      channels: [this.channel],
    });
    this.client.on('connected', () => this.emit('status', `Connecté au chat Twitch #${this.channel}` + (hasIdentity ? '' : ' (lecture seule)')));
    this.client.on('disconnected', (reason) => this.emit('status', `Déconnecté de Twitch : ${reason}`));
    this.client.on('message', (channel, tags, message, self) => {
      if (self) return;
      const badges = tags.badges || {};
      this.emit('message', {
        user: tags['display-name'] || tags.username,
        userId: tags['user-id'] || tags.username,
        text: message,
        isMod: Boolean(tags.mod || badges.broadcaster),
      });
    });
    this.emit('status', 'Connexion à Twitch…');
    this.client.connect().catch((err) => this.emit('status', `Erreur Twitch : ${err.message || err}`));
  }

  say(text) {
    if (!this.client || !this.cfg.oauth_token) {
      this.log('bot', `[non envoyé, pas de token Twitch] ${text}`);
      return;
    }
    this.client.say(this.channel, text)
      .then(() => this.log('bot', text))
      .catch((err) => this.log('error', `Envoi Twitch impossible : ${err.message || err}`));
  }
}

// ---------------------------------------------------------------- YouTube
// Lecture : paquet "youtube-chat" (lit le chat public comme un navigateur, ne consomme aucun quota).
// Envoi   : YouTube Data API v3 avec le refresh_token obtenu via "npm run auth".
class YouTubeChat extends EventEmitter {
  constructor(cfg, log) {
    super();
    this.cfg = cfg;
    this.log = log;
    this.seen = new Set();
    this.recentlySent = [];
    this.sendQueue = Promise.resolve();
    this.accessToken = null;
    this.accessTokenExpiry = 0;
    this.liveChatId = null;
    this.liveId = null;
  }

  canSend() {
    return Boolean(this.cfg.client_id && this.cfg.client_secret && this.cfg.refresh_token);
  }

  start() {
    const { LiveChat } = require('youtube-chat');
    const raw = String(this.cfg.channel_id || '').trim();
    if (!raw || raw.includes('xxxx')) {
      this.emit('status', 'YouTube : renseigne "channel_id" dans config.json');
      return;
    }
    const id = raw.startsWith('@') ? { handle: raw } : { channelId: raw };

    const connect = async () => {
      this.startedAt = Date.now();
      this.liveChatId = null;
      const live = new LiveChat(id, 2000);
      live.on('start', (liveId) => {
        this.liveId = liveId;
        this.emit('status', `Connecté au chat YouTube (live ${liveId})` + (this.canSend() ? '' : ' — lecture seule : lance "npm run auth" pour que le bot puisse écrire'));
      });
      live.on('chat', (item) => this.onChatItem(item));
      live.on('error', (err) => {
        const msg = (err && err.message) || String(err);
        if (!/not found|finished live|live stream offline/i.test(msg)) this.log('error', `Chat YouTube : ${msg}`);
      });
      live.on('end', () => {
        this.emit('status', 'Le live YouTube est terminé. Nouvel essai dans 30 s…');
        setTimeout(connect, 30000);
      });
      const ok = await live.start();
      if (!ok) {
        this.emit('status', 'Aucun live YouTube en cours trouvé pour cette chaîne. Nouvel essai dans 30 s…');
        setTimeout(connect, 30000);
      }
    };
    this.emit('status', 'Recherche du live YouTube…');
    connect();
  }

  onChatItem(item) {
    if (!item || this.seen.has(item.id)) return;
    this.seen.add(item.id);
    if (this.seen.size > 5000) this.seen = new Set([...this.seen].slice(-1000));
    // Ignore l'historique déjà présent dans le chat au démarrage du programme.
    if (item.timestamp && item.timestamp.getTime() < this.startedAt - 5000) return;

    const text = (item.message || [])
      .map((m) => ('text' in m ? m.text : m.emojiText || m.alt || ''))
      .join('')
      .trim();
    if (!text) return;

    // Le bot écrit avec ton compte : on ignore nos propres messages quand ils reviennent du chat.
    const now = Date.now();
    this.recentlySent = this.recentlySent.filter((s) => now - s.time < 120000);
    const idx = this.recentlySent.findIndex((s) => s.text === text);
    if (idx !== -1) {
      this.recentlySent.splice(idx, 1);
      return;
    }

    this.emit('message', {
      user: String(item.author.name || 'viewer').replace(/^@/, ''),
      userId: item.author.channelId,
      text,
      isMod: Boolean(item.isOwner || item.isModerator),
    });
  }

  async getAccessToken() {
    if (this.accessToken && Date.now() < this.accessTokenExpiry - 60000) return this.accessToken;
    const res = await fetch('https://oauth2.googleapis.com/token', {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      body: new URLSearchParams({
        client_id: this.cfg.client_id,
        client_secret: this.cfg.client_secret,
        refresh_token: this.cfg.refresh_token,
        grant_type: 'refresh_token',
      }),
    });
    const data = await res.json();
    if (!res.ok) throw new Error(`token Google refusé (${data.error || res.status}). Relance "npm run auth".`);
    this.accessToken = data.access_token;
    this.accessTokenExpiry = Date.now() + (data.expires_in || 3600) * 1000;
    return this.accessToken;
  }

  async getLiveChatId() {
    if (this.liveChatId) return this.liveChatId;
    if (!this.liveId) throw new Error('aucun live détecté pour le moment');
    const token = await this.getAccessToken();
    const url = `https://www.googleapis.com/youtube/v3/videos?part=liveStreamingDetails&id=${encodeURIComponent(this.liveId)}`;
    const res = await fetch(url, { headers: { Authorization: `Bearer ${token}` } });
    const data = await res.json();
    const chatId = data.items && data.items[0] && data.items[0].liveStreamingDetails && data.items[0].liveStreamingDetails.activeLiveChatId;
    if (!chatId) throw new Error('liveChatId introuvable (le chat du live est-il activé ?)');
    this.liveChatId = chatId;
    return chatId;
  }

  say(text) {
    text = String(text).slice(0, 200); // limite YouTube : 200 caractères
    if (!this.canSend()) {
      this.log('bot', `[non envoyé, lance "npm run auth"] ${text}`);
      return;
    }
    // File d'envoi : un message à la fois, 1 s d'écart, pour ne pas se faire limiter.
    this.sendQueue = this.sendQueue.then(async () => {
      try {
        const token = await this.getAccessToken();
        const liveChatId = await this.getLiveChatId();
        this.recentlySent.push({ text, time: Date.now() });
        const res = await fetch('https://www.googleapis.com/youtube/v3/liveChat/messages?part=snippet', {
          method: 'POST',
          headers: { Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' },
          body: JSON.stringify({
            snippet: { liveChatId, type: 'textMessageEvent', textMessageDetails: { messageText: text } },
          }),
        });
        if (!res.ok) {
          const data = await res.json().catch(() => ({}));
          const reason = (data.error && (data.error.errors?.[0]?.reason || data.error.message)) || res.status;
          if (res.status === 403 || res.status === 404) this.liveChatId = null;
          throw new Error(reason === 'quotaExceeded' ? 'quota YouTube du jour épuisé' : String(reason));
        }
        this.log('bot', text);
      } catch (err) {
        this.log('error', `Envoi YouTube impossible (${err.message}) : ${text}`);
      }
      await new Promise((r) => setTimeout(r, 1000));
    });
  }
}

module.exports = { createChat };
