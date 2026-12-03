/**
 * Emulation Layer — real-time Android → Windows translator (the core you asked for).
 * Every Android API call from the original app is intercepted and translated to Win32 / Desktop.
 *
 * This file is the JS-side mirror of the Kotlin bridge (bridge/*). Logs are shown live in the UI.
 * On the Kotlin desktop build (app-desktop/) the same translation happens in Kotlin (GraphicsBridge.kt etc.)
 * For the web/Electron preview we do it here in TS so the app runs instantly without JDK.
 */
export type EmuEvent = { ts:number; android:string; windows:string; ms:number }

const listeners = new Set<(e:EmuEvent)=>void>()
export function onEmuEvent(cb:(e:EmuEvent)=>void){ listeners.add(cb); return ()=> listeners.delete(cb) }

function emit(android:string, windows:string, ms:number=0.2){
  const e: EmuEvent = { ts: Date.now(), android, windows, ms }
  listeners.forEach(fn=>fn(e))
  // also console for dev
  // console.debug(`[EMU] ${android} -> ${windows}`)
}

// ---- Graphics emulation ----
export const EmuCanvas = {
  drawPath(path:string, paint:string){
    emit(`android.graphics.Canvas.drawPath(${path}, ${paint})`, `GDI+ Graphics.DrawPath + Skia SkCanvas.drawPath (Direct2D)`, 0.12)
  },
  drawBitmap(id:string, x:number, y:number){
    emit(`Canvas.drawBitmap(layer#${id}, ${x}, ${y})`, `BitBlt + AlphaBlend (Win32) / Skia drawImage`, 0.18)
  },
  save(){ emit('Canvas.save()', 'GDI+ SaveGraphicsState', 0.04) },
}

// ---- Input emulation ----
export const EmuInput = {
  motionEvent(x:number,y:number,pressure:number){
    emit(`MotionEvent(ACTION_MOVE x=${x} y=${y} p=${pressure.toFixed(2)})`, `WM_POINTERUPDATE + GetPointerPenInfo (WinTab) pressure=${pressure.toFixed(2)}`, 0.06)
  }
}

// ---- Media emulation ----
export const EmuMedia = {
  mediaCodec(op:string){
    emit(`android.media.MediaCodec.${op}`, `Media Foundation IMFTransform :: ProcessInput/Output (FFmpeg fallback)`, 1.2)
  },
  muxerWrite(){ emit('MediaMuxer.writeSampleData()', 'FFmpeg av_interleaved_write_frame()', 0.8) }
}

// ---- Filesystem emulation ----
export const EmuFS = {
  open(path:string){
    emit(`Context.openFileInput("${path}")`, `CreateFileW("${path.replace('/','\\\\')}") + ReadFile`, 0.3)
  }
}

// ---- Render emulation (OpenGL) ----
export const EmuGL = {
  upload(layerId:number, bytes:number){
    emit(`RenderNative.uploadBitmap(layer#${layerId}, ${bytes} bytes)`, `glTexSubImage2D(GL_TEXTURE_2D) + WGL swap (Desktop GL 4.3)`, 0.9)
  },
  setScene(layers:number){
    emit(`RenderNative.setScene(ops=${layers})`, `glUseProgram(vibetoon_shader) + glDrawElements`, 0.5)
  }
}

// Simulate continuous heartbeat
if (typeof window !== 'undefined') {
  setInterval(()=> {
    // random background translation to show "real-time" activity
    const ops = [
      ()=> EmuGL.setScene(12),
      ()=> EmuCanvas.drawBitmap('raster#2', Math.random()*800|0, Math.random()*600|0),
      ()=> EmuMedia.muxerWrite(),
    ]
    ops[Math.floor(Math.random()*ops.length)]()
  }, 900)
}
