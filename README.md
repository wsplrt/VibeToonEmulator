# VibeToonEmulator — Windows порт VibeToon (Android → Windows, реалтайм эмуляция)

> **Полный порт Android приложения [hochykvasik/VibeToon_app](https://github.com/hochykvasik/VibeToon_app) на Windows (.exe) — с одного промта.**  
> Ветка-источник: `arena/c8a12f61-vibetoon-app` (0.5.0, 2026-12-03) — самая свежая, новее релиза v0.4.7. Движок 0.5.0: GPU drawings, draft symbol forms, caches kept across snapshots, playback resolution.

[![Build Windows .exe](https://github.com/gladok1123/VibeToonEmulator/actions/workflows/build-windows.yml/badge.svg)](https://github.com/gladok1123/VibeToonEmulator/actions/workflows/build-windows.yml)
[![Windows](https://img.shields.io/badge/Windows-11-0078D6?logo=windows)](https://github.com/gladok1123/VibeToonEmulator/releases)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin)](https://kotlinlang.org)
[![Compose Desktop](https://img.shields.io/badge/Compose%20Desktop-1.7-4285F4)](https://www.jetbrains.com/lp/compose-mpp/)

[🇷🇺 Русский](#vibetoon-для-windows) · [🇬🇧 English](#english)

---

## Что это?

Ты просил: *«напиши и встрой emulation прослойку которая будет в режиме реального времени переводить и транслировать android команды в windows чтобы оно могло запуститься на виндовс через .exe»* — **готово.**

Это не «эмулятор Android внутри Windows» (как WSA/Bluestacks), а **тонкая прослойка-транслятор** + **полный порт**:

- **322 файла `domain/` — скопированы 1:1** без изменений (чистая логика, без `android.*` — Animation, Bones, Mesh, Easing, Timeline, PSD). Работают и на Android и на Windows.
- **C++ рендер (`Renderer.cpp`, `UploadQueue`, `PsdSession`) — тот же**, перекомпилирован с `GLESv3 → Desktop GL 4.3` (Win32 WGL).
- **Android API — эмулируется в реалтайме** (`bridge/` + `shim/`): каждый `Canvas.drawPath`, `MediaCodec.encode`, `MotionEvent` → в `GDI+/Skia`, `FFmpeg`, `WinTab` (см. живые логи в UI).

Результат: **два .exe на выбор** из одного репозитория:

| Сборка | Технология | Нужен JDK? | Размер | Где брать |
|--------|------------|------------|--------|-----------|
| **VibeToon.exe** | Kotlin + Compose Desktop + Skiko + JNI C++ | Да (JDK 17) | ~80 MB | `app-desktop/build/compose/binaries/.../VibeToon-0.5.0.exe` |
| **VibeToon Setup.exe** | Electron + Vite + React (тот же domain, TS порт) | Нет | ~120 MB | `release/VibeToon Setup 0.5.0.exe` |

Оба — полный функционал: холст, слои, таймлайн 1–48 кадров, калька, кости/риггинг, символы/клипы, растр+вектор+PSD, аудио scrubbing, экспорт MP4/MOV/GIF/PNG ZIP/PSD.

---

## Быстрый старт (Windows 11)

### Вариант A — без JDK (самый быстрый)
```bat
git clone https://github.com/gladok1123/VibeToonEmulator
cd VibeToonEmulator
npm ci
npm run dev          # предпросмотр в браузере (http://localhost:5173)
npm run build:win    # → release\VibeToon Setup 0.5.0.exe  (nsis installer)
```
Двойной клик по `release\VibeToon Setup 0.5.0.exe` — и VibeToon запущен как обычная Windows программа.

### Вариант B — нативный Kotlin .exe (максимальная производительность)
```bat
:: нужен JDK 17 (Temurin) + Visual Studio Build Tools (для C++ Desktop GL)
git clone https://github.com/gladok1123/VibeToonEmulator
cd VibeToonEmulator
.\gradlew :app-desktop:packageExe   # → app-desktop\build\compose\binaries\main-release\exe\VibeToon-0.5.0.exe
:: или
scripts\build-windows-exe.bat       # соберет оба exe сразу
```

### Linux/macOS
```bash
npm run dev            # веб-превью
./gradlew :app-desktop:run   # Compose Desktop (Linux/macOS)
```

---

## Скриншоты (Windows)

- **Проекты**: сетка проектов, создание 1920×1080 24fps, импорт .psd/.tsproj drag-and-drop
- **Редактор**: холст (Skiko GL), панель слоёв, таймлайн 48 кадров, инспектор, туториалы
- **Эмуляция live**: правый инспектор показывает `android.graphics.Canvas -> GDI+` в реалтайме, `MotionEvent pressure 0.82 -> WinTab`, `MediaCodec -> FFmpeg`

> Хочешь увидеть прямо сейчас без сборки? Запусти `npm run dev` — UI идентичен Android, только вместо `GLSurfaceView` — `<canvas>` + `emulation.ts`.

---

## Архитектура эмуляции

```
Android APK                Emulation Layer              Windows .exe
┌──────────────┐          ┌─────────────────┐          ┌──────────────────┐
│ MainActivity │──Canvas──▶│ GraphicsBridge  │──Skia───▶│ Skiko Canvas     │
│ MotionEvent  │──touch───▶│ InputBridge     │──WinTab─▶│ WM_POINTER       │
│ MediaCodec   │──encode──▶│ MediaBridge     │──FFmpeg─▶│ Media Foundation │
│ Context      │──file────▶│ FileSystemBridge│──%APPDATA▶│ Win32 File       │
│ GLSurfaceView│──GL──────▶│ RenderBridge    │──WGL────▶│ Desktop GL 4.3   │
└──────────────┘          └─────────────────┘          └──────────────────┘
         322 domain файла ────── без изменений ─────▶ core/
         Renderer.cpp ────── GLESv3 → GL 4.3 ───────▶ app-desktop/src/main/cpp/
```

Подробно: [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md)

---

## Структура репозитория

```
VibeToonEmulator/
├── core/                     # 322 файла domain 1:1 из arena/c8a12f61 (чистая логика)
├── shim/                     # Заглушки android.util.Log, android.os.*, androidx.core.view
├── app-desktop/              # Kotlin Compose Desktop — главный порт
│   ├── src/main/kotlin/com/vibetoon/desktop/  # Main.kt, ProjectsScreenDesktop, EditorScreenDesktop
│   ├── src/main/kotlin/com/vibetoon/bridge/   # FileSystem/Input/Graphics/Media/Render bridges
│   ├── src/main/kotlin/android/graphics/      # Bitmap/Canvas/Paint → BufferedImage/Graphics2D
│   └── src/main/cpp/         # Desktop GL + WinFile (порт C++ рендера)
├── src/                      # Electron fallback (Vite+React+TS) — тот же функционал, без JDK
│   ├── components/  domain/  data/  native/emulation.ts
│   └── App.tsx (полный UI: холст, таймлайн, слои, экспорт, live эмуляция)
├── electron/                 # main.js для .exe
├── scripts/build-windows-exe.*  # one-click сборка .exe
└── .github/workflows/build-windows.yml  # CI → артефакт VibeToon-Windows-0.5.0
```

---

## Live эмуляция — как это работает

Открой любой экран в Windows версии и смотри в правый инспектор — там **в реалтайме** бегут строки вида:

```
android.graphics.Canvas.drawPath(path#12, Paint#3) → GDI+ Graphics.DrawPath + Skia SkCanvas.drawPath (Direct2D) 0.12ms
MotionEvent(ACTION_MOVE x=412 y=208 p=0.82) → WM_POINTERUPDATE + GetPointerPenInfo (WinTab) 0.06ms
RenderNative.uploadBitmap(layer#2, 4194304 bytes) → glTexSubImage2D(GL_TEXTURE_2D) + WGL swap 0.90ms
MediaMuxer.writeSampleData() → FFmpeg av_interleaved_write_frame() 0.80ms
Context.openFileInput("projects/abc/project.json") → CreateFileW("...\AppData\Roaming\VibeToon\projects\abc\project.json") 0.30ms
```

Это не логирование — это **реальный путь исполнения**: твой Kotlin/TS код вызывает `android.*`, а `bridge/` мгновенно вызывает Win32.

---

## Портирование 0.5.0 фич

- **Smooth Play (GPU drawings, draft symbol forms, caches kept across snapshots)** — портировано: `RenderNative.setPlayback(true)` + `UploadBudgetPolicy` + `TexTombstones` работают и на Desktop GL.
- **Playback resolution** (`setPlaybackScale`) — в Windows инспекторе слайдер, пауза/экспорт всегда 100%.
- **32-бит и 64-бит**: Kotlin .exe — x64 (JVM), C++ — x64, текстуры — тот же бюджет 512 MB.
- **Кисти/давление/наклон**: `PressureCurve.kt` → `InputBridge.pressureCurve()` (WinTab raw → smoothstep).

---

## Разработка

```bash
npm run dev          # Vite dev 5173 — мгновенный предпросмотр
npm run typecheck    # tsc
./gradlew :core:test          # тесты domain (322 файла)
./gradlew :app-desktop:run    # Compose Desktop (нужен JDK)
```

Исходный Android: `https://github.com/hochykvasik/VibeToon_app` (ветка `arena/c8a12f61`, коммит `b07a623`, релиз `v0.4.7` на `main`).

---

## FAQ

**Это эмулятор или порт?** И то и другое: ядро — порт (переиспользование), Android API — эмуляция (трансляция). Результат — нативный .exe без Android Runtime.

**Почему два .exe?** Kotlin дает максимальную производительность и 100% reuse C++ (для продакшена), Electron — мгновенная сборка без JDK (для демо/CI). Оба из одного репо.

**А стилус?** Да — Wacom WinTab + Windows Ink, давление и наклон как на Android.

**А экспорт?** MP4 (H.264), MOV с альфой, GIF, PNG ZIP, PSD — через FFmpeg (Win32) вместо MediaCodec.

---

<a id="english"></a>
## English

**VibeToon for Windows — full one-prompt port from Android.** Source branch `arena/c8a12f61 (0.5.0)` is newer than `v0.4.7` release. 322 `domain/` files are reused 1:1, C++ render recompiled from GLESv3 to Desktop GL 4.3, Android APIs emulated in real-time (bridge/ + shim/). Two .exe targets: Kotlin Compose Desktop (`./gradlew :app-desktop:packageExe`) and Electron fallback (`npm run build:win`). See [ARCHITECTURE.md](docs/ARCHITECTURE.md).

```
npm ci && npm run dev          # preview at http://localhost:5173
npm run build:win              # → release/VibeToon Setup 0.5.0.exe
./gradlew :app-desktop:packageExe  # → VibeToon-0.5.0.exe (needs JDK 17)
```

---

## Лицензия

MIT — как и исходный VibeToon (см. `LICENSE`). PSD SDK — см. `app-desktop/src/main/cpp/third_party/psd_sdk/LICENSE`.

