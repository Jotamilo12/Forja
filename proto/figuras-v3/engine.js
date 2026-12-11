/* ===========================================================
   FORJA — motor de figuras estáticas (v7)
   Lienzo 64x64. Suelo G=57. Figura mira hacia +x.
   Angulos: hDn(0)=abajo, 90=+x (adelante), 180=arriba, -90=-x (atras)
   =========================================================== */
const D2R=Math.PI/180,G=57,T=15.8,AU=8.8,AF=8.3,LU=11.4,LF=10.3,SHW=3.55,HPW=2.35;
const hUp=a=>[Math.sin(a*D2R),-Math.cos(a*D2R)];
const hDn=a=>[Math.sin(a*D2R),Math.cos(a*D2R)];
const lerp=(a,b,t)=>a+(b-a)*t;
const add=(a,b)=>[a[0]+b[0],a[1]+b[1]];
const sub=(a,b)=>[a[0]-b[0],a[1]-b[1]];
const mul=(a,k)=>[a[0]*k,a[1]*k];
const mid=(a,b)=>[(a[0]+b[0])/2,(a[1]+b[1])/2];
const norm=v=>{const d=Math.hypot(v[0],v[1])||1;return [v[0]/d,v[1]/d];};
const hx2rgb=h=>{h=h.replace('#','');return [parseInt(h.slice(0,2),16),parseInt(h.slice(2,4),16),parseInt(h.slice(4,6),16)];};
const mixHex=(a,b,k)=>{const A=hx2rgb(a),B=hx2rgb(b);return 'rgb('+Math.round(A[0]+(B[0]-A[0])*k)+','+Math.round(A[1]+(B[1]-A[1])*k)+','+Math.round(A[2]+(B[2]-A[2])*k)+')';};
const mixPair=(lo,hi,k)=>[mixHex(lo[0],hi[0],k),mixHex(lo[1],hi[1],k)];

function ik2(root,eff,l1,l2,pref){
  let dx=eff[0]-root[0],dy=eff[1]-root[1],d=Math.hypot(dx,dy);
  const mx=l1+l2-1e-3,mn=Math.abs(l1-l2)+1e-3;
  let e=[eff[0],eff[1]];
  if(d>mx){e=[root[0]+dx/d*mx,root[1]+dy/d*mx];d=mx;}
  else if(d<mn){e=[root[0]+dx/d*mn,root[1]+dy/d*mn];d=mn;}
  dx=e[0]-root[0];dy=e[1]-root[1];
  const a=Math.acos(Math.max(-1,Math.min(1,(l1*l1+d*d-l2*l2)/(2*l1*d))));
  const b=Math.atan2(dy,dx);
  const c1=[root[0]+l1*Math.cos(b+a),root[1]+l1*Math.sin(b+a)];
  const c2=[root[0]+l1*Math.cos(b-a),root[1]+l1*Math.sin(b-a)];
  const m=mid(root,e),p=hDn(pref);
  const d1=(c1[0]-m[0])*p[0]+(c1[1]-m[1])*p[1],d2=(c2[0]-m[0])*p[0]+(c2[1]-m[1])*p[1];
  return {j:d1>=d2?c1:c2,e};
}

/* ---------------- resolucion de pose ---------------- */
function armOf(p,s,root){
  if(('wr'+s) in p){const eb=(('eb'+s)in p)?p['eb'+s]:-60;return ik2(root,p['wr'+s],AU,AF,eb);}
  const sa=(('sh'+s)in p)?p['sh'+s]:4, fa=(('fa'+s)in p)?p['fa'+s]:sa;
  const el=add(root,mul(hDn(sa),AU));
  return {j:el,e:add(el,mul(hDn(fa),AF))};
}
function legOf(p,s,root){
  if(('ak'+s) in p){const kb=(('kb'+s)in p)?p['kb'+s]:90;return ik2(root,p['ak'+s],LU,LF,kb);}
  const ha=(('hp'+s)in p)?p['hp'+s]:2, sn=(('sn'+s)in p)?p['sn'+s]:ha;
  const kn=add(root,mul(hDn(ha),LU));
  return {j:kn,e:add(kn,mul(hDn(sn),LF))};
}
function handDir(p,s,arm){
  if(('hn'+s) in p){const a=p['hn'+s]*D2R;return [Math.cos(a),Math.sin(a)];}
  return norm(sub(arm.e,arm.j));
}
function footDir(p,s,leg){
  if(('ft'+s) in p){const a=p['ft'+s]*D2R;return [Math.cos(a),Math.sin(a)];}
  let d=norm(sub(leg.e,leg.j));let fd=[-d[1],d[0]];if(fd[1]<0)fd=[-fd[0],-fd[1]];return fd;
}
function solve(p,front){
  const hip=[p.px,p.py], to=p.to||0, hd=('hd'in p)?p.hd:0;
  const up=hUp(to), rt=[-up[1],up[0]];
  const sh=add(hip,mul(up,T));
  const shN=front?add(sh,mul(rt,SHW)):sh;
  const shF=front?add(sh,mul(rt,-SHW)):sh;
  const hpN=front?add(hip,mul(rt,HPW)):add(hip,[0.3,0]);
  const hpF=front?add(hip,mul(rt,-HPW)):hip;
  const armN=armOf(p,'N',shN), legN=legOf(p,'N',hpN);
  const hasAF=('shF'in p)||('wrF'in p), hasLF=('hpF'in p)||('akF'in p);
  const armF=(hasAF||front)?armOf(p,'F',shF):null;
  const legF=(hasLF||front)?legOf(p,'F',hpF):null;
  return {hip,to,hd,sh,up,rt,shN,shF,hpN,hpF,armN,armF,legN,legF,
          ftN:footDir(p,'N',legN), ftF:legF?footDir(p,'F',legF):null,
          hnN:handDir(p,'N',armN), hnF:armF?handDir(p,'F',armF):null, front:!!front};
}

