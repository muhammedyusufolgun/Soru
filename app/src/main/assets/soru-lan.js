(()=>{
function install(){
const list=document.getElementById('savedList');
if(!list||list.dataset.soruInstalled)return;list.dataset.soruInstalled='1';
let selectedName=null;
const indexOf=row=>Number(row.querySelector('[data-del]').dataset.del);
const bar=document.createElement('div');bar.className='row';bar.style.cssText='display:flex;gap:8px;margin-top:8px;flex-wrap:wrap';
const make=(label,color,fn)=>{const b=document.createElement('button');b.type='button';b.className='btn';b.textContent=label;b.style.background=color;b.onclick=fn;bar.append(b);return b;};
const selected=()=>readRecords().findIndex(r=>r.name===selectedName);
const send=make('Gönder','#bae6fd',()=>{const i=selected();if(i>=0)SoruLan.send(JSON.stringify(readRecords()[i]));});send.dataset.soruSend='1';
const del=make('Sil','#fecaca',()=>{const i=selected();if(i>=0){deleteRecord(i);refresh();}});
const start=make('Test Başlat','#bbf7d0',()=>{const i=selected();if(i>=0){loadRecord(i);const b=Array.from(document.querySelectorAll('button')).find(b=>b!==start&&b.textContent.trim()==='Test Başlat');if(b)b.click();}});
list.after(bar);
function refresh(){
const records=readRecords();
for(const row of list.querySelectorAll('.saved')){
const d=row.querySelector('[data-del]');if(!d)continue;
const record=records[indexOf(row)];
for(const b of row.querySelectorAll('button'))b.style.setProperty('display','none','important');
row.style.background=record&&record.name===selectedName?'#dbeafe':'';
row.style.cursor='pointer';
}
bar.style.display=records.length?'flex':'none';
for(const b of [send,del,start])b.disabled=selected()<0;
}
list.addEventListener('click',e=>{const row=e.target.closest('.saved');if(!row||!row.querySelector('[data-del]'))return;const r=readRecords()[indexOf(row)];if(r){selectedName=r.name;refresh();}},true);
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