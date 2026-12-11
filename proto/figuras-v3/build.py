# -*- coding: utf-8 -*-
import io, os
import forja_core as F, g_pb
import g_pecho, g_espalda, g_piernas, g_gluteos, g_hombros, g_brazos, g_core

for m in (g_pecho, g_espalda, g_piernas, g_gluteos, g_hombros, g_brazos, g_core):
    m.build()
F.apply_pb(g_pb.PB)
bad = F.report()

D = os.path.dirname(os.path.abspath(__file__))
rd = lambda n: io.open(os.path.join(D, n), encoding="utf-8").read()
ENGINE = rd("engine.js") + "\n" + rd("gear.js") + "\n" + rd("render.js")

GROUPS = ["Pecho", "Espalda", "Piernas", "Gluteos", "Hombros", "Biceps", "Triceps", "Core"]

HEAD = u"""<title>FORJA 3.0 - 150 figuras de ejercicio</title>
<style>
:root{
  --paper:#EFF2F6; --surface:#FFFFFF; --surface2:#F6F8FB; --line:#D9DFE8;
  --ink:#141821; --muted:#5B6473; --accent:#C33218; --accent-soft:#E79881;
  --shadow:0 1px 2px rgba(20,24,33,.06),0 8px 20px -12px rgba(20,24,33,.22);
  --is-dark:0;
}
@media (prefers-color-scheme:dark){
  :root{
    --paper:#0E1117; --surface:#161A22; --surface2:#1D222C; --line:#272D39;
    --ink:#E4E9F1; --muted:#8C96A6; --accent:#F0522F; --accent-soft:#C4705A;
    --shadow:0 1px 2px rgba(0,0,0,.5),0 10px 24px -14px rgba(0,0,0,.8);
    --is-dark:1;
  }
}
:root[data-theme="dark"]{
  --paper:#0E1117; --surface:#161A22; --surface2:#1D222C; --line:#272D39;
  --ink:#E4E9F1; --muted:#8C96A6; --accent:#F0522F; --accent-soft:#C4705A;
  --shadow:0 1px 2px rgba(0,0,0,.5),0 10px 24px -14px rgba(0,0,0,.8);
  --is-dark:1;
}
:root[data-theme="light"]{
  --paper:#EFF2F6; --surface:#FFFFFF; --surface2:#F6F8FB; --line:#D9DFE8;
  --ink:#141821; --muted:#5B6473; --accent:#C33218; --accent-soft:#E79881;
  --shadow:0 1px 2px rgba(20,24,33,.06),0 8px 20px -12px rgba(20,24,33,.22);
  --is-dark:0;
}
*{box-sizing:border-box}
body{
  margin:0; background:var(--paper); color:var(--ink);
  font-family:ui-sans-serif,system-ui,"Segoe UI",Roboto,Helvetica,Arial,sans-serif;
  font-size:15px; line-height:1.5; -webkit-font-smoothing:antialiased;
}
.wrap{max-width:1180px;margin:0 auto;padding:0 20px 72px}
header{padding:34px 0 18px}
.mark{
  font-size:12px; font-weight:800; letter-spacing:.34em; text-transform:uppercase;
  color:var(--accent); display:flex; align-items:center; gap:10px;
}
.mark::after{content:"";flex:1;height:1px;background:var(--line)}
.ver{font-size:11px;letter-spacing:.08em;padding:2px 7px;border-radius:999px;border:1px solid var(--accent);color:var(--accent);font-weight:700}
h1{
  margin:.35em 0 .2em; font-size:clamp(26px,4vw,38px); line-height:1.1;
  font-weight:800; letter-spacing:-.02em; text-wrap:balance;
}
.lede{margin:0;color:var(--muted);max-width:62ch}
.bar{
  position:sticky; top:0; z-index:30; background:var(--paper);
  padding:12px 0; border-bottom:1px solid var(--line); margin-bottom:26px;
}
.bar-in{display:flex;flex-wrap:wrap;gap:8px;align-items:center}
.chip{
  font:inherit; font-size:13px; padding:5px 13px; border-radius:999px; cursor:pointer;
  border:1px solid var(--line); background:var(--surface); color:var(--muted);
}
.chip[aria-pressed="true"]{background:var(--accent);border-color:var(--accent);color:#fff;font-weight:600}
.chip:focus-visible,.card:focus-visible{outline:2px solid var(--accent);outline-offset:2px}
.spacer{flex:1}
.tog{display:flex;align-items:center;gap:7px;font-size:13px;color:var(--muted);cursor:pointer;white-space:nowrap}
.tog input{accent-color:var(--accent);width:15px;height:15px}
section{margin-bottom:34px;scroll-margin-top:76px}
.ghead{display:flex;align-items:baseline;gap:12px;margin:0 0 14px}
.ghead h2{margin:0;font-size:13px;font-weight:800;letter-spacing:.18em;text-transform:uppercase}
.gcount{font-size:12px;color:var(--muted);font-variant-numeric:tabular-nums}
.grid{display:grid;gap:14px;grid-template-columns:repeat(auto-fill,minmax(236px,1fr))}
.pair{display:grid;grid-template-columns:1fr 1fr;gap:6px}
.card{
  background:var(--surface); border:1px solid var(--line); border-radius:12px;
  padding:9px 9px 11px; text-align:left; font:inherit; color:inherit; cursor:pointer;
  display:flex; flex-direction:column; gap:7px; transition:border-color .12s,box-shadow .12s;
}
.card:hover{border-color:var(--accent);box-shadow:var(--shadow)}
.cvwrap{position:relative;background:var(--surface2);border-radius:8px;overflow:hidden}
canvas{display:block;width:100%;height:auto}
.num{
  position:absolute;top:5px;left:7px;font:600 10px/1 ui-monospace,SFMono-Regular,Menlo,monospace;
  color:var(--muted);font-variant-numeric:tabular-nums;
}
.step{
  position:absolute;bottom:5px;left:50%;transform:translateX(-50%);
  font:700 9px/1 ui-sans-serif,system-ui,sans-serif;letter-spacing:.13em;
  text-transform:uppercase;color:var(--muted);
  background:var(--surface);border:1px solid var(--line);border-radius:999px;
  padding:3px 8px;white-space:nowrap;
}
.dlg .pair{margin:14px 0}
.dlg .step{font-size:10px;padding:4px 10px}
.nm{font-size:13px;font-weight:600;line-height:1.25}
.mu{font-size:11px;color:var(--muted);display:flex;align-items:center;gap:5px;line-height:1.3}
.dot{width:7px;height:7px;border-radius:50%;background:var(--accent);flex:none}
.dot.s{background:var(--accent-soft)}
dialog{
  border:1px solid var(--line); border-radius:16px; background:var(--surface); color:var(--ink);
  padding:0; max-width:min(560px,94vw); box-shadow:var(--shadow);
}
dialog::backdrop{background:rgba(8,10,14,.62)}
.dlg{padding:18px}
.dlg h3{margin:0;font-size:19px;font-weight:700;letter-spacing:-.01em}
.dlg .id{font:11px/1 ui-monospace,SFMono-Regular,Menlo,monospace;color:var(--muted);margin-top:5px}
.dlg .cvwrap{margin:14px 0}
.dlg .mu{font-size:13px;margin-bottom:4px}
.close{
  margin-top:12px;width:100%;font:inherit;font-size:14px;font-weight:600;padding:9px;
  border-radius:9px;border:1px solid var(--line);background:var(--surface2);color:var(--ink);cursor:pointer;
}
.note{margin-top:26px;font-size:13px;color:var(--muted);border-top:1px solid var(--line);padding-top:16px}
.note b{color:var(--ink);font-weight:600}
@media (prefers-reduced-motion:reduce){*{transition:none!important}}
</style>"""

