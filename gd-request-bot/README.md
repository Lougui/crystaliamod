# GD Request Bot

Programme local pour les lives Geometry Dash « Level Request » sur YouTube (ou Twitch) :

- **Urne à tirage pondéré** : `!req <ID>`, 1 niveau par viewer, +1 ticket à chaque tirage perdu, cooldown après passage, anti-doublons.
- **Filtres GDBrowser** : niveau inexistant, trop d'objets, difficulté exclue, mots bannis, niveau disliké, commentaires suspects, blacklist locale. Badge « ⚠️ Vérifier » pour les niveaux non rated et peu téléchargés. Commande `!safemode on/off`.
- **Bot de règles en anglais** : répond aux questions, rappel automatique toutes les 12 min si le chat est actif, réponse à chaque `!req`, annonce du gagnant.
- **Dashboard** (`/admin`) et **overlay OBS** (`/overlay`) avec animation de roulette.

## Arborescence

```
gd-request-bot/
├── START.bat            ← double-clic pour lancer le bot
├── AUTH-YOUTUBE.bat     ← double-clic une seule fois pour autoriser le bot à écrire sur YouTube
├── config.json          ← TOUS les réglages
├── blacklist_ids.json   ← IDs bannis (modifiable à la main ou depuis le dashboard)
├── package.json
├── server.js            ← urne, filtres, bot de règles, serveur web
├── chat.js              ← connexion au chat YouTube / Twitch
├── youtube-auth.js      ← autorisation Google (utilisé par AUTH-YOUTUBE.bat)
└── public/
    ├── admin.html       ← ton dashboard
    └── overlay.html     ← l'overlay OBS
```

`state.json` (urne en cours, niveaux joués, cooldowns) et `node_modules/` sont créés automatiquement au premier lancement.

---

## Installation pas à pas (Windows)

### 1. Installer Node.js (une seule fois)

Télécharge la version **LTS** sur <https://nodejs.org>, installe-la avec les options par défaut, puis redémarre ton PC.

### 2. Mettre le dossier en place

Télécharge `gd-request-bot.zip`, fais *Extraire tout…*, puis place le dossier `gd-request-bot` où tu veux (par ex. `Documents\gd-request-bot`).

### 3. Tester tout de suite, sans chat

Dans `config.json`, mets `"platform": "none"`, puis double-clique sur **START.bat**.
Au premier lancement, le programme installe ses dépendances (environ 30 secondes), puis ouvre `http://localhost:3000/admin`.
Dans le dashboard, le bloc **« Simuler un message du chat »** te permet d'essayer `!req 128`, `how to request?`, `!safemode on` (case « modérateur » cochée), etc. Les réponses du bot s'affichent dans le **Journal**.

Pour arrêter le bot, ferme la fenêtre noire.

### 4a. Brancher YouTube

Dans `config.json`, mets `"platform": "youtube"`.

**Lire le chat (obligatoire, gratuit, sans clé)**
Renseigne `"channel_id"` : c'est l'ID de ta chaîne, qui commence par `UC…`. Tu le trouves sur <https://www.youtube.com/account_advanced> (« ID de la chaîne »). Ton handle (`"@TonPseudo"`) fonctionne aussi.
Le bot trouve tout seul ton live public en cours. Lance-le une fois le live démarré ; s'il démarre avant, il réessaie toutes les 30 secondes.

À ce stade, le bot lit déjà le chat et remplit l'urne, mais il ne peut pas encore écrire : ses réponses s'affichent seulement dans le Journal du dashboard.

**Autoriser le bot à écrire dans le chat (une seule fois, environ 10 minutes)**

1. Va sur <https://console.cloud.google.com> et connecte-toi avec le compte Google de ta chaîne.
2. En haut, ouvre le sélecteur de projet, puis **Nouveau projet**. Nomme-le `GD Request Bot` et clique sur **Créer**.
3. Menu ☰ → **API et services** → **Bibliothèque** : cherche **YouTube Data API v3**, puis clique sur **Activer**.
4. Menu ☰ → **API et services** → **Écran de consentement OAuth** (ou « Google Auth Platform ») → **Commencer** : donne un nom d'application et ton e-mail, puis choisis le type **Externe**.
5. Dans **Audience**, clique sur **Publier l'application** (« En production »).
   ⚠️ Si tu restes en mode « Test », Google invalide l'autorisation au bout de 7 jours.
6. Menu ☰ → **API et services** → **Identifiants** → **Créer des identifiants** → **ID client OAuth**, avec le type **Application de bureau**.
   Copie l'**ID client** et le **Code secret** dans `config.json` (`"client_id"` et `"client_secret"`), puis enregistre le fichier.
7. Double-clique sur **AUTH-YOUTUBE.bat**. Une page Google s'ouvre : choisis ta chaîne.
   Si Google affiche « Application non validée », clique sur **Paramètres avancés**, puis sur **Accéder à GD Request Bot**. C'est ta propre application, tu peux continuer.
   Le `refresh_token` est ensuite enregistré automatiquement dans `config.json`.
8. Relance **START.bat**. Le statut en haut du dashboard doit afficher « Connecté au chat YouTube ».

