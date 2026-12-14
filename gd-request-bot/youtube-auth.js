// Autorise le bot à écrire dans ton chat YouTube (à lancer une fois : "npm run auth").
// Ouvre la page de connexion Google, récupère le refresh_token et l'enregistre dans config.json.
const fs = require('fs');
const path = require('path');
const http = require('http');
const { exec } = require('child_process');

const CONFIG_FILE = path.join(__dirname, 'config.json');
const config = JSON.parse(fs.readFileSync(CONFIG_FILE, 'utf8').replace(/^﻿/, ''));
const yt = config.youtube || {};

if (!yt.client_id || !yt.client_secret) {
  console.error('\n[ERREUR] Remplis d\'abord "client_id" et "client_secret" dans la partie "youtube" de config.json.');
  console.error('Voir le guide d\'installation (README.md), étape YouTube.\n');
  process.exit(1);
}

const PORT = 53682;
const REDIRECT = `http://127.0.0.1:${PORT}`;
const authUrl = 'https://accounts.google.com/o/oauth2/v2/auth?' + new URLSearchParams({
  client_id: yt.client_id,
  redirect_uri: REDIRECT,
  response_type: 'code',
  scope: 'https://www.googleapis.com/auth/youtube.force-ssl',
  access_type: 'offline',
  prompt: 'consent',
});

const server = http.createServer(async (req, res) => {
  const url = new URL(req.url, REDIRECT);
  const code = url.searchParams.get('code');
  const error = url.searchParams.get('error');
  if (!code && !error) { res.writeHead(404); res.end(); return; }
  res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8' });

  if (error) {
    res.end(`<h2>Autorisation refusée (${error}). Tu peux fermer cette page.</h2>`);
    console.error(`\n[ERREUR] Autorisation refusée : ${error}\n`);
    return finish(1);
  }
  try {
    const tokenRes = await fetch('https://oauth2.googleapis.com/token', {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      body: new URLSearchParams({
        code,
        client_id: yt.client_id,
        client_secret: yt.client_secret,
        redirect_uri: REDIRECT,
        grant_type: 'authorization_code',
      }),
    });
    const data = await tokenRes.json();
    if (!tokenRes.ok || !data.refresh_token) throw new Error(data.error_description || data.error || 'pas de refresh_token reçu');

    const fresh = JSON.parse(fs.readFileSync(CONFIG_FILE, 'utf8').replace(/^﻿/, ''));
    fresh.youtube = { ...(fresh.youtube || {}), refresh_token: data.refresh_token };
    fs.writeFileSync(CONFIG_FILE, JSON.stringify(fresh, null, 2));

    res.end('<h2>✅ C\'est bon ! Le bot peut écrire dans ton chat YouTube. Tu peux fermer cette page.</h2>');
    console.log('\n✅ refresh_token enregistré dans config.json. Lance maintenant START.bat (ou "npm start").\n');
    finish(0);
  } catch (err) {
    res.end(`<h2>Erreur : ${String(err.message).replace(/</g, '&lt;')}</h2>`);
    console.error(`\n[ERREUR] ${err.message}\n`);
    finish(1);
  }
});

function finish(code) {
  setTimeout(() => { server.close(); process.exit(code); }, 500);
}

server.listen(PORT, '127.0.0.1', () => {
  console.log('\nOuverture de la page de connexion Google…');
  console.log('Si rien ne s\'ouvre, copie ce lien dans ton navigateur :\n');
  console.log(authUrl + '\n');
  const opener = process.platform === 'win32' ? `start "" "${authUrl}"`
    : process.platform === 'darwin' ? `open "${authUrl}"` : `xdg-open "${authUrl}"`;
  exec(opener, () => {});
});