BODY = u"""<div class="wrap">
<header>
  <div class="mark">Forja · catálogo de figuras <span class="ver">v3.0</span></div>
  <h1>150 ejercicios, inicio y fin</h1>
  <p class="lede">Dos dibujos por ejercicio — cómo empieza y cómo termina el movimiento —
  con el equipo real y el músculo que trabaja marcado en rojo. Toca cualquiera para verlo
  en grande. El número de la esquina es para que me digas cuál hay que corregir.</p>
</header>
<div class="bar"><div class="bar-in" id="chips"></div></div>
<div id="cat"></div>
<p class="note"><b>Cómo revisarlo:</b> ve grupo por grupo y apúntame el número y qué falla
(postura, equipo que falta, músculo mal marcado). Con esa lista corrijo solo esos.</p>
</div>
<dialog id="dlg"><div class="dlg">
  <h3 id="dnm"></h3><div class="id" id="did"></div>
  <div class="pair">
    <div class="cvwrap"><canvas id="dcvA" width="400" height="400"></canvas><span class="step">Inicio</span></div>
    <div class="cvwrap"><canvas id="dcvB" width="400" height="400"></canvas><span class="step">Fin</span></div>
  </div>
  <div class="mu"><span class="dot"></span><span id="dp"></span></div>
  <div class="mu"><span class="dot s"></span><span id="ds"></span></div>
  <button class="close" id="dclose">Cerrar</button>
</div></dialog>"""