> 💡 **Quota YouTube** : Google donne 10 000 unités par jour et par projet. Lire le chat ne coûte rien, mais chaque message envoyé par le bot coûte environ 50 unités, soit **environ 190 messages par jour**. C'est largement suffisant pour un live de quelques heures. Si le quota est épuisé, le bot continue de fonctionner (urne, dashboard, overlay) mais n'écrit plus dans le chat jusqu'au lendemain (remise à zéro vers 9 h, heure de Paris). Tu peux demander une hausse du quota dans la Google Cloud Console.
>
> Le bot écrit avec le compte que tu as autorisé à l'étape 7. Pour qu'il ait un nom distinct, crée un second compte Google ou une chaîne secondaire, nomme-le modérateur de ton live, et autorise **ce** compte-là à l'étape 7.

### 4b. Brancher Twitch (au lieu de YouTube)

1. Dans `config.json`, mets `"platform": "twitch"` et `"channel"` (le nom de ta chaîne).
2. Connecte-toi à Twitch avec le compte qui doit écrire : ton compte ou un compte bot.
3. Va sur <https://twitchtokengenerator.com>, choisis **Bot Chat Token** et autorise.
4. Copie l'**Access Token** dans `"oauth_token"`, et le pseudo de ce compte dans `"bot_username"`.
5. Si c'est un compte bot, nomme-le modérateur : tape `/mod NomDuBot` dans ton chat.

### 5. Ajouter l'overlay dans OBS

1. Dans ta scène, clique sur **+** (Sources), puis **Navigateur** (*Browser*).
2. URL : `http://localhost:3000/overlay`
3. Largeur `1920`, Hauteur `1080`, puis **OK**. Le fond est transparent automatiquement.
4. Laisse la source en plein écran : la carte « Now Playing » est en bas à gauche, et la roulette apparaît au centre pendant un tirage.

Le dashboard s'ouvre tout seul au lancement. Sinon, l'adresse est `http://localhost:3000/admin`. Tu peux aussi l'ajouter dans OBS via *Docks* → *Docks de navigateur personnalisés*.

---

## Pendant le live

- **🎲 Tirer un niveau au sort** : lance le tirage pondéré, copie l'ID gagnant dans ton presse-papiers (il ne reste qu'à faire Ctrl+V dans GD), lance la roulette sur l'overlay et mentionne le gagnant dans le chat.
- **🗑️** retire un niveau de l'urne. **⛔** le retire et ajoute son ID à `blacklist_ids.json` pour toujours.
- **🛡️ Safe Mode** (ou `!safemode on` / `!safemode off` dans le chat, réservé à toi et à tes modos) : seuls les niveaux rated sont acceptés.
- **🔄 Nouveau live** vide l'urne, la liste des niveaux déjà joués et les cooldowns. C'est fait automatiquement si le bot n'a pas tourné depuis 8 h.
- Si le programme plante ou si tu le fermes, l'urne est conservée dans `state.json` : relance simplement START.bat.

## Réglages (`config.json`)

Après chaque modification, enregistre le fichier, ferme la fenêtre du bot et relance START.bat.

| Réglage | Rôle |
|---|---|
| `port` / `host` | Adresse du serveur (`3000`). Mets `host` à `"0.0.0.0"` seulement si OBS tourne sur un autre PC du réseau. |
| `platform` | `"youtube"`, `"twitch"` ou `"none"` (mode test). |
| `requests.user_cooldown_minutes` | Délai avant qu'un viewer puisse redemander après le passage de son niveau. |
| `filters.max_objects` | Limite d'objets (anti-lag / anti-crash). |
| `filters.excluded_difficulties` | Difficultés refusées, écrites comme sur GDBrowser : `"Easy Demon"`, `"Insane"`, `"Extreme Demon"`, `"Unrated"`, etc. |
| `filters.reject_disliked` | Refuse les niveaux au score de likes négatif. |
| `filters.blacklist_words` | Mots interdits dans le titre, la description ou le nom du créateur. |
| `filters.comment_alert_words` | Mots d'alerte cherchés dans les `comments_to_check` commentaires les plus récents. |
| `filters.warn_max_downloads` | Seuil du badge « ⚠️ Vérifier » pour les niveaux non rated. |
| `rules_bot.*` | Cooldown du bot de règles, phrases déclencheuses, taille d'un « ID posté seul », textes, rappel périodique. |
| `overlay.roll_duration_ms` | Durée de la roulette (en millisecondes). |
| `overlay.winner_display_seconds` | Durée d'affichage du gagnant au centre de l'écran. |

Les mots sont cherchés comme des mots entiers, sans tenir compte des majuscules : `ban` ne bloque pas `banana`, et `corn` ne bloque pas `unicorn`.

## Problèmes courants

- **« config.json est invalide »** : il manque une virgule ou un guillemet. Colle le fichier sur <https://jsonlint.com> pour trouver l'erreur.
- **« Le port 3000 est déjà utilisé »** : le bot tourne déjà dans une autre fenêtre. Sinon, change `port` (et l'URL dans OBS).
- **« Aucun live YouTube en cours trouvé »** : le live doit être **public** et déjà démarré. Vérifie `channel_id`.
- **« Envoi YouTube impossible »** : relance AUTH-YOUTUBE.bat. Si le message parle de quota, attends le lendemain.
- **« couldn't reach GDBrowser »** : gdbrowser.com est lent ou en panne. Le viewer peut retenter quelques secondes plus tard.
