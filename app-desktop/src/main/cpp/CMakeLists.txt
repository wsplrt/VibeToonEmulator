cmake_minimum_required(VERSION 3.22)
project(vibetoon_native_desktop LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# psd_sdk same as Android, but without AndroidFile (use std::fstream on Windows)
set(PSD_SDK_ROOT ${CMAKE_CURRENT_SOURCE_DIR}/third_party/psd_sdk/src)
file(GLOB PSD_SDK_SOURCES CONFIGURE_DEPENDS ${PSD_SDK_ROOT}/Psd/*.cpp)
list(FILTER PSD_SDK_SOURCES EXCLUDE REGEX ".*/PsdNativeFile.*\\.cpp$")
list(FILTER PSD_SDK_SOURCES EXCLUDE REGEX ".*/PsdPch\\.cpp$")
add_library(psd_sdk STATIC ${PSD_SDK_SOURCES})
target_include_directories(psd_sdk PUBLIC ${PSD_SDK_ROOT} PRIVATE ${PSD_SDK_ROOT}/Psd)
target_compile_options(psd_sdk PRIVATE -w -O2 -DNDEBUG)
target_compile_definitions(psd_sdk PRIVATE PSD_WINDOWS=1)

# Our native lib (desktop GL, not GLES)
add_library(vibetoon_native SHARED
    jni/PsdBridge.cpp
    jni/RenderBridge.cpp
    render/GlUtil.cpp
    render/Renderer.cpp
    render/Paint.cpp
    render/UploadQueue.cpp
    psd/PsdSession.cpp
    psd/WinFile.cpp
    psd/PsdLayerReader.cpp
)
target_include_directories(vibetoon_native PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})
target_compile_definitions(vibetoon_native PRIVATE DESKTOP_GL=1 NOMINMAX WIN32_LEAN_AND_MEAN)
if(WIN32)
    target_link_libraries(vibetoon_native PRIVATE psd_sdk opengl32 gdi32)
else()
    find_package(OpenGL REQUIRED)
    target_link_libraries(vibetoon_native PRIVATE psd_sdk OpenGL::GL)
endif()

# On Windows GLESv3 -> Desktop GL: map <GLES3/gl3.h> to <GL/gl.h> + glext via alias headers
# Renderer.cpp stays 1:1, only GlUtil.cpp has #ifdef DESKTOP_GL branch for context creation (WGL/GLX)
