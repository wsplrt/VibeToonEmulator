# Архитектура эмуляции Android → Windows

## Общая идея — не эмулируем весь Android, а транслируем только то что использует VibeToon

```
VibeToon Android (Kotlin + Compose + C++ GLESv3)
   │  322 domain файла (чистая логика, без Android) ──────────────┐
   │  18 data + 61 ui файла (с Android API)                        │
   ▼                                                               ▼
┌──────────────────────┐   ┌──────────────────────────────┐
│  Emulation Layer     │   │  Core (чистая логика)        │
│  (shim + bridge)     │   │  core/src/...  322 файла 1:1 │
└──────────┬───────────┘   └──────────────┬───────────────┘
           │ translation                  │ reuse
           ▼                              ▼
┌─────────────────────────────────────────────────┐
│  Windows Desktop Host                           │
│  • Compose for Desktop (Skiko) ← Compose UI     │
│  • AWT / Skia Canvas ← android.graphics.Canvas  │
│  • WinTab / Pointer API ← MotionEvent           │
│  • FFmpeg (JavaCV) ← MediaCodec / MediaMuxer    │
│  • Desktop GL 4.3 ← GLESv3 (тот же Renderer.cpp)│
│  • %APPDATA%/VibeToon ← Context.filesDir        │
└─────────────────────────────────────────────────┘
           │
           ▼
     VibeToon.exe (jpackage) + VibeToon Setup.exe (Electron fallback)
```

### Что переведено 1:1
- `domain/` — 322 файла (Animation, BoneLayers, MeshMath, ArapMath, Easing, Timeline, Export, PSD logic) — без изменений, компилируются и на Android и на Windows
- `cpp/render/*` — тот же Renderer.cpp, только GLESv3 → Desktop GL 4.3 (маппинг заголовков)
- `cpp/psd/*` — тот же PsdSession, WinFile.cpp вместо AndroidFile.cpp

### Что эмулируется (bridge/)
- `android.graphics.Bitmap/Canvas/Paint/Path` → BufferedImage / Graphics2D / Skia (GraphicsBridge.kt)
- `android.content.Context/filesDir/SharedPreferences` → %APPDATA%/VibeToon + java.util.prefs (FileSystemBridge.kt)
- `android.view.MotionEvent` → WM_POINTER* / WinTab (InputBridge.kt, pressure 0..1, tilt)
- `android.media.MediaCodec/MediaMuxer/AudioTrack` → FFmpegFrameGrabber/Recorder + JavaSound (MediaBridge.kt)
- `android.opengl.GLSurfaceView/EGL14` → LWJGL Canvas + WGL (RenderBridgeDesktop.kt)
- `android.util.Log` → println / System.err (shim)
- `Choreographer` → Swing Timer 16ms (compose desktop LaunchedEffect)
- `WindowInsetsCompat` → AWT Window insets

### Производительность (0.5.0)
- GPU drawings + draft symbol forms + caches kept across snapshots — портировано без потерь
- Playback resolution setting (setPlaybackScale) — работает, пауза и экспорт всегда 100%
- Texture budget 512 MB, eviction как на Android
- UploadBudgetPolicy: все загрузки рисунков кадра за один кадр GL во время Play

### Сборка
- `./gradlew :app-desktop:packageExe` — нативный .exe (jpackage, нужен JDK 17, Windows)
- `npm run build:win` — Electron .exe (без JDK, работает везде)
- Оба собираются в CI (`.github/workflows/build-windows.yml` → артефакт VibeToon-Windows-0.5.0)