/* ---------------- perfiles / contornos ---------------- */
function prof(keys,u){
  if(u<=keys[0][0])return keys[0][1];
  for(let i=1;i<keys.length;i++){
    if(u<=keys[i][0]){const k0=keys[i-1],k1=keys[i];return lerp(k0[1],k1[1],(u-k0[0])/(k1[0]-k0[0]));}
  }
  return keys[keys.length-1][1];
}
function chainPts(joints,wkeys,N){
  const segs=[];let tot=0;
  for(let i=1;i<joints.length;i++){const l=Math.hypot(joints[i][0]-joints[i-1][0],joints[i][1]-joints[i-1][1]);segs.push(l);tot+=l;}
  if(tot<=0)return [];
  const raw=[];
  for(let s=0;s<=N;s++){
    let target=s/N*tot,i=0;
    while(i<segs.length-1&&target>segs[i]){target-=segs[i];i++;}
    const f=segs[i]>0?target/segs[i]:0;
    raw.push([lerp(joints[i][0],joints[i+1][0],f),lerp(joints[i][1],joints[i+1][1],f),s/N]);
  }
  const sm=[];
  for(let s=0;s<=N;s++){
    if(s===0||s===N){sm.push(raw[s]);continue;}
    sm.push([raw[s-1][0]*0.25+raw[s][0]*0.5+raw[s+1][0]*0.25,
             raw[s-1][1]*0.25+raw[s][1]*0.5+raw[s+1][1]*0.25,raw[s][2]]);
  }
  return sm.map(p=>[p[0],p[1],prof(wkeys,p[2]),p[2]]);
}
function outline(ctx,pts,wl,wr){
  const n=pts.length,Lp=[],Rp=[];
  for(let i=0;i<n;i++){
    const p=pts[i],q=pts[Math.min(i+1,n-1)],o=pts[Math.max(i-1,0)];
    let tx=q[0]-o[0],ty=q[1]-o[1];const tl=Math.hypot(tx,ty)||1;tx/=tl;ty/=tl;
    const nx=-ty,ny=tx;
    const a=wl?wl[i]:p[2],b=wr?wr[i]:p[2];
    Lp.push([p[0]+nx*a,p[1]+ny*a,tx,ty]);Rp.push([p[0]-nx*b,p[1]-ny*b,tx,ty]);
  }
  ctx.beginPath();
  ctx.moveTo(Lp[0][0],Lp[0][1]);
  for(let i=1;i<n;i++){const m=mid(Lp[i-1],Lp[i]);ctx.quadraticCurveTo(Lp[i-1][0],Lp[i-1][1],m[0],m[1]);}
  ctx.lineTo(Lp[n-1][0],Lp[n-1][1]);
  const e=pts[n-1],we=(wl?wl[n-1]:e[2]);
  ctx.quadraticCurveTo(e[0]+Lp[n-1][2]*we*1.25,e[1]+Lp[n-1][3]*we*1.25,Rp[n-1][0],Rp[n-1][1]);
  for(let i=n-2;i>=0;i--){const m=mid(Rp[i+1],Rp[i]);ctx.quadraticCurveTo(Rp[i+1][0],Rp[i+1][1],m[0],m[1]);}
  ctx.lineTo(Rp[0][0],Rp[0][1]);
  const s=pts[0],ws=(wl?wl[0]:s[2]);
  ctx.quadraticCurveTo(s[0]-Lp[0][2]*ws*1.25,s[1]-Lp[0][3]*ws*1.25,Lp[0][0],Lp[0][1]);
  ctx.closePath();
}
const LEGW=[[0,3.15],[0.16,3.5],[0.34,3.15],[0.465,2.1],[0.53,2.1],[0.63,2.9],[0.8,2.05],[1,1.12]];
const ARMW=[[0,2.18],[0.14,2.14],[0.3,2.3],[0.46,1.63],[0.54,1.53],[0.66,1.93],[0.86,1.35],[1,0.95]];
const TWF=[[0,2.26],[0.15,2.38],[0.45,2.18],[0.68,3.3],[0.86,3.15],[1,2.18]];
const TWB=[[0,3.3],[0.07,3.62],[0.2,2.82],[0.4,2.38],[0.62,2.78],[0.83,3.1],[1,2.28]];
const TWFR=[[0,3.45],[0.14,3.05],[0.38,2.72],[0.58,3.35],[0.8,4.05],[0.93,3.75],[1,2.5]];
function limb(ctx,joints,wkeys,fill,stroke,sw){
  const pts=chainPts(joints,wkeys,22);
  if(!pts.length)return pts;
  outline(ctx,pts);
  ctx.fillStyle=fill;ctx.fill();
  if(stroke){ctx.strokeStyle=stroke;ctx.lineWidth=sw||0.3;ctx.stroke();}
  return pts;
}
function torsoPts(hip,to,front){
  const up=hUp(to),N=24,pts=[],wl=[],wr=[];
  for(let s=0;s<=N;s++){
    const u=s/N;
    pts.push([hip[0]+up[0]*T*u,hip[1]+up[1]*T*u,0,u]);
    if(front){const w=prof(TWFR,u);wl.push(w);wr.push(w);}
    else{wl.push(prof(TWF,u));wr.push(prof(TWB,u));}
  }
  return {pts,wl,wr};
}
function cnp(pts,u,frac){
  let bi=0,bd=1e9;
  for(let i=0;i<pts.length;i++){const d=Math.abs(pts[i][3]-u);if(d<bd){bd=d;bi=i;}}
  const p=pts[bi],q=pts[Math.min(bi+1,pts.length-1)],o=pts[Math.max(bi-1,0)];
  let tx=q[0]-o[0],ty=q[1]-o[1];const tl=Math.hypot(tx,ty)||1;tx/=tl;ty/=tl;
  return [p[0]+(-ty)*p[2]*frac,p[1]+tx*p[2]*frac];
}
function cnpT(tp,u,frac){
  let bi=0,bd=1e9;
  for(let i=0;i<tp.pts.length;i++){const d=Math.abs(tp.pts[i][3]-u);if(d<bd){bd=d;bi=i;}}
  const p=tp.pts[bi],q=tp.pts[Math.min(bi+1,tp.pts.length-1)],o=tp.pts[Math.max(bi-1,0)];
  let tx=q[0]-o[0],ty=q[1]-o[1];const tl=Math.hypot(tx,ty)||1;tx/=tl;ty/=tl;
  const w=frac>0?tp.wl[bi]:tp.wr[bi];
  return [p[0]+(-ty)*w*frac,p[1]+tx*w*frac];
}
function cut(ctx,p0,pc,p1,C,w,a){
  ctx.lineCap="round";
  ctx.strokeStyle=C.cutHi;ctx.globalAlpha=a*0.85;ctx.lineWidth=w;
  ctx.beginPath();ctx.moveTo(p0[0],p0[1]-0.22);ctx.quadraticCurveTo(pc[0],pc[1]-0.22,p1[0],p1[1]-0.22);ctx.stroke();
  ctx.strokeStyle=C.cut;ctx.globalAlpha=a;
  ctx.beginPath();ctx.moveTo(p0[0],p0[1]);ctx.quadraticCurveTo(pc[0],pc[1],p1[0],p1[1]);ctx.stroke();
  ctx.globalAlpha=1;
}
function edgeAxis(pts,u0,u1,frac){
  const out=[];const n=pts.length;
  for(let i=0;i<n;i++){
    const p=pts[i];
    if(p[3]<u0||p[3]>u1)continue;
    const q=pts[Math.min(i+1,n-1)],o=pts[Math.max(i-1,0)];
    let tx=q[0]-o[0],ty=q[1]-o[1];const tl=Math.hypot(tx,ty)||1;tx/=tl;ty/=tl;
    out.push([p[0]+(-ty)*p[2]*frac,p[1]+tx*p[2]*frac]);
  }
  return out;
}
function edgeAxisT(tp,u0,u1,frac){
  const out=[];const n=tp.pts.length;
  for(let i=0;i<n;i++){
    const p=tp.pts[i];
    if(p[3]<u0||p[3]>u1)continue;
    const q=tp.pts[Math.min(i+1,n-1)],o=tp.pts[Math.max(i-1,0)];
    let tx=q[0]-o[0],ty=q[1]-o[1];const tl=Math.hypot(tx,ty)||1;tx/=tl;ty/=tl;
    const w=frac>0?tp.wl[i]:tp.wr[i];
    out.push([p[0]+(-ty)*w*frac,p[1]+tx*w*frac]);
  }
  return out;
}
function pieceFill(ctx,pts,C,st){
  if(!pts||pts.length<2)return null;
  const a=pts[0],b=pts[pts.length-1];
  const g=ctx.createLinearGradient(a[0],a[1],b[0],b[1]);
  const cs=st===1?C.prim:(st===2?C.sec:C.gPiece);
  g.addColorStop(0,cs[0]);g.addColorStop(1,cs[1]);
  outline(ctx,pts);
  ctx.fillStyle=g;ctx.fill();
  ctx.strokeStyle=st===1?C.primEdge:(st===2?C.secEdge:C.pieceEdge);
  ctx.lineWidth=0.22;ctx.stroke();
  return pts;
}
function spindle(ctx,base,u0,u1,frac,wk,C,st){
  const ax=edgeAxis(base,u0,u1,frac);
  if(ax.length<2)return null;
  return pieceFill(ctx,chainPts(ax,wk,14),C,st);
}
function spindleT(ctx,tp,u0,u1,frac,wk,C,st){
  const ax=edgeAxisT(tp,u0,u1,frac);
  if(ax.length<2)return null;
  return pieceFill(ctx,chainPts(ax,wk,14),C,st);
}

