@echo off
title Autorisation YouTube
cd /d "%~dp0"
if not exist "node_modules" call npm install --no-fund --no-audit
node youtube-auth.js
pause
