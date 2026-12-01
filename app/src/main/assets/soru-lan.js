(()=> {
const oldRead=readRecords, oldWrite=writeRecords, oldRender=renderSaved;
readRecords=function(){try{const v=QuizStore.get('records');if(v!==null)return JSON.parse(v);const a=oldRead();QuizStore.put('records',JSON.stringify(a));return a;}catch(e){return oldRead();}};
writeRecords=function(a){if(!QuizStore.put('records',JSON.stringify(a)))throw Error('Kayıt saklanamadı');oldWrite(a);};
renderSaved=function(){oldRender();document.querySelectorAll('#savedList .saved').forEach((row,i)=>{
const b=document.createElement('button');b.className='btn';b.textContent='Gönder';b.onclick=()=>{const r=readRecords()[i];if(r)SoruLan.send(JSON.stringify(r));};row.append(b);
let timer;const name=row.querySelector('.name');if(!name)return;let x=0,y=0;const cancel=()=>clearTimeout(timer);name.style.touchAction='pan-y';name.addEventListener('pointerdown',e=>{cancel();x=e.clientX;y=e.clientY;timer=setTimeout(()=>{const a=readRecords(),r=a[i];if(!r)return;const n=prompt('Yeni kayıt adı',r.name);if(n&&n.trim()&&n.trim().length<=200){r.name=n.trim();writeRecords(a);}},3000);});for(const ev of ['pointerup','pointercancel','pointerleave'])name.addEventListener(ev,cancel);name.addEventListener('pointermove',e=>{if(Math.hypot(e.clientX-x,e.clientY-y)>10)cancel();});name.addEventListener('contextmenu',e=>e.preventDefault());
});};
window.soruRefresh=()=>renderSaved();
const extract=document.getElementById('extractBtn');const pair=document.createElement('button');pair.className='btn';pair.textContent='Ağ Eşleştir';pair.style.background='#fecaca';pair.onclick=()=>SoruLan.pair();extract.before(pair);renderSaved();
})();