/* ---------------- cabeza y pies ---------------- */
function headDraw(ctx,sh,to,hd,C,front){
  const up=hUp(to);
  const base=[sh[0]+up[0]*0.4,sh[1]+up[1]*0.4];
  const ha=(to+hd)*D2R;
  ctx.save();
  ctx.translate(base[0],base[1]);
  ctx.rotate(ha);
  ctx.beginPath();
  if(front){ctx.moveTo(-1.5,1.3);ctx.lineTo(-1.4,-2.05);ctx.lineTo(1.4,-2.05);ctx.lineTo(1.5,1.3);}
  else{ctx.moveTo(-1.35,1.3);ctx.quadraticCurveTo(-1.55,-0.7,-1.15,-2.1);ctx.lineTo(1.45,-1.95);ctx.quadraticCurveTo(1.3,0.2,1.6,1.45);}
  ctx.closePath();
  ctx.fillStyle=C.body;ctx.fill();
  ctx.translate(0,-4.35);
  ctx.scale(0.93,0.93);
  ctx.beginPath();
  if(front){
    ctx.moveTo(-2.6,-0.4);
    ctx.quadraticCurveTo(-2.85,-2.5,-1.0,-3.25);
    ctx.quadraticCurveTo(0,-3.6,1.0,-3.25);
    ctx.quadraticCurveTo(2.85,-2.5,2.6,-0.4);
    ctx.quadraticCurveTo(2.45,1.4,1.55,2.15);
    ctx.quadraticCurveTo(0.6,2.7,-0.55,2.5);
    ctx.quadraticCurveTo(-1.95,2.1,-2.35,0.9);
    ctx.quadraticCurveTo(-2.55,0.25,-2.6,-0.4);
  }else{
    ctx.moveTo(-2.35,-0.55);
    ctx.quadraticCurveTo(-2.6,-2.4,-0.95,-3.2);
    ctx.quadraticCurveTo(0.7,-3.9,2.1,-2.98);
    ctx.quadraticCurveTo(2.98,-2.28,2.94,-1.35);
    ctx.quadraticCurveTo(2.92,-0.86,3.12,-0.54);
    ctx.quadraticCurveTo(3.32,-0.26,3.02,0.12);
    ctx.quadraticCurveTo(2.83,0.42,2.77,0.85);
    ctx.quadraticCurveTo(2.73,1.4,2.2,1.94);
    ctx.quadraticCurveTo(1.55,2.5,0.5,2.62);
    ctx.quadraticCurveTo(-0.85,2.64,-1.75,1.96);
    ctx.quadraticCurveTo(-2.3,1.35,-2.35,-0.55);
  }
  ctx.closePath();
  ctx.fillStyle=C.body;ctx.fill();
  ctx.strokeStyle=C.outline;ctx.lineWidth=0.26;ctx.stroke();
  ctx.restore();
}
function barefoot(ctx,ak,C,fill,y){
  y=(y===undefined)?G:y;const ax=ak[0],ay=ak[1];
  const heel=ax-1.55,toe=ax+3.5;
  ctx.beginPath();
  ctx.moveTo(ax-0.55,ay-0.15);
  ctx.quadraticCurveTo(heel-0.35,y-1.1,heel+0.25,y-0.05);
  ctx.quadraticCurveTo(heel+0.55,y+0.05,heel+1.15,y);
  ctx.lineTo(toe-1.0,y);
  ctx.quadraticCurveTo(toe+0.05,y+0.02,toe-0.12,y-0.6);
  ctx.quadraticCurveTo(toe-0.62,y-0.9,ax+1.5,y-1.12);
  ctx.quadraticCurveTo(ax+0.55,y-1.5,ax+0.35,ay+0.4);
  ctx.quadraticCurveTo(ax+0.12,ay-0.3,ax-0.55,ay-0.15);
  ctx.closePath();
  ctx.fillStyle=fill||C.bodyG(ctx);ctx.fill();
  ctx.strokeStyle=C.outline;ctx.lineWidth=0.28;ctx.stroke();
}
function freeFoot(ctx,ak,dir,C,fill){
  const d=norm(dir);
  const heel=add(ak,mul(d,-1.35)),toe=add(ak,mul(d,3.7));
  ctx.lineCap="round";
  ctx.strokeStyle=C.outline;ctx.lineWidth=2.5;
  ctx.beginPath();ctx.moveTo(heel[0],heel[1]);ctx.lineTo(toe[0],toe[1]);ctx.stroke();
  ctx.strokeStyle=fill||C.bodyG(ctx);ctx.lineWidth=1.95;
  ctx.beginPath();ctx.moveTo(heel[0],heel[1]);ctx.lineTo(toe[0],toe[1]);ctx.stroke();
}
function tiptoeFoot(ctx,ak,C,fill,top){
  top=(top===undefined)?55.3:top;
  const heel=[ak[0]-1.9,ak[1]-0.2],ball=[ak[0]+1.4,top],toe=[ak[0]+3.2,top];
  ctx.beginPath();
  ctx.moveTo(heel[0]-0.3,heel[1]-1.0);
  ctx.quadraticCurveTo(ak[0]+0.6,ak[1]+0.1,ball[0],ball[1]-1.05);
  ctx.lineTo(toe[0],toe[1]-0.55);
  ctx.quadraticCurveTo(toe[0]+0.6,toe[1],toe[0]-0.35,toe[1]);
  ctx.lineTo(ball[0]-0.1,ball[1]);
  ctx.lineTo(heel[0]+0.35,heel[1]+0.2);
  ctx.quadraticCurveTo(heel[0]-0.7,heel[1]+0.1,heel[0]-0.3,heel[1]-1.0);
  ctx.closePath();
  ctx.fillStyle=fill||C.bodyG(ctx);ctx.fill();
  ctx.strokeStyle=C.outline;ctx.lineWidth=0.28;ctx.stroke();
}
function frontFoot(ctx,ak,C,fill,y){
  y=(y===undefined)?G:y;
  const x=ak[0];
  ctx.beginPath();
  ctx.moveTo(x-1.5,ak[1]-0.6);
  ctx.quadraticCurveTo(x-2.0,y-0.6,x-1.9,y);
  ctx.lineTo(x+1.9,y);
  ctx.quadraticCurveTo(x+2.0,y-0.6,x+1.5,ak[1]-0.6);
  ctx.closePath();
  ctx.fillStyle=fill||C.bodyG(ctx);ctx.fill();
  ctx.strokeStyle=C.outline;ctx.lineWidth=0.28;ctx.stroke();
}
function drawFoot(ctx,kind,ak,dir,C,fill,front,y){
  if(kind==='free')freeFoot(ctx,ak,dir,C,fill);
  else if(kind==='tiptoe')tiptoeFoot(ctx,ak,C,fill,y);
  else if(front)frontFoot(ctx,ak,C,fill,y);
  else barefoot(ctx,ak,C,fill,y);
}
/* equipo que se agarra con la mano -> puno cerrado; el resto -> mano abierta */
const GRIPGEAR={plate:1,plate2:1,db:1,db2:1,kb:1,plateheld:1,trapbar:1,landmine:1,
  cable:1,cable2:1,pulldown:1,pullbar:1,dipbars:1,machinepress:1,machinerow:1,
  pecdeckm:1,band:1,wheel:1,ropeatt:1,armpad:1,machinelever:1,cablerowm:1,
  dbmid:1,bbfront:1,dbfront:1,deltpads:1,barback:1,barfront:1,sled:1,
  legpressm:1,hackm:1};
