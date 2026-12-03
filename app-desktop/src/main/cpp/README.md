# Native render — Desktop OpenGL

Этот C++ код — тот же что в Android (`app/src/main/cpp/render/Renderer.cpp`), перекомпилирован под Desktop GL 4.3.

- **Renderer.cpp** — без изменений (шейдеры #version 300 es -> #version 330 core через препроцессинг)
- **GlUtil.cpp** — ветка `#ifdef DESKTOP_GL`: контекст через WGL (Windows) вместо EGL
- **PsdSession.cpp** — использует WinFile.cpp вместо AndroidFile.cpp
- **UploadQueue.cpp** — вместо jnigraphics берет ByteBuffer (из Bitmap.image)

Сборка: `cmake -B build && cmake --build build` или `./gradlew :app-desktop:buildNative`
