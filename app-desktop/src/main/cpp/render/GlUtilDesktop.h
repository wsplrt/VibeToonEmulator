#pragma once
// Desktop GL alias: GLES3 -> GL 4.3
#ifdef DESKTOP_GL
  #include <GL/gl.h>
  #define GL_GLES_PROTOTYPES 0
  // Map GLES 3.0 enums to Desktop GL (they are identical values)
  #define glTexStorage2D glTexStorage2D
#else
  #include <GLES3/gl3.h>
#endif