function gripsHand(ex){
  const l=Array.isArray(ex.gear)?ex.gear:(ex.gear?[ex.gear]:[]);
  for(const g of l)if(GRIPGEAR[g])return true;
  return false;
}
function handDraw(ctx,wr,dir,C,fill,closed,ol){
  let d=norm(dir);
  if(!isFinite(d[0])||(d[0]===0&&d[1]===0))d=[0,1];
  const p=[-d[1],d[0]];
  ctx.fillStyle=fill||C.bodyG(ctx);
  ctx.strokeStyle=ol||C.outline;ctx.lineWidth=0.28;
  if(closed){
    const c=add(wr,mul(d,0.5));
    ctx.beginPath();ctx.arc(c[0],c[1],1.44,0,7);ctx.fill();ctx.stroke();
    ctx.save();ctx.globalAlpha=0.45;
    ctx.strokeStyle=C.outline;ctx.lineWidth=0.16;ctx.lineCap="round";
    const a=add(c,mul(p,1.0)),b=add(c,mul(p,-1.0));
    ctx.beginPath();ctx.moveTo(a[0],a[1]);ctx.lineTo(b[0],b[1]);ctx.stroke();
    ctx.restore();
    return;
  }
  const base=add(wr,mul(d,-0.45));
  const A=add(base,mul(p,1.08)),B=add(base,mul(p,-1.08));
  const tip=add(wr,mul(d,2.45));
  const c1=add(add(wr,mul(d,2.05)),mul(p,1.22));
  const c2=add(add(wr,mul(d,2.05)),mul(p,-1.22));
  ctx.beginPath();
  ctx.moveTo(A[0],A[1]);
  ctx.quadraticCurveTo(c1[0],c1[1],tip[0],tip[1]);
  ctx.quadraticCurveTo(c2[0],c2[1],B[0],B[1]);
  ctx.closePath();
  ctx.fill();ctx.stroke();
  ctx.save();ctx.globalAlpha=0.4;
  ctx.strokeStyle=C.outline;ctx.lineWidth=0.14;ctx.lineCap="round";
  const f1=add(add(wr,mul(d,1.35)),mul(p,0.42)),f2=add(add(wr,mul(d,2.15)),mul(p,0.34));
  ctx.beginPath();ctx.moveTo(f1[0],f1[1]);ctx.lineTo(f2[0],f2[1]);ctx.stroke();
  const g1=add(add(wr,mul(d,1.35)),mul(p,-0.42)),g2=add(add(wr,mul(d,2.15)),mul(p,-0.34));
  ctx.beginPath();ctx.moveTo(g1[0],g1[1]);ctx.lineTo(g2[0],g2[1]);ctx.stroke();
  ctx.restore();
}
function stOf(map,region,zona){
  if(!zona)return 0;
  if(map.prim.indexOf(region)>=0)return 1;
  if(map.sec.indexOf(region)>=0)return 2;
  return 0;
}

