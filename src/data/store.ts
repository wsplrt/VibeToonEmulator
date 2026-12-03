import { create } from 'zustand'
import type { ProjectMeta, Layer, Frame } from '../domain/project'

type AppState = {
  projects: ProjectMeta[]
  currentProject: string | null
  layers: Layer[]
  frames: Frame[]
  currentFrame: number
  isPlaying: boolean
  zoom: number
  tool: string
  onion: boolean
  showExport: boolean
  showNewProject: boolean
}

export const useAppStore = create<AppState & {
  openProject:(id:string)=>void
  closeProject:()=>void
  setFrame:(n:number)=>void
  togglePlay:()=>void
  setTool:(t:string)=>void
}>((set)=> ({
  projects: [
    { id:'demo1', name:'Мой первый мульт', width:1920, height:1080, fps:24, background:0xFFFFFFFF, updatedAt: Date.now()-3600000, thumbnail: '' },
    { id:'demo2', name:'Персонаж — риг', width:1920, height:1080, fps:24, background:0xFFF8F9FA, updatedAt: Date.now()-86400000 },
    { id:'demo3', name:'PSD импорт тест', width:2048, height:2048, fps:12, background:0x00000000, updatedAt: Date.now()-172800000 },
  ],
  currentProject: null,
  layers: [
    { id:'l1', name:'Фон', visible:true, locked:false, opacity:1, kind:'raster' },
    { id:'l2', name:'Персонаж', visible:true, locked:false, opacity:1, kind:'group', children:[
      { id:'l2a', name:'Тело', visible:true, locked:false, opacity:1, kind:'raster' },
      { id:'l2b', name:'Голова', visible:true, locked:false, opacity:1, kind:'vector' },
    ]},
    { id:'l3', name:'Кости', visible:true, locked:false, opacity:1, kind:'bone' },
    { id:'l4', name:'Аудио — реплика', visible:true, locked:false, opacity:1, kind:'audio' },
  ],
  frames: Array.from({length:48}, (_,i)=> ({ index:i, layers:['l1','l2'], duration: (i%8===0?2:1) })),
  currentFrame: 0,
  isPlaying: false,
  zoom: 1,
  tool: 'BRUSH',
  onion: true,
  showExport: false,
  showNewProject: false,
  openProject: (id)=> set({ currentProject:id }),
  closeProject: ()=> set({ currentProject:null, isPlaying:false }),
  setFrame: (n)=> set({ currentFrame:n }),
  togglePlay: ()=> set(s=> ({ isPlaying: !s.isPlaying })),
  setTool: (t)=> set({ tool:t }),
}))
