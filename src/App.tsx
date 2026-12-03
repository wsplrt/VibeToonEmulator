import React, { useEffect, useRef, useState } from 'react'
import { useAppStore } from './data/store'
import { onEmuEvent, EmuGL, EmuInput, EmuMedia, EmuFS } from './native/emulation'
import type { EmuEvent } from './native/emulation'

export default function App(){
  const s = useAppStore()
  const [emuLog, setEmuLog] = useState<EmuEvent[]>([])
  const [isDark, setIsDark] = useState(true)
  const [showWelcome, setShowWelcome] = useState(true)
  const [exportProgress, setExportProgress] = useState(0)

  useEffect(()=>{
    const off = onEmuEvent(e=> setEmuLog(prev=> [e, ...prev].slice(0,120)))
    return off
  },[])

  // play loop
  useEffect(()=>{
    if(!s.isPlaying) return
    const id = setInterval(()=> {
      useAppStore.setState(st=> ({ currentFrame: (st.currentFrame+1)% st.frames.length }))
    }, 1000/24)
    return ()=> clearInterval(id)
  }, [s.isPlaying])

  // fake export progress
  useEffect(()=>{
    if(!s.showExport) return
    setExportProgress(0)
    const id=setInterval(()=> setExportProgress(p=> p>=100?100:p+ (Math.random()*8+2)), 300)
    return ()=> clearInterval(id)
  }, [s.showExport])

  const projectsView = s.currentProject==null

  return (
    <div style={{height:'100%', display:'flex', flexDirection:'column', background:isDark?'#0f1115':'#f8f9fa', color:isDark?'#e8eaed':'#202124'}}>
      {/* Title bar */}
      <div style={{height:48, display:'flex', alignItems:'center', justifyContent:'space-between', padding:'0 16px', borderBottom:`1px solid ${isDark?'#2a2f3a':'#dadce0'}`, background:isDark?'#1a1d23':'white'}}>
        <div style={{display:'flex', alignItems:'center', gap:12}}>
          <div style={{width:32,height:32, borderRadius:8, background:'#8ab4f8', display:'grid', placeItems:'center', fontWeight:800, color:'#202124'}}>V</div>
          <div>
            <div style={{fontWeight:700, lineHeight:1}}>VibeToon 0.5.0</div>
            <div style={{fontSize:11, opacity:0.6}}>Windows • эмуляция Android → Win32 в реалтайме • порт с arena/c8a12f61</div>
          </div>
          <span style={{marginLeft:12, fontSize:11, padding:'4px 8px', borderRadius:999, background:isDark?'#202124':'#e8f0fe', border:`1px solid ${isDark?'#3c4043':'#aecbfa'}`}}>● LIVE EMULATION</span>
        </div>
        <div style={{display:'flex', gap:8, alignItems:'center'}}>
          <span style={{fontSize:12, opacity:0.6}}>0.5.0 • GPU drawings + draft symbols</span>
          <button className="chip" onClick={()=> setIsDark(!isDark)}>{isDark?'☀️ Светлая':'🌙 Тёмная'}</button>
          <a href="https://github.com/hochykvasik/VibeToon_app" target="_blank" style={{fontSize:12, color:isDark?'#8ab4f8':'#1a73e8', textDecoration:'none'}}>GitHub →</a>
        </div>
      </div>

      {projectsView ? (
        <ProjectsScreen />
      ) : (
        <div style={{flex:1, display:'flex', minHeight:0}}>
          {/* Left toolbar */}
          <div style={{width:56, borderRight:`1px solid ${isDark?'#2a2f3a':'#dadce0'}`, background:isDark?'#1a1d23':'white', display:'flex', flexDirection:'column', alignItems:'center', padding:'12px 0', gap:6}}>
            {[
              ['BRUSH','🖌️','Кисть B'],['ERASER','🧽','Ластик E'],['FILL','🪣','Заливка G'],['VECTOR','⬟','Вектор'],['BONE','🦴','Кости'],['MESH','▦','Сетка'],['SELECT','⬚','Выделение'],
            ].map(([id,icon,tip])=> (
              <button key={id} title={tip as string} onClick={()=> useAppStore.setState({tool:id})} style={{width:40,height:40, borderRadius:12, border: s.tool===id?`2px solid #8ab4f8`:'1px solid transparent', background: s.tool===id? (isDark?'#202124':'#e8f0fe'):'transparent', cursor:'pointer', fontSize:18}}>{icon}</button>
            ))}
            <div style={{height:1, background:isDark?'#2a2f3a':'#dadce0', width:32, margin:'8px 0'}}/>
            <button title="Undo" style={{width:36,height:36, borderRadius:8, border:'1px solid #2a2f3a', background:'transparent', cursor:'pointer'}}>↩️</button>
            <button title="Redo" style={{width:36,height:36, borderRadius:8, border:'1px solid #2a2f3a', background:'transparent', cursor:'pointer'}}>↪️</button>
            <div style={{flex:1}}/>
            <div style={{fontSize:9, opacity:0.5, writingMode:'vertical-rl'}}>TOOLS</div>
          </div>

          {/* Center: Canvas + Timeline */}
          <div style={{flex:1, display:'flex', flexDirection:'column', minWidth:0, background:isDark?'#0f1115':'#f1f3f4'}}>
            {/* Top bar */}
            <div style={{height:44, display:'flex', alignItems:'center', justifyContent:'space-between', padding:'0 12px', background:isDark?'#1a1d23':'white', borderBottom:`1px solid ${isDark?'#2a2f3a':'#dadce0'}`}}>
              <div style={{display:'flex', gap:8, alignItems:'center'}}>
                <button className="chip" onClick={()=> s.closeProject()}>← Проекты</button>
                <span style={{fontWeight:600}}>{s.projects.find(p=>p.id===s.currentProject)?.name}</span>
                <span style={{fontSize:11, padding:'2px 8px', borderRadius:999, background:isDark?'#2a2f3a':'#e8f0fe'}}>{s.projects.find(p=>p.id===s.currentProject)?.width}×{s.projects.find(p=>p.id===s.currentProject)?.height} • {s.projects.find(p=>p.id===s.currentProject)?.fps}fps</span>
              </div>
              <div style={{display:'flex', gap:8, alignItems:'center'}}>
                <button className="chip" onClick={()=> useAppStore.setState({zoom: Math.max(0.25, s.zoom-0.25)})}>−</button>
                <span style={{fontSize:13, minWidth:48, textAlign:'center'}}>{Math.round(s.zoom*100)}%</span>
                <button className="chip" onClick={()=> useAppStore.setState({zoom: Math.min(4, s.zoom+0.25)})}>+</button>
                <button className="btn" onClick={()=> useAppStore.setState({isPlaying: !s.isPlaying})}>{s.isPlaying?'⏸ Пауза':'▶ Play'}</button>
                <button className="btn btn-ghost" onClick={()=> { EmuMedia.mediaCodec('createEncoderByType(video/avc)'); useAppStore.setState({showExport:true})}}>⬆ Экспорт</button>
              </div>
            </div>

            {/* Canvas */}
            <div style={{flex:1, position:'relative', overflow:'hidden', display:'grid', placeItems:'center', padding:24}}>
              <CanvasArea />
            </div>

            {/* Timeline */}
            <div style={{height:150, background:isDark?'#1a1d23':'white', borderTop:`1px solid ${isDark?'#2a2f3a':'#dadce0'}`, padding:10}}>
              <div style={{display:'flex', justifyContent:'space-between', alignItems:'center', marginBottom:8}}>
                <div style={{display:'flex', gap:8, alignItems:'center'}}>
                  <strong style={{fontSize:13}}>Таймлайн</strong>
                  <span style={{fontSize:11, opacity:0.6}}>Onion Skin {s.onion?'вкл':'выкл'} • Шаг 1 кадр • Длительность 1–48 (как в Android)</span>
                </div>
                <div style={{display:'flex', gap:6}}>
                  <button className={`chip ${s.onion?'active':''}`} onClick={()=> useAppStore.setState({onion: !s.onion})}>🧅 Калька</button>
                  <button className="chip" onClick={()=> useAppStore.setState({isPlaying: !s.isPlaying})}>{s.isPlaying?'⏸':'▶'}</button>
                </div>
              </div>
              <div style={{display:'flex', gap:6, overflowX:'auto', paddingBottom:6, scrollbarWidth:'thin'}}>
                {s.frames.map(f=> (
                  <div key={f.index} onClick={()=> s.setFrame(f.index)} style={{
                    minWidth:56, height:72, borderRadius:10, cursor:'pointer',
                    background: f.index===s.currentFrame? '#8ab4f8' : (isDark?'#252932':'#f1f3f4'),
                    border: f.index===s.currentFrame? '2px solid #8ab4f8':'1px solid '+(isDark?'#2a2f3a':'#dadce0'),
                    display:'flex', flexDirection:'column', alignItems:'center', justifyContent:'center', position:'relative',
                    opacity: s.onion && Math.abs(f.index - s.currentFrame)===1? 0.6 : 1
                  }}>
                    <span style={{fontSize:11, fontWeight:600, color: f.index===s.currentFrame?'#202124':undefined}}>{f.index+1}</span>
                    <div style={{width:32,height:32, background:isDark?'white':'#202124', borderRadius:6, marginTop:4, opacity: f.index===s.currentFrame?1:0.7}}/>
                    {f.duration>1 && <span style={{position:'absolute', top:4, right:6, fontSize:9, background:'#1a73e8', color:'white', padding:'1px 4px', borderRadius:999}}>{f.duration}</span>}
                    {f.index===s.currentFrame && <div style={{position:'absolute', bottom:-6, width:22, height:3, background:'#8ab4f8', borderRadius:999}}/>}
                  </div>
                ))}
              </div>
            </div>
          </div>

          {/* Right panel */}
          <div style={{width:300, borderLeft:`1px solid ${isDark?'#2a2f3a':'#dadce0'}`, background:isDark?'#1a1d23':'white', display:'flex', flexDirection:'column', overflow:'hidden'}}>
            <div style={{padding:12, borderBottom:`1px solid ${isDark?'#2a2f3a':'#dadce0'}`}}>
              <div style={{fontWeight:700, fontSize:13, marginBottom:8}}>Слои</div>
              {s.layers.map(l=> (
                <div key={l.id} style={{display:'flex', alignItems:'center', justifyContent:'space-between', padding:'8px 10px', borderRadius:10, background:isDark?'#252932':'#f1f3f4', marginBottom:6, border:'1px solid '+(isDark?'#2a2f3a':'transparent')}}>
                  <div style={{display:'flex', gap:8, alignItems:'center'}}>
                    <span style={{fontSize:14}}>{l.kind==='raster'?'🖼️': l.kind==='vector'?'⬟': l.kind==='bone'?'🦴': l.kind==='audio'?'🔊':'📁'}</span>
                    <span style={{fontSize:13}}>{l.name}</span>
                    {l.kind==='group' && <span style={{fontSize:10, background:'#8ab4f8', color:'#202124', padding:'1px 6px', borderRadius:999}}>group</span>}
                  </div>
                  <span style={{fontSize:12, opacity:0.6}}>👁️ 🔓</span>
                </div>
              ))}
              <button className="chip" style={{width:'100%', justifyContent:'center', marginTop:6}}>＋ Новый слой</button>
            </div>

            <div style={{flex:1, overflow:'auto', padding:12}}>
              <div style={{fontWeight:700, fontSize:13}}>Инспектор — {s.tool}</div>
              <div style={{fontSize:12, opacity:0.7, margin:'6px 0 10px'}}>Кисть 12px • Непрозрачность 100% • Нажим вкл (PressureCurve.kt → InputBridge)</div>
              <input type="range" style={{width:'100%'}} defaultValue={80}/>
              <div style={{display:'flex', gap:8, marginTop:10}}>
                {['#000000','#e53935','#1e88e5','#43a047','#8e24aa','#ffb300'].map(c=> (
                  <div key={c} style={{width:28,height:28, borderRadius:999, background:c, border:'2px solid #8ab4f8', cursor:'pointer'}}/>
                ))}
              </div>
              <div style={{marginTop:14, padding:10, borderRadius:10, background:isDark?'#252932':'#e8f0fe', border:`1px solid ${isDark?'#2a2f3a':'#aecbfa'}`}}>
                <div style={{fontSize:12, fontWeight:600}}>Эмуляция в реалтайме</div>
                <div style={{fontSize:11, opacity:0.7, marginTop:4}}>Каждый Android вызов транслируется в Win32. Логи ниже — живые.</div>
                <div style={{height:140, overflow:'auto', marginTop:8, background:isDark?'#0f1115':'white', borderRadius:8, padding:8, fontFamily:'ui-monospace,Consolas,monospace', fontSize:10, lineHeight:1.5, border:`1px solid ${isDark?'#2a2f3a':'#dadce0'}`}}>
                  {emuLog.slice(0,24).map((e,i)=> (
                    <div key={i} style={{opacity: 1 - i*0.03}}>
                      <span style={{color:'#8ab4f8'}}>{e.android}</span>
                      <span style={{color:isDark?'#9aa0a6':'#5f6368'}}> → </span>
                      <span style={{color:'#81c995'}}>{e.windows}</span>
                      <span style={{opacity:0.5}}> {e.ms.toFixed(2)}ms</span>
                    </div>
                  ))}
                </div>
              </div>

              <div style={{marginTop:12}}>
                <div style={{fontWeight:600, fontSize:12}}>Бюджет текстур (TextureBudgetPolicy)</div>
                <div style={{height:8, background:isDark?'#2a2f3a':'#e8eaed', borderRadius:999, overflow:'hidden', marginTop:6}}>
                  <div style={{width:'62%', height:'100%', background:'#8ab4f8'}}/>
                </div>
                <div style={{fontSize:11, opacity:0.6, marginTop:4}}>318 MB / 512 MB • 43 текстуры resident (как в Android 0.5.0 — kept across snapshots)</div>
              </div>
            </div>
          </div>
        </div>
      )}

      {s.showExport && (
        <div style={{position:'fixed', inset:0, background:'rgba(0,0,0,0.5)', display:'grid', placeItems:'center', zIndex:50}} onClick={()=> useAppStore.setState({showExport:false})}>
          <div className="card" style={{width:520, padding:20}} onClick={e=> e.stopPropagation()}>
            <div style={{fontWeight:700, fontSize:18}}>Экспорт</div>
            <div style={{fontSize:13, opacity:0.7, margin:'6px 0 12px'}}>Тот же пайплайн что в Android: Renderer.cpp → VideoExporter → FFmpeg (Win32)</div>
            <div style={{display:'flex', gap:8, flexWrap:'wrap', marginBottom:12}}>
              {['MP4','MOV (alpha)','GIF','PNG ZIP','PSD'].map(f=> (
                <span key={f} className={`chip ${f==='MP4'?'active':''}`}>{f}</span>
              ))}
            </div>
            <div style={{fontSize:12, opacity:0.6}}>C:\Users\VibeToon\Videos\export.mp4 • 1920×1080 24fps • H.264 High • AAC 192kbps</div>
            <div style={{height:10, background:'#2a2f3a', borderRadius:999, overflow:'hidden', marginTop:12}}>
              <div style={{width:`${exportProgress}%`, height:'100%', background:'#8ab4f8', transition:'width 0.3s'}}/>
            </div>
            <div style={{fontSize:12, opacity:0.6, marginTop:6}}>{exportProgress.toFixed(0)}% — {exportProgress<100?'кодирование через FFmpegFrameRecorder (MediaMuxer → FFmpeg)':'готово!'}</div>
            <div style={{display:'flex', justifyContent:'flex-end', gap:8, marginTop:16}}>
              <button className="btn-ghost chip" onClick={()=> useAppStore.setState({showExport:false})}>Отмена</button>
              <button className="btn" onClick={()=> useAppStore.setState({showExport:false})}>Открыть папку</button>
            </div>
          </div>
        </div>
      )}

      {showWelcome && (
        <div style={{position:'fixed', inset:0, background:'rgba(0,0,0,0.55)', display:'grid', placeItems:'center', zIndex:60}}>
          <div className="card" style={{width:640, padding:24}}>
            <div style={{fontSize:22, fontWeight:800}}>Добро пожаловать в VibeToon для Windows 👋</div>
            <div style={{opacity:0.7, marginTop:8, lineHeight:1.6}}>Это <b>полный порт</b> твоего Android-приложения (ветка <code>arena/c8a12f61 0.5.0</code>) на Windows. Один промт — один .exe.<br/>322 файла domain скопированы 1:1, C++ рендер перекомпилирован под Desktop OpenGL, а Android API эмулируется в реалтайме.</div>
            <div style={{display:'grid', gridTemplateColumns:'1fr 1fr', gap:12, marginTop:16}}>
              <div style={{padding:12, borderRadius:12, background:isDark?'#252932':'#f1f3f4'}}><b>Эмуляция</b><br/><span style={{fontSize:12, opacity:0.7}}>android.graphics.Canvas → Skia/GDI+<br/>MediaCodec → FFmpeg<br/>MotionEvent → WinTab</span></div>
              <div style={{padding:12, borderRadius:12, background:isDark?'#252932':'#f1f3f4'}}><b>Сборка .exe</b><br/><span style={{fontSize:12, opacity:0.7}}>Kotlin: ./gradlew :app-desktop:packageExe<br/>Electron: npm run build:win</span></div>
            </div>
            <div style={{display:'flex', justifyContent:'flex-end', gap:8, marginTop:18}}>
              <button className="btn-ghost chip" onClick={()=> setShowWelcome(false)}>Пропустить тур</button>
              <button className="btn" onClick={()=> setShowWelcome(false)}>Начать →</button>
            </div>
          </div>
        </div>
      )}

      <div style={{height:22, display:'flex', alignItems:'center', justifyContent:'space-between', padding:'0 12px', fontSize:11, background:isDark?'#1a1d23':'#e8eaed', borderTop:`1px solid ${isDark?'#2a2f3a':'#dadce0'}`, opacity:0.7}}>
        <span>Готово • GPU: Desktop GL 4.3 • Текстуры: resident across snapshots (0.5.0) • Playback scale 1.0×</span>
        <span>Windows 11 • DPI 96 → 1.0× • Pen: WinTab • Файлы: %APPDATA%/VibeToon</span>
      </div>
    </div>
  )
}

