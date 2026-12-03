// Minimal Electron main for packing to .exe (also works as plain Vite preview)
// When run via `npm run dev` we just use Vite; Electron wraps it for .exe.
import { app, BrowserWindow } from 'electron'
import path from 'path'
import { fileURLToPath } from 'url'

const isDev = !app.isPackaged

function createWindow() {
  const win = new BrowserWindow({
    width: 1280, height: 800, minWidth: 1024, minHeight: 600,
    backgroundColor: '#0f1115',
    title: 'VibeToon 0.5.0 — Windows',
    webPreferences: { preload: path.join(path.dirname(fileURLToPath(import.meta.url)), 'preload.js') }
  })
  if (isDev) win.loadURL('http://localhost:5173')
  else win.loadFile(path.join(process.cwd(), 'dist/index.html'))
}

app.whenReady().then(createWindow)
app.on('window-all-closed', () => { if (process.platform !== 'darwin') app.quit() })
