/* Ngajik Yuk Guys service worker — © 2026 Rahli Permata S. */
const V="ngajiyuk-v2.8",SHELL=["./","index.html","quran.js","adzan_makkah.mp3","manifest.webmanifest","icon-180.png","icon-192.png","icon-512.png"];
self.addEventListener("install",e=>{e.waitUntil(caches.open(V).then(c=>c.addAll(SHELL)).then(()=>self.skipWaiting()))});
self.addEventListener("activate",e=>{e.waitUntil(caches.keys().then(ks=>Promise.all(ks.filter(k=>k!==V&&k!=="ngajiyuk-data").map(k=>caches.delete(k)))).then(()=>self.clients.claim()))});
self.addEventListener("fetch",e=>{const r=e.request;if(r.method!=="GET")return;const u=new URL(r.url);
 if(u.origin===location.origin){e.respondWith(caches.match(r,{ignoreSearch:true}).then(m=>m||fetch(r).then(res=>{const c=res.clone();caches.open(V).then(x=>x.put(r,c));return res}).catch(()=>caches.match("index.html"))));return}
 // data Al-Qur'an & font: simpan agar bisa dibaca offline (audio tetap online)
 if(/cdn\.jsdelivr\.net|api\.alquran\.cloud|fonts\.(googleapis|gstatic)\.com/.test(u.host)){
  e.respondWith(caches.open("ngajiyuk-data").then(c=>c.match(r).then(m=>{const f=fetch(r).then(res=>{if(res.ok)c.put(r,res.clone());return res}).catch(()=>m);return m||f})))}});