/* ---------------- figura: vista lateral ---------------- */
function farLimbs(ctx,ex,C,f){
  const fill=C.farG(ctx),ol=C.outlineFar;
  if(f.legF){
    limb(ctx,[f.hpF,f.legF.j,f.legF.e],LEGW,fill,ol);
    drawFoot(ctx,ex.footF||ex.foot,f.legF.e,f.ftF,C,fill,f.front,ex.floorF);
  }
  if(f.armF){
    limb(ctx,[f.shF,f.armF.j,f.armF.e],ARMW,fill,ol);
    handDraw(ctx,f.armF.e,f.hnF,C,fill,gripsHand(ex),ol);
    ctx.beginPath();ctx.arc(f.shF[0],f.shF[1],2.35,0,7);ctx.fillStyle=fill;ctx.fill();
    ctx.strokeStyle=ol;ctx.lineWidth=0.26;ctx.stroke();
  }
}
function deltCap(ctx,root,elbow,C,st){
  const ang=Math.atan2(elbow[1]-root[1],elbow[0]-root[0]);
  ctx.beginPath();
  ctx.arc(root[0],root[1],2.5,ang+Math.PI*0.62,ang-Math.PI*0.62);
  const tip=[root[0]+Math.cos(ang)*3.28,root[1]+Math.sin(ang)*3.28];
  ctx.quadraticCurveTo(root[0]+Math.cos(ang-0.5)*3.0,root[1]+Math.sin(ang-0.5)*3.0,tip[0],tip[1]);
  ctx.quadraticCurveTo(root[0]+Math.cos(ang+0.5)*3.0,root[1]+Math.sin(ang+0.5)*3.0,
    root[0]+Math.cos(ang+Math.PI*0.62)*2.5,root[1]+Math.sin(ang+Math.PI*0.62)*2.5);
  ctx.closePath();
  const dc=st===1?C.prim:(st===2?C.sec:C.gPiece);
  const gD=ctx.createLinearGradient(root[0],root[1]-2.5,root[0],root[1]+3.2);
  gD.addColorStop(0,dc[0]);gD.addColorStop(1,dc[1]);
  ctx.fillStyle=gD;ctx.fill();
  ctx.strokeStyle=st===1?C.primEdge:(st===2?C.secEdge:C.pieceEdge);ctx.lineWidth=0.22;ctx.stroke();
}
function armMuscles(ctx,pts,C,M,zona){
  outline(ctx,pts);ctx.save();ctx.clip();
  spindle(ctx,pts,0.14,0.47,-0.34,[[0,0.65],[0.4,1.3],[0.8,0.85],[1,0.4]],C,stOf(M,'bi',zona));
  spindle(ctx,pts,0.10,0.50,0.36,[[0,0.75],[0.35,1.4],[0.8,0.8],[1,0.38]],C,stOf(M,'tri',zona));
  spindle(ctx,pts,0.53,0.94,-0.28,[[0,0.55],[0.35,1.1],[1,0.38]],C,stOf(M,'forearm',zona));
  spindle(ctx,pts,0.55,0.9,0.32,[[0,0.5],[0.4,0.95],[1,0.33]],C,stOf(M,'forearm',zona));
  ctx.restore();
}
function drawFigSide(ctx,ex,C,zona,f){
  const bodyF=C.bodyG(ctx), outl=C.outline, M=ex.muscle;
  farLimbs(ctx,ex,C,f);
  const tp=torsoPts(f.hip,f.to,false);
  outline(ctx,tp.pts,tp.wl,tp.wr);
  ctx.fillStyle=bodyF;ctx.fill();
  ctx.strokeStyle=outl;ctx.lineWidth=0.3;ctx.stroke();
  outline(ctx,tp.pts,tp.wl,tp.wr);
  ctx.save();ctx.clip();
  spindleT(ctx,tp,0.16,0.54,-0.52,[[0,0.55],[0.5,0.78],[1,0.42]],C,stOf(M,'lowback',zona));
  const dA=cnpT(tp,0.85,-0.6),dB=cnpT(tp,0.64,-0.95),dC=cnpT(tp,0.5,-0.45),dD=cnpT(tp,0.58,0.05),dE=cnpT(tp,0.78,0.1);
  const stLat=stOf(M,'lats',zona);
  ctx.beginPath();
  ctx.moveTo(dA[0],dA[1]);
  ctx.quadraticCurveTo(dB[0],dB[1],dC[0],dC[1]);
  ctx.quadraticCurveTo((dC[0]+dD[0])/2,(dC[1]+dD[1])/2+0.3,dD[0],dD[1]);
  ctx.quadraticCurveTo(dE[0],dE[1],dA[0],dA[1]);
  ctx.closePath();
  const lc=stLat===1?C.prim:(stLat===2?C.sec:C.gPiece);
  const gd=ctx.createLinearGradient(dA[0],dA[1],dC[0],dC[1]);
  gd.addColorStop(0,lc[0]);gd.addColorStop(1,lc[1]);
  ctx.fillStyle=gd;ctx.fill();
  ctx.strokeStyle=stLat===1?C.primEdge:(stLat===2?C.secEdge:C.pieceEdge);ctx.lineWidth=0.22;ctx.stroke();
  spindleT(ctx,tp,0.2,0.57,0.14,[[0,0.95],[0.5,1.2],[1,0.7]],C,stOf(M,'abs',zona));
  spindleT(ctx,tp,0.2,0.59,0.64,[[0,0.7],[0.5,0.98],[1,0.55]],C,stOf(M,'obli',zona));
  spindleT(ctx,tp,0.6,0.84,0.55,[[0,0.5],[0.45,1.18],[1,0.42]],C,stOf(M,'chest',zona));
  spindleT(ctx,tp,0.86,1.0,-0.38,[[0,0.4],[0.5,0.95],[1,0.3]],C,stOf(M,'traps',zona));
  cut(ctx,cnpT(tp,0.30,0.9),[(cnpT(tp,0.29,0.55)[0]+cnpT(tp,0.30,0.9)[0])/2,cnpT(tp,0.295,0.7)[1]+0.1],cnpT(tp,0.29,0.42),C,0.18,0.4);
  cut(ctx,cnpT(tp,0.42,0.92),[(cnpT(tp,0.41,0.55)[0]+cnpT(tp,0.42,0.92)[0])/2,cnpT(tp,0.415,0.72)[1]+0.1],cnpT(tp,0.41,0.44),C,0.18,0.4);
  cut(ctx,cnpT(tp,0.54,0.94),[(cnpT(tp,0.53,0.58)[0]+cnpT(tp,0.54,0.94)[0])/2,cnpT(tp,0.535,0.75)[1]+0.1],cnpT(tp,0.53,0.46),C,0.18,0.4);
  ctx.restore();
  const ptsLegN=limb(ctx,[f.hpN,f.legN.j,f.legN.e],LEGW,bodyF,outl);
  drawFoot(ctx,ex.foot,f.legN.e,f.ftN,C,null,false,ex.floorN);
  outline(ctx,ptsLegN);
  ctx.save();ctx.clip();
  spindle(ctx,ptsLegN,0.05,0.49,-0.36,[[0,1.2],[0.3,2.05],[0.72,1.75],[0.87,1.3],[1,0.6]],C,stOf(M,'quads',zona));
  spindle(ctx,ptsLegN,0.04,0.505,0.40,[[0,1.4],[0.35,2.0],[0.75,1.4],[1,0.55]],C,stOf(M,'hams',zona));
  spindle(ctx,ptsLegN,0.535,0.80,0.32,[[0,0.85],[0.3,1.7],[0.65,1.3],[1,0.45]],C,stOf(M,'calf',zona));
  spindle(ctx,ptsLegN,0.55,0.96,-0.3,[[0,0.65],[0.4,1.0],[1,0.4]],C,stOf(M,'tibia',zona));
  cut(ctx,cnp(ptsLegN,0.71,0.52),cnp(ptsLegN,0.77,0.55),cnp(ptsLegN,0.83,0.36),C,0.16,0.3);
  cut(ctx,cnp(ptsLegN,0.40,-0.5),cnp(ptsLegN,0.455,-0.85),cnp(ptsLegN,0.505,-0.3),C,0.18,0.35);
  ctx.restore();
  const gluAx=[cnp(ptsLegN,0.12,0.9),cnp(ptsLegN,0.05,0.62)].concat(edgeAxisT(tp,0.0,0.17,-0.68));
  pieceFill(ctx,chainPts(gluAx,[[0,0.55],[0.35,2.0],[0.6,2.15],[1,0.5]],14),C,stOf(M,'glute',zona));
  headDraw(ctx,f.sh,f.to,f.hd,C,false);
  armMuscles(ctx,limb(ctx,[f.shN,f.armN.j,f.armN.e],ARMW,bodyF,outl),C,M,zona);
  handDraw(ctx,f.armN.e,f.hnN,C,bodyF,gripsHand(ex));
  deltCap(ctx,f.shN,f.armN.j,C,stOf(M,'delt',zona));
}

