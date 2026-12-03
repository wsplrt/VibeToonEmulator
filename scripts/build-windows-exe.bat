@echo off
echo == VibeToon Windows Build ==
where java >nul 2>&1
if %ERRORLEVEL%==0 (
  echo [1/2] Kotlin .exe...
  gradlew.bat :app-desktop:packageExe --info
) else (
  echo JDK not found — skipping Gradle
)
echo [2/2] Electron .exe...
call npm ci
call npm run build
call npx electron-builder --win --x64
echo Done. Check release\VibeToon Setup 0.5.0.exe
pause