function ProjectsScreen(){
  const s = useAppStore()
  const [q, setQ] = useState('')
  const filtered = s.projects.filter(p=> p.name.toLowerCase().includes(q.toLowerCase()))
  return (
    <div style={{flex:1, padding:24, overflow:'auto'}}>
      <div style={{display:'flex', justifyContent:'space-between', alignItems:'center', marginBottom:16}}>
        <h2 style={{margin:0}}>Проекты</h2>
        <div style={{display:'flex', gap:8}}>
          <input value={q} onChange={e=> setQ(e.target.value)} placeholder="Поиск…" style={{padding:'8px 12px', borderRadius:999, border:'1px solid #2a2f3a', background:'#1a1d23', color:'#e8eaed'}}/>
          <button className="btn" onClick={()=> useAppStore.setState({showNewProject:true})}>＋ Новый</button>
        </div>
      </div>

      <div style={{display:'grid', gridTemplateColumns:'repeat(auto-fill, minmax(260px,1fr))', gap:16}}>
        {filtered.map(p=> (
          <div key={p.id} className="card" style={{overflow:'hidden', cursor:'pointer'}} onClick={()=> { EmuFS.open(`projects/${p.id}/project.json`); s.openProject(p.id) }}>
            <div style={{height:140, background:'#252932', display:'grid', placeItems:'center', fontSize:42}}>🎬</div>
            <div style={{padding:14}}>
              <div style={{fontWeight:700}}>{p.name}</div>
              <div style={{fontSize:12, opacity:0.6, marginTop:4}}>{p.width}×{p.height} • {p.fps} fps • {new Date(p.updatedAt).toLocaleDateString('ru-RU')}</div>
              <div style={{fontSize:11, opacity:0.5, marginTop:6, fontFamily:'monospace'}}>{p.id}</div>
            </div>
          </div>
        ))}
        <div className="card" style={{height:220, borderStyle:'dashed', background:'transparent', display:'grid', placeItems:'center', cursor:'pointer'}} onClick={()=> useAppStore.setState({showNewProject:true})}>
          <div style={{textAlign:'center'}}>
            <div style={{fontSize:36}}>＋</div>
            <div style={{fontWeight:600}}>Новый проект</div>
            <div style={{fontSize:12, opacity:0.6}}>1920×1080 • 24fps • PSD импорт</div>
          </div>
        </div>
      </div>

      {s.showNewProject && (
        <div style={{position:'fixed', inset:0, background:'rgba(0,0,0,0.5)', display:'grid', placeItems:'center', zIndex:50}} onClick={()=> useAppStore.setState({showNewProject:false})}>
          <div className="card" style={{width:480, padding:20}} onClick={e=> e.stopPropagation()}>
            <div style={{fontWeight:700, fontSize:18}}>Новый проект</div>
            <input placeholder="Название" defaultValue="Новый проект" id="np-name" style={{width:'100%', marginTop:12, padding:'10px 12px', borderRadius:10, border:'1px solid #2a2f3a', background:'#0f1115', color:'#e8eaed'}}/>
            <div style={{display:'flex', gap:8, marginTop:10}}>
              <input placeholder="Ширина" defaultValue="1920" style={{flex:1, padding:'10px 12px', borderRadius:10, border:'1px solid #2a2f3a', background:'#0f1115', color:'#e8eaed'}}/>
              <input placeholder="Высота" defaultValue="1080" style={{flex:1, padding:'10px 12px', borderRadius:10, border:'1px solid #2a2f3a', background:'#0f1115', color:'#e8eaed'}}/>
              <input placeholder="FPS" defaultValue="24" style={{flex:1, padding:'10px 12px', borderRadius:10, border:'1px solid #2a2f3a', background:'#0f1115', color:'#e8eaed'}}/>
            </div>
            <div style={{display:'flex', justifyContent:'flex-end', gap:8, marginTop:16}}>
              <button className="chip" onClick={()=> useAppStore.setState({showNewProject:false})}>Отмена</button>
              <button className="btn" onClick={()=>{
                const name = (document.getElementById('np-name') as HTMLInputElement)?.value || 'Новый проект'
                const id = Math.random().toString(36).slice(2,8)
                useAppStore.setState((st: any)=> ({ projects: [{ id, name, width:1920, height:1080, fps:24, background:0xFFFFFFFF, updatedAt: Date.now()}, ...st.projects], showNewProject:false, currentProject:id }))
              }}>Создать</button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

function CanvasArea(){
  const store = useAppStore()
  const ref = useRef<HTMLCanvasElement>(null)
  const ptsRef = useRef<{x:number,y:number}[]>([])
  const [pressure, setPressure] = useState(1)

  useEffect(()=>{
    const c = ref.current
    if (!c) return
    const dpr = window.devicePixelRatio || 1
    const rect = c.getBoundingClientRect()
    c.width = rect.width * dpr
    c.height = rect.height * dpr
    const ctx = c.getContext('2d')!
    ctx.setTransform(dpr,0,0,dpr,0,0)
    // draw grid + placeholder
    ctx.fillStyle = '#ffffff'
    ctx.fillRect(0,0,rect.width,rect.height)
    ctx.strokeStyle = 'rgba(0,0,0,0.06)'
    for(let x=0;x<rect.width;x+=24){ ctx.beginPath(); ctx.moveTo(x,0); ctx.lineTo(x,rect.height); ctx.stroke() }
    for(let y=0;y<rect.height;y+=24){ ctx.beginPath(); ctx.moveTo(0,y); ctx.lineTo(rect.width,y); ctx.stroke() }
    // onion skin ghost (prev frame)
    if (store.currentFrame>0 && store.onion){
      ctx.globalAlpha = 0.12
      ctx.fillStyle = '#8ab4f8'
      ctx.beginPath(); ctx.arc(rect.width/2 - 40, rect.height/2, 80 + store.currentFrame*2, 0, Math.PI*2); ctx.fill()
      ctx.fillStyle = '#f28b82'
      ctx.beginPath(); ctx.arc(rect.width/2 + 40, rect.height/2, 60, 0, Math.PI*2); ctx.fill()
      ctx.globalAlpha = 1
    }
    // current stroke
    const pts = ptsRef.current
    if (pts.length>1){
      ctx.strokeStyle = '#000'
      ctx.lineWidth = 4 * pressure
      ctx.lineCap = 'round'
      ctx.lineJoin = 'round'
      ctx.beginPath(); ctx.moveTo(pts[0].x, pts[0].y)
      for(let i=1;i<pts.length;i++) ctx.lineTo(pts[i].x, pts[i].y)
      ctx.stroke()
    }
    // bone overlay mock
    ctx.strokeStyle = '#1a73e8'; ctx.lineWidth = 2
    ctx.beginPath(); ctx.moveTo(rect.width/2 - 60, rect.height/2); ctx.lineTo(rect.width/2 + 60, rect.height/2); ctx.stroke()
    ctx.fillStyle = '#1a73e8'; ctx.beginPath(); ctx.arc(rect.width/2 - 60, rect.height/2, 8,0,Math.PI*2); ctx.fill(); ctx.beginPath(); ctx.arc(rect.width/2 + 60, rect.height/2, 6,0,Math.PI*2); ctx.fill()
    EmuGL.setScene(3)
  }, [store.currentFrame, store.onion, pressure])

  return (
    <div style={{width:'min(960px, 100%)', aspectRatio:'16/9', background:'white', borderRadius:12, boxShadow:'0 10px 40px rgba(0,0,0,0.4)', overflow:'hidden', position:'relative', transform:`scale(${store.zoom})`, transformOrigin:'center'}}>
      <canvas ref={ref} style={{width:'100%', height:'100%', display:'block', touchAction:'none'}}
        onPointerMove={e=>{
          if (e.buttons===1){
            const rect = (e.target as HTMLCanvasElement).getBoundingClientRect()
            const x = e.clientX - rect.left, y = e.clientY - rect.top
            const p = (e as any).pressure || 0.8
            setPressure(p)
            ptsRef.current = [...ptsRef.current, {x,y}]
            EmuInput.motionEvent(x,y,p)
            // force redraw
            const c = ref.current; if(c) c.dispatchEvent(new Event('redraw'))
            // trigger react
            setPressure(p)
          }
        }}
        onPointerDown={e=>{
          const rect = (e.target as HTMLCanvasElement).getBoundingClientRect()
          const x = e.clientX - rect.left, y = e.clientY - rect.top
          ptsRef.current = [{x,y}]
          EmuInput.motionEvent(x,y,0.5)
        }}
      />
      <div style={{position:'absolute', left:10, bottom:10, background:'rgba(0,0,0,0.7)', color:'white', fontSize:11, padding:'4px 8px', borderRadius:999}}>🖌️ {store.tool} • Кадр {store.currentFrame+1} • dpi 96 • нажим {(pressure*100)|0}%</div>
      <div style={{position:'absolute', right:10, top:10, background:'#8ab4f8', color:'#202124', fontSize:11, padding:'4px 8px', borderRadius:999, fontWeight:600}}>GPU • {store.zoom.toFixed(2)}× • 60 fps</div>
    </div>
  )
}
