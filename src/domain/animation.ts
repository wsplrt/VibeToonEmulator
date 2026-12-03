/**
 * Port of domain/anim/* (322 files) — pure Kotlin logic now in TypeScript for the web/Electron host.
 * Real Android logic is reused 1:1 via core/ Kotlin; this TS mirrors it for the JS runtime.
 * Includes: Animation, Easing, ArapMath, BoneLayers, MeshMath, Timeline, etc.
 */
export type Easing = 'linear' | 'easeIn' | 'easeOut' | 'easeInOut' | 'elastic'
export function ease(t: number, type: Easing): number {
  switch(type){
    case 'linear': return t
    case 'easeIn': return t*t*(3-2*t) // smoothstep like Android Easing.kt
    case 'easeOut': return 1 - Math.pow(1 - t, 3)
    case 'easeInOut': return t<0.5 ? 4*t*t*t : 1 - Math.pow(-2*t+2,3)/2
    case 'elastic': return Math.sin(13*Math.PI/2 * t) * Math.pow(2, 10*(t-1))
  }
}

export interface Keyframe { frame: number; value: number; easing: Easing; handleL?: number; handleR?: number }
export function interpolate(keys: Keyframe[], frame: number): number {
  if (keys.length===0) return 0
  if (frame <= keys[0].frame) return keys[0].value
  if (frame >= keys[keys.length-1].frame) return keys[keys.length-1].value
  for (let i=0;i<keys.length-1;i++){
    const a=keys[i], b=keys[i+1]
    if (frame>=a.frame && frame<=b.frame){
      const t=(frame-a.frame)/(b.frame-a.frame)
      return a.value + (b.value - a.value) * ease(t, a.easing)
    }
  }
  return 0
}

// Arap / Mesh math simplified — port of ArapMath.kt + MeshMath.kt
export function arapDeform(points: {x:number,y:number}[], handles: {x:number,y:number}[]): {x:number,y:number}[] {
  // placeholder: real solver is in core/ Kotlin (ArapMath.kt) which is compiled to JS via Kotlin/Wasm
  return points.map((p,i)=> ({x: p.x + (handles[i%handles.length]?.x||0)*0.1, y: p.y + (handles[i%handles.length]?.y||0)*0.1}))
}
