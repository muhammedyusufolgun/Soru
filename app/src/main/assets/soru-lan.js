(()=>{
function install(){
const list=document.getElementById('savedList');
if(!list||list.dataset.soruInstalled)return;list.dataset.soruInstalled='1';
let selectedName=null;
const indexOf=row=>Number(row.querySelector('[data-del]').dataset.del);
function refresh(){
const records=readRecords();
for(const row of list.querySelectorAll('.saved')){
const del=row.querySelector('[data-del]');if(!del)continue;
const record=records[indexOf(row)];
let b=row.querySelector('[data-soru-send]');
if(!b){b=document.createElement('button');b.type='button';b.className='btn';b.dataset.soruSend='1';b.textContent='Gönder';b.style.cssText='background:#bae6fd;color:#0c4a6e;flex-shrink:0';del.before(b);}
if(!b.dataset.bound){b.dataset.bound='1';b.addEventListener('click',e=>{e.preventDefault();e.stopPropagation();try{const r=readRecords()[indexOf(row)];if(!r)throw Error('Kayıt bulunamadı');SoruLan.send(JSON.stringify(r));}catch(err){alert('Gönderilemedi: '+err.message);}});}
const show=!!record;
b.hidden=!show;b.style.setProperty('display',show?'inline-flex':'none','important');if(show){b.style.setProperty('visibility','visible','important');b.style.setProperty('opacity','1','important');}
}}
list.addEventListener('click',e=>{const row=e.target.closest('.saved');if(!row||!row.querySelector('[data-del]')||e.target.closest('[data-del],[data-soru-send]'))return;const r=readRecords()[indexOf(row)];if(r){selectedName=r.name;refresh();queueMicrotask(refresh);}},true);
let timer;let startX,startY;
list.addEventListener('pointerdown',e=>{const row=e.target.closest('.saved');if(!row||!e.target.closest('.name'))return;clearTimeout(timer);startX=e.clientX;startY=e.clientY;timer=setTimeout(()=>{const a=readRecords(),r=a[indexOf(row)];if(!r)return;const n=prompt('Yeni kayıt adı',r.name);if(n&&n.trim()&&n.trim().length<=200){selectedName=n.trim();r.name=selectedName;writeRecords(a);refresh();}},3000);});
for(const ev of ['pointerup','pointercancel'])list.addEventListener(ev,()=>clearTimeout(timer));
list.addEventListener('pointermove',e=>{if(Math.hypot(e.clientX-startX,e.clientY-startY)>10)clearTimeout(timer);});
new MutationObserver(refresh).observe(list,{childList:true,subtree:true});
window.soruRefresh=()=>{renderSaved();refresh();};
const extract=document.getElementById('extractBtn');if(extract){const pair=document.createElement('button');pair.type='button';pair.className='btn';pair.textContent='Ağ Eşleştir';pair.style.background='#fecaca';pair.onclick=()=>SoruLan.pair();extract.before(pair);}
refresh();
}
if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',install,{once:true});else install();
})();