APP = u"""
const GROUPS=__GROUPS__;
const EX=__EX__;
const LAB=g=>g==='Gluteos'?'Gl\\u00fateos':g==='Biceps'?'B\\u00edceps':g==='Triceps'?'Tr\\u00edceps':g;
let zona=true, showGrid=false, filt='Todos';
function isDark(){
  return getComputedStyle(document.documentElement).getPropertyValue('--is-dark').trim()==='1';
}
const cat=document.getElementById('cat');
let cards=[];
function paint(cv,ex,which){
  const dpr=Math.min(window.devicePixelRatio||1,2);
  const w=Math.max(60,cv.clientWidth||120);
  const px=Math.round(w*dpr);
  if(cv.width!==px){cv.width=px;cv.height=px;}
  const ctx=cv.getContext('2d');
  ctx.setTransform(dpr,0,0,dpr,0,0);
  renderFrame(ctx,w,ex,isDark(),zona,showGrid,which);
}
function drawCard(c){
  paint(c.a,c.ex,0);
  if(c.b)paint(c.b,c.ex,1);
  c.drawn=true;
}
function pump(){
  const vh=window.innerHeight||800;
  let budget=24;
  for(let i=0;i<cards.length&&budget>0;i++){
    const c=cards[i];
    if(c.drawn)continue;
    const r=c.a.getBoundingClientRect();
    if(r.bottom<-900||r.top>vh+900)continue;
    drawCard(c);budget--;
  }
}
let pumpQ=null;
function schedulePump(){
  if(pumpQ)return;
  pumpQ=setTimeout(function(){pumpQ=null;pump();},0);
}
window.addEventListener('scroll',schedulePump,{passive:true});
window.addEventListener('resize',schedulePump);
setInterval(schedulePump,600);
function buildCat(){
  cat.textContent='';
  cards=[];
  GROUPS.forEach(function(g){
    if(filt!=='Todos'&&filt!==g)return;
    const list=EX.filter(function(e){return e.group===g;});
    const sec=document.createElement('section');
    const h=document.createElement('div');h.className='ghead';
    const h2=document.createElement('h2');h2.textContent=LAB(g);
    const cn=document.createElement('span');cn.className='gcount';cn.textContent=list.length+' ejercicios';
    h.appendChild(h2);h.appendChild(cn);sec.appendChild(h);
    const grid=document.createElement('div');grid.className='grid';
    list.forEach(function(ex,i){
      const b=document.createElement('button');b.className='card';b.type='button';
      const iso=JSON.stringify(ex.pose)===JSON.stringify(ex.poseB||ex.pose);
      const pair=document.createElement('div');pair.className='pair';
      if(iso)pair.style.gridTemplateColumns='1fr';
      function cell(lab,first){
        const wrap=document.createElement('div');wrap.className='cvwrap';
        const cv=document.createElement('canvas');cv.width=8;cv.height=8;
        cv.style.aspectRatio='1 / 1';
        wrap.appendChild(cv);
        if(first){
          const num=document.createElement('span');num.className='num';
          num.textContent=String(i+1).padStart(2,'0');
          wrap.appendChild(num);
        }
        const st=document.createElement('span');st.className='step';st.textContent=lab;
        wrap.appendChild(st);
        pair.appendChild(wrap);return cv;
      }
      const cvA=cell(iso?'Posicion':'Inicio',true), cvB=iso?null:cell('Fin',false);
      const nm=document.createElement('div');nm.className='nm';nm.textContent=ex.name;
      const mu=document.createElement('div');mu.className='mu';
      const dot=document.createElement('span');dot.className='dot';
      const tx=document.createElement('span');tx.textContent=ex.prim;
      mu.appendChild(dot);mu.appendChild(tx);
      b.appendChild(pair);b.appendChild(nm);b.appendChild(mu);
      b.addEventListener('click',function(){openDlg(ex,g,i+1);});
      grid.appendChild(b);
      cards.push({a:cvA,b:cvB,ex:ex,drawn:false});
    });
    sec.appendChild(grid);cat.appendChild(sec);
  });
  pump();schedulePump();
}
function redrawAll(){cards.forEach(function(c){if(c.drawn)drawCard(c);});}
const chips=document.getElementById('chips');
const gchips=[];
['Todos'].concat(GROUPS).forEach(function(g){
  const b=document.createElement('button');
  b.className='chip';b.type='button';b.textContent=g==='Todos'?'Todos':LAB(g);
  b.setAttribute('aria-pressed',g===filt?'true':'false');
  b.addEventListener('click',function(){
    filt=g;
    gchips.forEach(function(x){x.setAttribute('aria-pressed','false');});
    b.setAttribute('aria-pressed','true');
    buildCat();
  });
  chips.appendChild(b);gchips.push(b);
});
const sp=document.createElement('span');sp.className='spacer';chips.appendChild(sp);
function mkTog(label,init,fn){
  const l=document.createElement('label');l.className='tog';
  const i=document.createElement('input');i.type='checkbox';i.checked=init;
  i.addEventListener('change',function(){fn(i.checked);});
  l.appendChild(i);l.appendChild(document.createTextNode(label));
  chips.appendChild(l);
}
mkTog('M\\u00fasculos trabajados',true,function(v){zona=v;redrawAll();drawDlg();});
mkTog('Cuadr\\u00edcula',false,function(v){showGrid=v;redrawAll();drawDlg();});
const dlg=document.getElementById('dlg');
const dcvA=document.getElementById('dcvA'),dcvB=document.getElementById('dcvB');
let dEx=null;
function drawDlg(){
  if(!dEx||!dlg.open)return;
  const iso=JSON.stringify(dEx.pose)===JSON.stringify(dEx.poseB||dEx.pose);
  const wrapB=dcvB.parentElement, pair=wrapB.parentElement;
  wrapB.style.display=iso?'none':'';
  pair.style.gridTemplateColumns=iso?'1fr':'1fr 1fr';
  pair.firstElementChild.querySelector('.step').textContent=iso?'Posicion':'Inicio';
  paint(dcvA,dEx,0);
  if(!iso)paint(dcvB,dEx,1);
}
function openDlg(ex,g,n){
  dEx=ex;
  document.getElementById('dnm').textContent=ex.name;
  document.getElementById('did').textContent=LAB(g).toUpperCase()+' \\u00b7 '+String(n).padStart(2,'0')+'  \\u2014  '+ex.id;
  document.getElementById('dp').textContent='Principal: '+ex.prim;
  document.getElementById('ds').textContent='Secundario: '+ex.sec;
  dlg.showModal();
  setTimeout(drawDlg,0);
}
document.getElementById('dclose').addEventListener('click',function(){dlg.close();});
dlg.addEventListener('click',function(e){if(e.target===dlg)dlg.close();});
const mq=window.matchMedia('(prefers-color-scheme: dark)');
let cur=isDark();
function themeCheck(){const d=isDark();if(d!==cur){cur=d;redrawAll();drawDlg();}}
if(mq.addEventListener)mq.addEventListener('change',function(){setTimeout(themeCheck,40);});
new MutationObserver(function(){setTimeout(themeCheck,40);})
  .observe(document.documentElement,{attributes:true,attributeFilter:['data-theme','class','style']});
setInterval(themeCheck,900);
let rt;window.addEventListener('resize',function(){
  clearTimeout(rt);rt=setTimeout(function(){redrawAll();drawDlg();},160);
});
buildCat();
window.__forja={EX:EX,render:renderFrame,solve:solve};
"""


def main():
    app = APP.replace("__GROUPS__", repr(GROUPS).replace("'", '"')).replace("__EX__", F.js_ex())
    html = HEAD + "\n" + BODY + "\n<script>\n(function(){\n" + ENGINE + "\n" + app + "\n})();\n</script>\n"
    p = os.path.join(D, "forja_figuras.html")
    io.open(p, "w", encoding="utf-8").write(html)
    print("escrito %s (%d KB, %d ejercicios, %d avisos)" % (p, len(html) // 1024, len(F.EX), bad))


main()
