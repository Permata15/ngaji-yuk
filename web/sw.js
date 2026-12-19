/* Ngajik Yuk Guys service worker — © 2026 Rahli Permata S. */
const V="ngajiyuk-v3.0",SHELL=["./","index.html","quran.js","adzan_makkah.mp3","pose/berdiri.webp","pose/duduk.webp","pose/itidal.webp","pose/ruku.webp","pose/salam.webp","pose/sujud.webp","pose/takbir.webp","pose/tasyahud.webp","bs/akhir.mp3","bs/duduk.mp3","bs/fatihah.mp3","bs/iftitah.mp3","bs/itidal.mp3","bs/ruku.mp3","bs/salam.mp3","bs/shalawat.mp3","bs/sujud.mp3","bs/taawudz.mp3","bs/takbir.mp3","bs/tasyahud.mp3","ibu_suara.mp3","manifest.webmanifest","icon-180.png","icon-192.png","icon-512.png"];
self.addEventListener("install",e=>{e.waitUntil(caches.open(V).then(c=>c.addAll(SHELL)).then(()=>self.skipWaiting()))});
self.addEventListener("activate",e=>{e.waitUntil(caches.keys().then(ks=>Promise.all(ks.filter(k=>k!==V&&k!=="ngajiyuk-data").map(k=>caches.delete(k)))).then(()=>self.clients.claim()))});
self.addEventListener("fetch",e=>{const r=e.request;if(r.method!=="GET")return;const u=new URL(r.url);
 if(u.origin===location.origin){e.respondWith(caches.match(r,{ignoreSearch:true}).then(m=>m||fetch(r).then(res=>{const c=res.clone();caches.open(V).then(x=>x.put(r,c));return res}).catch(()=>caches.match("index.html"))));return}
 // data Al-Qur'an & font: simpan agar bisa dibaca offline (audio tetap online)
 if(/cdn\.jsdelivr\.net|api\.alquran\.cloud|fonts\.(googleapis|gstatic)\.com/.test(u.host)){
  e.respondWith(caches.open("ngajiyuk-data").then(c=>c.match(r).then(m=>{const f=fetch(r).then(res=>{if(res.ok)c.put(r,res.clone());return res}).catch(()=>m);return m||f})))}});
