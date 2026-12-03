import http from 'http'
import fs from 'fs'
import path from 'path'
import { fileURLToPath } from 'url'
const __dirname = path.dirname(fileURLToPath(import.meta.url))
const dist = path.join(__dirname, 'dist')
const mime = { '.html':'text/html','.js':'application/javascript','.css':'text/css','.json':'application/json','.png':'image/png','.jpg':'image/jpeg','.ico':'image/x-icon','.svg':'image/svg+xml' }
const server = http.createServer((req,res)=>{
  // allow all hosts + iframe
  res.setHeader('Access-Control-Allow-Origin','*')
  res.setHeader('X-Frame-Options','ALLOWALL')
  res.setHeader('Content-Security-Policy',"frame-ancestors *")
  let p = req.url.split('?')[0]
  if (p === '/') p = '/index.html'
  let file = path.join(dist, p)
  // SPA fallback
  if (!fs.existsSync(file) || fs.statSync(file).isDirectory()) file = path.join(dist,'index.html')
  const ext = path.extname(file)
  res.setHeader('Content-Type', mime[ext] || 'application/octet-stream')
  fs.createReadStream(file).pipe(res)
})
server.listen(4173,'0.0.0.0',()=> console.log('Server listening on 0.0.0.0:4173, dist', dist))