/* ---------------- figura: vista frontal ---------------- */
function frontLeg(ctx,pts,C,M,zona){
  outline(ctx,pts);ctx.save();ctx.clip();
  spindle(ctx,pts,0.05,0.5,-0.22,[[0,1.15],[0.32,1.95],[0.75,1.5],[1,0.55]],C,stOf(M,'quads',zona));
  spindle(ctx,pts,0.06,0.42,0.62,[[0,0.8],[0.4,1.35],[1,0.45]],C,stOf(M,'adduct',zona));
  spindle(ctx,pts,0.05,0.4,-0.72,[[0,0.7],[0.4,1.2],[1,0.4]],C,stOf(M,'abduct',zona));
  spindle(ctx,pts,0.55,0.82,0.3,[[0,0.8],[0.32,1.6],[0.7,1.2],[1,0.45]],C,stOf(M,'calf',zona));
  spindle(ctx,pts,0.55,0.82,-0.3,[[0,0.75],[0.32,1.5],[0.7,1.1],[1,0.42]],C,stOf(M,'calf',zona));
  ctx.restore();
}
function drawFigFront(ctx,ex,C,zona,f){
  const bodyF=C.bodyG(ctx), outl=C.outline, M=ex.muscle, far=C.farG(ctx), ofar=C.outlineFar;
  // ---- lado lejano (detras del torso) ----
  armMuscles(ctx,limb(ctx,[f.shF,f.armF.j,f.armF.e],ARMW,far,ofar),C,M,zona);
  handDraw(ctx,f.armF.e,f.hnF,C,far,gripsHand(ex),ofar);
  deltCap(ctx,f.shF,f.armF.j,C,stOf(M,'delt',zona));
  const ptsLF=limb(ctx,[f.hpF,f.legF.j,f.legF.e],LEGW,far,ofar);
  drawFoot(ctx,ex.footF||ex.foot,f.legF.e,f.ftF,C,far,true,ex.floorF);
  frontLeg(ctx,ptsLF,C,M,zona);
  const tp=torsoPts(f.hip,f.to,true);
  outline(ctx,tp.pts,tp.wl,tp.wr);
  ctx.fillStyle=bodyF;ctx.fill();
  ctx.strokeStyle=outl;ctx.lineWidth=0.3;ctx.stroke();
  outline(ctx,tp.pts,tp.wl,tp.wr);
  ctx.save();ctx.clip();
  const stL=stOf(M,'lats',zona);
  spindleT(ctx,tp,0.38,0.76,0.86,[[0,0.5],[0.45,1.25],[1,0.4]],C,stL);
  spindleT(ctx,tp,0.38,0.76,-0.86,[[0,0.5],[0.45,1.25],[1,0.4]],C,stL);
  const stO=stOf(M,'obli',zona);
  spindleT(ctx,tp,0.16,0.5,0.7,[[0,0.55],[0.5,1.05],[1,0.42]],C,stO);
  spindleT(ctx,tp,0.16,0.5,-0.7,[[0,0.55],[0.5,1.05],[1,0.42]],C,stO);
  const stA=stOf(M,'abs',zona);
  spindleT(ctx,tp,0.14,0.58,0.3,[[0,0.7],[0.5,0.95],[1,0.6]],C,stA);
  spindleT(ctx,tp,0.14,0.58,-0.3,[[0,0.7],[0.5,0.95],[1,0.6]],C,stA);
  const stC=stOf(M,'chest',zona);
  spindleT(ctx,tp,0.6,0.87,0.52,[[0,0.6],[0.45,1.5],[1,0.5]],C,stC);
  spindleT(ctx,tp,0.6,0.87,-0.52,[[0,0.6],[0.45,1.5],[1,0.5]],C,stC);
  const stT=stOf(M,'traps',zona);
  spindleT(ctx,tp,0.88,1.0,0.42,[[0,0.45],[0.5,1.0],[1,0.3]],C,stT);
  spindleT(ctx,tp,0.88,1.0,-0.42,[[0,0.45],[0.5,1.0],[1,0.3]],C,stT);
  for(const u of [0.30,0.42,0.54]){
    cut(ctx,cnpT(tp,u,0.62),cnpT(tp,u,0),cnpT(tp,u,-0.62),C,0.17,0.35);
  }
  cut(ctx,cnpT(tp,0.58,0.06),cnpT(tp,0.36,0.06),cnpT(tp,0.16,0.06),C,0.15,0.3);
  ctx.restore();
  const ptsLN=limb(ctx,[f.hpN,f.legN.j,f.legN.e],LEGW,bodyF,outl);
  drawFoot(ctx,ex.foot,f.legN.e,f.ftN,C,null,true,ex.floorN);
  frontLeg(ctx,ptsLN,C,M,zona);
  const dn=mul(f.up,-1), cro=add(f.hip,mul(dn,0.3));
  cut(ctx,add(add(cro,mul(f.rt,-2.45)),mul(dn,3.3)),cro,
          add(add(cro,mul(f.rt,2.45)),mul(dn,3.3)),C,0.26,0.6);
  headDraw(ctx,f.sh,f.to,f.hd,C,true);
  armMuscles(ctx,limb(ctx,[f.shN,f.armN.j,f.armN.e],ARMW,bodyF,outl),C,M,zona);
  handDraw(ctx,f.armN.e,f.hnN,C,bodyF,gripsHand(ex));
  deltCap(ctx,f.shN,f.armN.j,C,stOf(M,'delt',zona));
}
