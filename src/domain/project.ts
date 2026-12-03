export interface ProjectMeta { id: string; name: string; width:number; height:number; fps:number; background:number; updatedAt:number; thumbnail?:string }
export interface Layer { id:string; name:string; visible:boolean; locked:boolean; opacity:number; kind:'raster'|'vector'|'group'|'audio'|'bone'; children?: Layer[]; blendMode?:string }
export interface Frame { index:number; layers: string[]; duration:number } // duration 1..48 like Android TimelineAutoLength.kt

export function clampFrameDuration(v:number){ return Math.max(1, Math.min(48, Math.round(v))) }

// Onion skin — port of OnionSkin.kt
export interface OnionSettings { enabled:boolean; prev:number; next:number; opacity:number; tintPrev:string; tintNext:string }
export const defaultOnion: OnionSettings = { enabled:true, prev:2, next:1, opacity:0.4, tintPrev:'#8ab4f8', tintNext:'#f28b82' }
