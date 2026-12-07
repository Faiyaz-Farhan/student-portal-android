@echo off
title Student Portal - Android Phone Server
cd /d "%~dp0"
echo Starting Student Portal Mobile Server...
echo Make sure your phone and PC are on the same Wi-Fi network.
echo.
node server.js
pause
