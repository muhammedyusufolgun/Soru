(()=>{
function install(){
const list=document.getElementById('quickSavedList');if(!list||list.dataset.soruInstalled)return;list.dataset.soruInstalled='1';
function refresh(){
for(const row of list.querySelectorAll('.quick-saved-row')){
const open=row.querySelector('[data-quick-open]'),del=row.querySelector('[data-quick-delete]');if(!open||!del)continue;
let b=row.querySelector('[data-soru-send]');if(!b){b=document.createElement('button');b.type='button';b.className='btn';b.dataset.soruSend='1';b.textContent='Gönder';b.style.cssText='background:#bae6fd;color:#0c4a6e;flex-shrink:0';del.before(b);b.onclick=()=>{const r=readRecords()[Number(open.dataset.quickOpen)];if(r)SoruLan.send(JSON.stringify(r));};}
const active=open.classList.contains('active');if(active){open.style.setProperty('background','#E9D5FF','important');open.style.setProperty('color','#3B0764','important');}else{open.style.removeProperty('background');open.style.removeProperty('color');}b.style.display=active?'inline-flex':'none';del.style.display=active?'inline-flex':'none';row.style.gridTemplateColumns=active?'minmax(0,1fr) auto auto':'minmax(0,1fr)';
}}
new MutationObserver(refresh).observe(list,{childList:true,subtree:true});refresh();
let timer;list.addEventListener('pointerdown',e=>{const b=e.target.closest('[data-quick-open]');if(!b)return;timer=setTimeout(()=>{const a=readRecords(),r=a[Number(b.dataset.quickOpen)];if(!r)return;const n=prompt('Yeni kayıt adı',r.name);if(n&&n.trim()){r.name=n.trim();writeRecords(a);}},3000);});for(const ev of ['pointerup','pointercancel','pointermove'])list.addEventListener(ev,()=>clearTimeout(timer));
const save=document.getElementById('saveBtn');if(save){save.addEventListener('click',()=>{const name=document.getElementById('testName').value.trim();const before=JSON.stringify(readRecords());setTimeout(()=>{const after=readRecords();if(name&&JSON.stringify(after)!==before&&after.some(r=>r.name===name)){try{SoruLan.vibrate();}catch(e){navigator.vibrate?.(1000);}setTimeout(()=>{const title=document.querySelector('h1');picked=false;if(title)title.click();else resetToHome();for(const input of document.querySelectorAll('input[type=file]'))input.value='';syncUploads();refresh();window.scrollTo(0,0);},1000);}},0);},true);}
const upload=document.getElementById('uploadCard');
const controls=['extractBtn','clearUploadBtn'].map(id=>document.getElementById(id)).filter(Boolean);
let picked=false;document.addEventListener('change',e=>{if(e.target.matches('input[type=file]')&&e.target.files.length)picked=true;},true);document.addEventListener('click',e=>{if(e.target.closest('#clearUploadBtn,h1'))picked=false;},true);function syncUploads(){const hasFiles=picked||Array.from(document.querySelectorAll('input[type=file]')).some(i=>i.files&&i.files.length>0);for(const b of controls){const disabled=!hasFiles;if(b.disabled!==disabled)b.disabled=disabled;b.style.setProperty('background',disabled?'#9ca3af':'#111827','important');b.style.setProperty('color','#fff','important');}}
for(const b of controls)new MutationObserver(syncUploads).observe(b,{attributes:true,attributeFilter:['disabled']});
document.addEventListener('change',()=>setTimeout(syncUploads,0));document.addEventListener('click',()=>setTimeout(syncUploads,0));
syncUploads();
window.soruRefresh=()=>{renderSaved();refresh();};
const extract=document.getElementById('extractBtn');if(extract){const pair=document.createElement('button');pair.type='button';pair.className='btn';pair.textContent='Ağ Eşleştir';pair.style.background='#fecaca';pair.onclick=()=>SoruLan.pair();extract.before(pair);}
}
if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',install,{once:true});else install();
})();