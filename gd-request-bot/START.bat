@echo off
title GD Request Bot
cd /d "%~dp0"

where node >nul 2>nul
if errorlevel 1 (
  echo.
  echo  Node.js n'est pas installe.
  echo  Telecharge la version LTS sur https://nodejs.org puis relance START.bat
  echo.
  pause
  exit /b
)

if not exist "node_modules" (
  echo  Premiere utilisation : installation des dependances...
  call npm install --no-fund --no-audit
  if errorlevel 1 (
    echo  L'installation a echoue. Verifie ta connexion internet puis relance START.bat
    pause
    exit /b
  )
)

node server.js
pause
