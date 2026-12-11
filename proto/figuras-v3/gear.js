/* ===========================================================
   FORJA — biblioteca de equipo (v7)
   Cada entrada: {b:fn} se dibuja DETRAS de la figura, {f:fn} DELANTE.
   fn(ctx, fig, C, ex)   —  ex.gp = parametros opcionales
   =========================================================== */
function rr(ctx,x,y,w,h,r){
  r=Math.min(r,Math.abs(w)/2,Math.abs(h)/2);
  ctx.beginPath();
  ctx.moveTo(x+r,y);ctx.lineTo(x+w-r,y);ctx.quadraticCurveTo(x+w,y,x+w,y+r);
  ctx.lineTo(x+w,y+h-r);ctx.quadraticCurveTo(x+w,y+h,x+w-r,y+h);
  ctx.lineTo(x+r,y+h);ctx.quadraticCurveTo(x,y+h,x,y+h-r);
  ctx.lineTo(x,y+r);ctx.quadraticCurveTo(x,y,x+r,y);ctx.closePath();
}
function padRect(ctx,x,y,w,h,r,C){rr(ctx,x,y,w,h,r);ctx.fillStyle=C.pad;ctx.fill();ctx.strokeStyle=C.padE;ctx.lineWidth=0.28;ctx.stroke();}
function metalRect(ctx,x,y,w,h,r,C){rr(ctx,x,y,w,h,r);const g=ctx.createLinearGradient(x,y,x,y+h);g.addColorStop(0,C.metalL);g.addColorStop(1,C.metalD);ctx.fillStyle=g;ctx.fill();ctx.strokeStyle=C.metalD;ctx.lineWidth=0.24;ctx.stroke();}
function padBar(ctx,p0,p1,w,C){ctx.lineCap="round";ctx.strokeStyle=C.padE;ctx.lineWidth=w+0.5;ctx.beginPath();ctx.moveTo(p0[0],p0[1]);ctx.lineTo(p1[0],p1[1]);ctx.stroke();ctx.strokeStyle=C.pad;ctx.lineWidth=w;ctx.beginPath();ctx.moveTo(p0[0],p0[1]);ctx.lineTo(p1[0],p1[1]);ctx.stroke();}
function metalBar(ctx,p0,p1,w,C){ctx.lineCap="round";ctx.strokeStyle=C.metalD;ctx.lineWidth=w+0.35;ctx.beginPath();ctx.moveTo(p0[0],p0[1]);ctx.lineTo(p1[0],p1[1]);ctx.stroke();ctx.strokeStyle=C.metal;ctx.lineWidth=w;ctx.beginPath();ctx.moveTo(p0[0],p0[1]);ctx.lineTo(p1[0],p1[1]);ctx.stroke();}
function cableLine(ctx,p0,p1,C){ctx.lineCap="round";ctx.strokeStyle=C.cable;ctx.lineWidth=0.55;ctx.beginPath();ctx.moveTo(p0[0],p0[1]);ctx.lineTo(p1[0],p1[1]);ctx.stroke();}
function pulley(ctx,c,C){
  ctx.beginPath();ctx.arc(c[0],c[1],1.35,0,7);ctx.fillStyle=C.metal;ctx.fill();
  ctx.strokeStyle=C.metalD;ctx.lineWidth=0.28;ctx.stroke();
  ctx.beginPath();ctx.arc(c[0],c[1],0.45,0,7);ctx.fillStyle=C.metalD;ctx.fill();
}
function drawPlate(ctx,c,r,C){
  ctx.beginPath();ctx.arc(c[0],c[1],r,0,7);
  const gp=ctx.createLinearGradient(c[0],c[1]-r,c[0],c[1]+r);
  gp.addColorStop(0,C.plate[0]);gp.addColorStop(1,C.plate[1]);
  ctx.fillStyle=gp;ctx.fill();
  ctx.strokeStyle=C.plateRim;ctx.lineWidth=0.4;ctx.stroke();
  ctx.beginPath();ctx.arc(c[0],c[1],r*0.58,0,7);
  ctx.strokeStyle=C.plateRim;ctx.lineWidth=0.26;ctx.stroke();
  ctx.beginPath();ctx.arc(c[0],c[1],1.0,0,7);ctx.fillStyle=C.collar;ctx.fill();
  ctx.beginPath();ctx.arc(c[0],c[1],0.5,0,7);ctx.fillStyle=C.barTip;ctx.fill();
}
function drawFist(ctx,c,C){ctx.beginPath();ctx.arc(c[0],c[1],1.38,0,7);ctx.fillStyle=C.fist;ctx.fill();ctx.strokeStyle=C.outline;ctx.lineWidth=0.3;ctx.stroke();}
function drawRoller(ctx,c,C,r){
  r=r||2.15;
  ctx.beginPath();ctx.arc(c[0],c[1],r,0,7);ctx.fillStyle=C.rollerE;ctx.fill();
  ctx.beginPath();ctx.arc(c[0],c[1],r*0.72,0,7);ctx.fillStyle=C.roller;ctx.fill();
  ctx.strokeStyle=C.metalD;ctx.lineWidth=0.22;ctx.beginPath();ctx.arc(c[0],c[1],r,0,7);ctx.stroke();
}
function stackTower(ctx,x,y0,y1,C){
  metalRect(ctx,x-2.6,y0,5.2,y1-y0,0.5,C);
  ctx.strokeStyle=C.metalD;ctx.lineWidth=0.2;
  for(let y=y0+2.0;y<y1-0.6;y+=2.0){ctx.beginPath();ctx.moveTo(x-2.0,y);ctx.lineTo(x+2.0,y);ctx.stroke();}
}
function dumbbell(ctx,c,C,vert,r,half){
  r=r||1.75;half=half||2.4;
  const a=vert?[c[0],c[1]-half]:[c[0]-half,c[1]];
  const b=vert?[c[0],c[1]+half]:[c[0]+half,c[1]];
  ctx.strokeStyle=C.barMetal;ctx.lineWidth=0.9;ctx.lineCap="round";
  ctx.beginPath();ctx.moveTo(a[0],a[1]);ctx.lineTo(b[0],b[1]);ctx.stroke();
  drawPlate(ctx,a,r,C);drawPlate(ctx,b,r,C);
  drawFist(ctx,c,C);
}
function kettle(ctx,c,C){
  ctx.strokeStyle=C.metalD;ctx.lineWidth=0.7;
  ctx.beginPath();ctx.arc(c[0],c[1]+0.2,1.5,Math.PI*1.15,Math.PI*1.85);ctx.stroke();
  ctx.beginPath();ctx.arc(c[0],c[1]+2.6,2.15,0,7);
  const g=ctx.createLinearGradient(c[0],c[1]+0.5,c[0],c[1]+4.7);
  g.addColorStop(0,C.plate[0]);g.addColorStop(1,C.plate[1]);
  ctx.fillStyle=g;ctx.fill();ctx.strokeStyle=C.plateRim;ctx.lineWidth=0.3;ctx.stroke();
  drawFist(ctx,c,C);
}
function torsoAxis(f){const d=norm(sub(f.sh,f.hip));return {d,n:[-d[1],d[0]]};}
function legsDown(ctx,x0,x1,ytop,C){
  metalRect(ctx,x0-0.7,ytop,1.5,G-ytop,0.3,C);
  metalRect(ctx,x1-0.8,ytop,1.5,G-ytop,0.3,C);
  metalRect(ctx,x0-2.2,G-1.3,4.6,1.5,0.5,C);
  metalRect(ctx,x1-2.3,G-1.3,4.6,1.5,0.5,C);
}
function gp(ex,k,d){return (ex.gp&&ex.gp[k]!==undefined)?ex.gp[k]:d;}
function nearWrist(f){return f.armN.e;}

/* ---------- bancos ---------- */
function benchPad(ctx,f,C,ex,back,fwd,off,w){
  const {d,n}=torsoAxis(f);
  const b=mul(n,-(off===undefined?3.5:off));
  const p0=add(add(f.hip,b),mul(d,-(back===undefined?2.5:back)));
  const p1=add(add(f.sh,b),mul(d,(fwd===undefined?4.5:fwd)));
  padBar(ctx,p0,p1,w||4.4,C);
  return {p0,p1};
}
const GEARS={
  /* ===== barras y pesos en la mano ===== */
  plate:{f:(ctx,f,C,ex)=>{const w=nearWrist(f);drawPlate(ctx,[w[0]+gp(ex,'dx',0.9),w[1]+gp(ex,'dy',-0.15)],gp(ex,'r',3.35),C);drawFist(ctx,w,C);}},
  plate2:{f:(ctx,f,C,ex)=>{
    if(f.armF){const w2=f.armF.e;drawPlate(ctx,[w2[0]+gp(ex,'dx',0.9),w2[1]+gp(ex,'dy',-0.15)],gp(ex,'r',3.35),C);drawFist(ctx,w2,C);}
    const w=nearWrist(f);drawPlate(ctx,[w[0]+gp(ex,'dx',0.9),w[1]+gp(ex,'dy',-0.15)],gp(ex,'r',3.35),C);drawFist(ctx,w,C);}},
  barback:{b:(ctx,f,C,ex)=>{
    const c=add(add(f.sh,mul(f.up,gp(ex,'up',1.4))),[gp(ex,'dx',-0.8),0]);
    metalBar(ctx,[c[0]-5.6,c[1]],[c[0]+5.6,c[1]],1.0,C);
    drawPlate(ctx,[c[0]-5.3,c[1]],2.5,C);drawPlate(ctx,[c[0]+5.3,c[1]],2.5,C);}},
  barfront:{f:(ctx,f,C,ex)=>{
    const c=add(add(f.sh,mul(f.up,gp(ex,'up',0.6))),[gp(ex,'dx',2.4),0]);
    metalBar(ctx,[c[0]-5.6,c[1]],[c[0]+5.6,c[1]],1.0,C);
    drawPlate(ctx,[c[0]-5.3,c[1]],2.5,C);drawPlate(ctx,[c[0]+5.3,c[1]],2.5,C);}},
  db:{f:(ctx,f,C,ex)=>dumbbell(ctx,nearWrist(f),C,gp(ex,'vert',1)?true:false,gp(ex,'r',1.75))},
  db2:{f:(ctx,f,C,ex)=>{
    const v=gp(ex,'vert',1)?true:false;
    if(f.armF)dumbbell(ctx,f.armF.e,C,v,gp(ex,'r',1.75));
    dumbbell(ctx,nearWrist(f),C,v,gp(ex,'r',1.75));}},
  kb:{f:(ctx,f,C)=>kettle(ctx,nearWrist(f),C)},
  fists:{},
  plateheld:{f:(ctx,f,C,ex)=>{
    const w=nearWrist(f),c=[w[0]+gp(ex,'dx',1.4),w[1]+gp(ex,'dy',0)];
    ctx.beginPath();ctx.ellipse(c[0],c[1],gp(ex,'r',1.05),gp(ex,'ry',3.6),0,0,7);
    const g=ctx.createLinearGradient(c[0]-1,c[1]-3.6,c[0]+1,c[1]+3.6);
    g.addColorStop(0,C.plate[0]);g.addColorStop(1,C.plate[1]);
    ctx.fillStyle=g;ctx.fill();ctx.strokeStyle=C.plateRim;ctx.lineWidth=0.32;ctx.stroke();
    drawFist(ctx,w,C);if(f.armF)drawFist(ctx,f.armF.e,C);}},
  trapbar:{f:(ctx,f,C)=>{
    const w=nearWrist(f);
    metalBar(ctx,[w[0]-3.6,w[1]-0.2],[w[0]+3.6,w[1]-0.2],0.7,C);
    drawPlate(ctx,[w[0]-3.9,G-3.6],3.4,C);drawPlate(ctx,[w[0]+3.9,G-3.6],3.4,C);
    metalBar(ctx,[w[0]-3.6,w[1]-0.2],[w[0]-3.9,G-3.6],0.6,C);
    metalBar(ctx,[w[0]+3.6,w[1]-0.2],[w[0]+3.9,G-3.6],0.6,C);
    drawFist(ctx,w,C);}},
  landmine:{f:(ctx,f,C,ex)=>{
    const w=nearWrist(f),a=[gp(ex,'ax',8),G-1.2];
    metalBar(ctx,a,[w[0]+1.2,w[1]-0.6],0.8,C);
    metalRect(ctx,a[0]-2.2,G-2.0,4.4,2.2,0.5,C);
    drawPlate(ctx,[w[0]+2.4,w[1]-1.0],2.3,C);drawFist(ctx,w,C);}},
  /* ===== bancos y asientos ===== */
  benchflat:{b:(ctx,f,C,ex)=>{const b=benchPad(ctx,f,C,ex,gp(ex,'back',2.5),gp(ex,'fwd',4.5),gp(ex,'off',3.5),4.4);
    legsDown(ctx,b.p0[0],b.p1[0],Math.max(b.p0[1],b.p1[1])+1.6,C);}},
  benchback:{b:(ctx,f,C,ex)=>{const b=benchPad(ctx,f,C,ex,gp(ex,'back',1.0),gp(ex,'fwd',3.0),gp(ex,'off',3.4),4.2);
    padRect(ctx,f.hip[0]-6.2,f.hip[1]+2.2,gp(ex,'sw',10.5),3.4,1.2,C);
    metalRect(ctx,f.hip[0]-2.4,f.hip[1]+5.2,2.2,G-(f.hip[1]+5.2),0.5,C);
    metalRect(ctx,f.hip[0]-7.0,G-1.4,15.5,1.6,0.6,C);}},
  seatpad:{b:(ctx,f,C,ex)=>{
    padRect(ctx,f.hip[0]-gp(ex,'sx',6.6),f.hip[1]+2.0,gp(ex,'sw',10.2),3.4,1.2,C);
    metalRect(ctx,f.hip[0]-2.6,f.hip[1]+5.2,2.4,G-(f.hip[1]+5.2),0.5,C);
    metalRect(ctx,f.hip[0]-7.5,G-1.4,17,1.6,0.6,C);}},
  seatback:{b:(ctx,f,C,ex)=>{
    padRect(ctx,f.hip[0]-gp(ex,'sx',6.6),f.hip[1]+2.0,gp(ex,'sw',10.2),3.4,1.2,C);
    padBar(ctx,[f.hip[0]-2.0,f.hip[1]+0.6],[f.sh[0]-2.2,f.sh[1]+0.6],3.6,C);
    metalRect(ctx,f.hip[0]-2.6,f.hip[1]+5.2,2.4,G-(f.hip[1]+5.2),0.5,C);
    metalRect(ctx,f.hip[0]-7.5,G-1.4,17,1.6,0.6,C);}},
  preacher:{b:(ctx,f,C,ex)=>{
    const w=nearWrist(f);
    padRect(ctx,f.hip[0]-6.0,f.hip[1]+2.0,10.0,3.4,1.2,C);
    metalRect(ctx,f.hip[0]-2.6,f.hip[1]+5.4,2.4,G-(f.hip[1]+5.4),0.5,C);
    metalRect(ctx,f.hip[0]-7.0,G-1.4,17,1.6,0.6,C);
    padBar(ctx,[f.shN[0]+1.4,f.shN[1]+2.6],[f.armN.j[0]+2.2,f.armN.j[1]+1.4],4.0,C);}},
  hipbench:{b:(ctx,f,C,ex)=>{
    const {d,n}=torsoAxis(f);
    const b=mul(n,-3.6);
    padBar(ctx,add(add(f.sh,b),mul(d,-3.0)),add(add(f.sh,b),mul(d,3.4)),4.2,C);
    metalRect(ctx,f.sh[0]-1.0,f.sh[1]+4.2,2.0,G-(f.sh[1]+4.2),0.4,C);}},
  step:{b:(ctx,f,C,ex)=>{const ax=gp(ex,'x',f.legN.e[0]);metalRect(ctx,ax-3.8,gp(ex,'top',55.3),8.4,G-gp(ex,'top',55.3)+0.6,0.5,C);}},
  box:{b:(ctx,f,C,ex)=>{const top=gp(ex,'top',48.5),x=gp(ex,'x',f.legN.e[0]);
    metalRect(ctx,x-5.0,top,11.5,G-top,0.6,C);}},
  mat:{b:(ctx,f,C,ex)=>{padRect(ctx,gp(ex,'x0',10),G-1.5,gp(ex,'w',44),1.7,0.7,C);}},
  wall:{b:(ctx,f,C,ex)=>{metalRect(ctx,gp(ex,'x',6)-2.2,gp(ex,'y0',14),2.6,G-gp(ex,'y0',14),0.3,C);}},
  /* ===== maquinas de pierna ===== */
  legext:{f:(ctx,f,C)=>{
    const knee=f.legN.j,ak=f.legN.e;
    let d=norm(sub(ak,knee));let perp=[d[1],-d[0]];if(perp[0]<0)perp=[-perp[0],-perp[1]];
    const roller=add(ak,mul(perp,1.7));
    metalBar(ctx,knee,roller,1.3,C);
    ctx.beginPath();ctx.arc(knee[0],knee[1],1.0,0,7);ctx.fillStyle=C.metal;ctx.fill();
    ctx.strokeStyle=C.metalD;ctx.lineWidth=0.25;ctx.stroke();
    drawRoller(ctx,roller,C);}},
  legcurlm:{f:(ctx,f,C)=>{
    const hip=f.hip,knee=f.legN.j,ak=f.legN.e;
    padRect(ctx,hip[0]+3.4,hip[1]-3.0,Math.max(2,knee[0]-hip[0]-1.0),2.5,0.9,C);
    metalBar(ctx,[knee[0]-1.0,hip[1]-3.0],[knee[0]-1.0,hip[1]-6.8],0.9,C);
    let d=norm(sub(ak,knee));let perp=[-d[1],d[0]];if(perp[0]>0)perp=[-perp[0],-perp[1]];
    const roller=add(ak,mul(perp,1.6));
    metalBar(ctx,knee,roller,1.2,C);
    drawRoller(ctx,roller,C);}},
  proncurl:{f:(ctx,f,C)=>{
    const knee=f.legN.j,ak=f.legN.e;
    let d=norm(sub(ak,knee));let perp=[-d[1],d[0]];if(perp[1]>0)perp=[-perp[0],-perp[1]];
    const roller=add(ak,mul(perp,1.8));
    metalBar(ctx,knee,roller,1.2,C);drawRoller(ctx,roller,C);}},
  calfseat:{f:(ctx,f,C)=>{
    const k=f.legN.j;
    padRect(ctx,k[0]-3.2,k[1]-4.6,7.0,2.6,0.9,C);
    metalBar(ctx,[k[0]+0.3,k[1]-4.6],[k[0]+0.3,k[1]-9.0],1.0,C);
    drawPlate(ctx,[k[0]+0.3,k[1]-10.6],2.6,C);}},
  legpressm:{b:(ctx,f,C,ex)=>{
    padRect(ctx,f.hip[0]-2.4,f.hip[1]-1.0,7.0,7.0,1.0,C);
    const {d,n}=torsoAxis(f);
    padBar(ctx,add(f.hip,mul(n,-3.4)),add(add(f.sh,mul(n,-3.4)),mul(d,3.2)),4.4,C);
    metalRect(ctx,f.hip[0]-4.0,G-2.0,26,2.2,0.6,C);},
    f:(ctx,f,C,ex)=>{
    const ak=f.legN.e,kn=f.legN.j;let d=norm(sub(ak,kn));
    const plt=add(ak,mul(d,2.0));
    ctx.save();ctx.translate(plt[0],plt[1]);ctx.rotate(Math.atan2(d[1],d[0]));
    metalRect(ctx,-0.9,-6.5,1.8,13,0.4,C);ctx.restore();
    drawPlate(ctx,add(plt,mul(d,2.6)),3.0,C);}},
  hackm:{b:(ctx,f,C,ex)=>{
    const {d,n}=torsoAxis(f);
    padBar(ctx,add(f.hip,mul(n,-3.6)),add(add(f.sh,mul(n,-3.6)),mul(d,3.0)),4.6,C);
    metalRect(ctx,gp(ex,'rx',13),10,2.0,G-10,0.4,C);
    metalRect(ctx,f.hip[0]-9,G-1.6,26,1.8,0.5,C);},
    f:(ctx,f,C,ex)=>{
    padBar(ctx,[f.shN[0]-2.0,f.shN[1]-2.6],[f.shN[0]+4.4,f.shN[1]-2.6],3.4,C);}},
  smith:{b:(ctx,f,C,ex)=>{
    metalRect(ctx,gp(ex,'x0',15),6,1.6,G-6,0.3,C);
    metalRect(ctx,gp(ex,'x1',44),6,1.6,G-6,0.3,C);
    metalRect(ctx,gp(ex,'x0',15)-2.4,G-1.6,7,1.8,0.5,C);
    metalRect(ctx,gp(ex,'x1',44)-2.4,G-1.6,7,1.8,0.5,C);}},
  abdm:{b:(ctx,f,C,ex)=>{
    padRect(ctx,f.hip[0]-5.4,f.hip[1]+2.0,10.8,3.4,1.2,C);
    padBar(ctx,[f.hip[0],f.hip[1]+0.6],[f.sh[0],f.sh[1]+0.8],3.8,C);
    metalRect(ctx,f.hip[0]-1.2,f.hip[1]+5.2,2.4,G-(f.hip[1]+5.2),0.5,C);
    metalRect(ctx,f.hip[0]-8,G-1.4,17,1.6,0.6,C);},
    f:(ctx,f,C,ex)=>{
    const a=f.legN.j,b=f.legF.j;
    if(gp(ex,'inner',0)){
      padRect(ctx,a[0]-4.0,a[1]-2.2,3.0,5.4,1.0,C);
      padRect(ctx,b[0]+1.0,b[1]-2.2,3.0,5.4,1.0,C);
    }else{
      padRect(ctx,a[0]+1.0,a[1]-2.2,3.0,5.4,1.0,C);
      padRect(ctx,b[0]-4.0,b[1]-2.2,3.0,5.4,1.0,C);
    }}},
  kickbackm:{b:(ctx,f,C,ex)=>{
    padBar(ctx,[f.sh[0]+2.6,f.sh[1]-1.0],[f.sh[0]+2.6,f.hip[1]+1.0],4.0,C);
    metalRect(ctx,f.sh[0]+4.0,6,1.8,G-6,0.4,C);
    metalRect(ctx,f.hip[0]-8,G-1.4,20,1.6,0.6,C);},
    f:(ctx,f,C,ex)=>{
    const k=f.legN.j;padRect(ctx,k[0]-1.0,k[1]-3.4,4.6,2.6,0.9,C);}},
  backextm:{b:(ctx,f,C,ex)=>{
    padRect(ctx,f.hip[0]-2.6,f.hip[1]+1.6,6.4,3.2,1.1,C);
    metalRect(ctx,f.hip[0]-1.0,f.hip[1]+4.6,2.2,G-(f.hip[1]+4.6),0.5,C);
    metalRect(ctx,f.hip[0]-8,G-1.4,20,1.6,0.6,C);
    const ak=f.legN.e;drawRoller(ctx,[ak[0]-2.0,ak[1]-1.4],C,1.6);drawRoller(ctx,[ak[0]-2.0,ak[1]+2.0],C,1.6);}},
  glutemach:{b:(ctx,f,C,ex)=>{
    padBar(ctx,[f.sh[0]-1.4,f.sh[1]-1.2],[f.sh[0]-1.4,f.sh[1]+4.0],4.2,C);
    metalRect(ctx,f.hip[0]-10,G-1.4,24,1.6,0.6,C);}},
  /* ===== cables y poleas ===== */
  cable:{b:(ctx,f,C,ex)=>{
    const cx=gp(ex,'cx',9),cy=gp(ex,'cy',14),h=gp(ex,'h',1);
    if(h)stackTower(ctx,cx,gp(ex,'sy',30),G-1.0,C);
    if(gp(ex,'post',1))metalRect(ctx,cx-3.4,gp(ex,'ty',10),1.6,G-gp(ex,'ty',10),0.3,C);
    pulley(ctx,[cx,cy],C);},
    f:(ctx,f,C,ex)=>{
    const cx=gp(ex,'cx',9),cy=gp(ex,'cy',14);
    const w=nearWrist(f);
    cableLine(ctx,[cx,cy],[w[0]+gp(ex,'hx',0),w[1]+gp(ex,'hy',0)],C);
    if(gp(ex,'grip','bar')==='bar'){
      metalBar(ctx,[w[0]-0.6,w[1]-2.6],[w[0]-0.6,w[1]+2.6],0.8,C);
    }else if(gp(ex,'grip','bar')==='rope'){
      cableLine(ctx,[w[0],w[1]],[w[0]+1.0,w[1]+2.8],C);
      cableLine(ctx,[w[0],w[1]],[w[0]-0.6,w[1]+2.8],C);
    }
    drawFist(ctx,w,C);if(f.armF)drawFist(ctx,f.armF.e,C);}},
  pulldown:{b:(ctx,f,C,ex)=>{
    const cx=gp(ex,'cx',30),cy=gp(ex,'cy',9);
    metalRect(ctx,gp(ex,'px',12)-1.0,cy-1.5,2.0,G-cy,0.3,C);
    metalBar(ctx,[gp(ex,'px',12),cy-1.0],[cx,cy-1.0],0.9,C);
    stackTower(ctx,gp(ex,'px',12)+0.2,28,G-1.0,C);
    pulley(ctx,[cx,cy],C);},
    f:(ctx,f,C,ex)=>{
    const cx=gp(ex,'cx',30),cy=gp(ex,'cy',9),w=nearWrist(f);
    cableLine(ctx,[cx,cy],[w[0],w[1]-0.4],C);
    const bw=gp(ex,'bw',4.6);
    metalBar(ctx,[w[0]-bw,w[1]-0.4],[w[0]+bw,w[1]-0.4],0.85,C);
    drawFist(ctx,w,C);}},
  pullbar:{b:(ctx,f,C,ex)=>{
    const w=nearWrist(f),y=gp(ex,'y',w[1]),hw=gp(ex,'hw',11);
    const h=gp(ex,'floor',0)?(G-y):10;
    metalBar(ctx,[w[0]-hw,y],[w[0]+hw,y],1.0,C);
    metalRect(ctx,w[0]-hw-1.5,y,1.6,h,0.3,C);
    metalRect(ctx,w[0]+hw,y,1.6,h,0.3,C);
    if(gp(ex,'floor',0)){
      metalRect(ctx,w[0]-hw-3.0,G-1.4,4.6,1.6,0.5,C);
      metalRect(ctx,w[0]+hw-1.5,G-1.4,4.6,1.6,0.5,C);
    }},
    f:(ctx,f,C,ex)=>{drawFist(ctx,nearWrist(f),C);if(f.armF)drawFist(ctx,f.armF.e,C);}},
  dipbars:{b:(ctx,f,C,ex)=>{
    const w=nearWrist(f);
    metalBar(ctx,[w[0]-5.5,w[1]+0.3],[w[0]+5.0,w[1]+0.3],1.0,C);
    metalRect(ctx,w[0]-6.6,w[1]+0.3,1.6,G-w[1]-0.3,0.3,C);
    metalRect(ctx,w[0]-8.6,G-1.4,20,1.6,0.5,C);},
    f:(ctx,f,C)=>{drawFist(ctx,nearWrist(f),C);}},
  machinepress:{b:(ctx,f,C,ex)=>{
    padRect(ctx,f.hip[0]-6.0,f.hip[1]+2.0,10.5,3.4,1.2,C);
    padBar(ctx,[f.hip[0]-2.2,f.hip[1]+0.4],[f.sh[0]-2.4,f.sh[1]+0.6],3.8,C);
    metalRect(ctx,f.hip[0]-2.8,f.hip[1]+5.2,2.4,G-(f.hip[1]+5.2),0.5,C);
    metalRect(ctx,f.hip[0]-8,G-1.4,18,1.6,0.6,C);
    stackTower(ctx,f.hip[0]-7.6,gp(ex,'sy',30),G-1.6,C);},
    f:(ctx,f,C,ex)=>{
    const w=nearWrist(f);
    metalBar(ctx,[w[0]+0.2,w[1]-2.4],[w[0]+0.2,w[1]+2.4],1.0,C);
    metalBar(ctx,[w[0]+0.2,w[1]],[w[0]+4.6,w[1]+gp(ex,'ay',3.0)],0.9,C);
    drawFist(ctx,w,C);}},
  machinerow:{b:(ctx,f,C,ex)=>{
    padRect(ctx,f.hip[0]-6.0,f.hip[1]+2.0,10.5,3.4,1.2,C);
    padBar(ctx,[f.sh[0]+2.8,f.sh[1]-0.6],[f.sh[0]+2.8,f.hip[1]+1.0],3.8,C);
    metalRect(ctx,f.hip[0]-2.8,f.hip[1]+5.2,2.4,G-(f.hip[1]+5.2),0.5,C);
    metalRect(ctx,f.hip[0]-8,G-1.4,22,1.6,0.6,C);
    stackTower(ctx,f.hip[0]+12.5,gp(ex,'sy',28),G-1.6,C);},
    f:(ctx,f,C,ex)=>{
    const w=nearWrist(f);
    metalBar(ctx,[w[0],w[1]],[w[0]+9.5,w[1]],0.8,C);
    metalBar(ctx,[w[0]-0.4,w[1]-2.2],[w[0]-0.4,w[1]+2.2],0.9,C);
    drawFist(ctx,w,C);}},
  pecdeckm:{b:(ctx,f,C,ex)=>{
    padRect(ctx,f.hip[0]-5.6,f.hip[1]+2.0,11.2,3.4,1.2,C);
    padBar(ctx,[f.hip[0],f.hip[1]+0.6],[f.sh[0],f.sh[1]+0.8],4.0,C);
    metalRect(ctx,f.hip[0]-1.2,f.hip[1]+5.2,2.4,G-(f.hip[1]+5.2),0.5,C);
    metalRect(ctx,f.hip[0]-9,G-1.4,19,1.6,0.6,C);},
    f:(ctx,f,C,ex)=>{
    const a=f.armN.e,b=f.armF.e;
    padRect(ctx,a[0]-0.4,a[1]-3.2,2.6,6.4,1.0,C);
    padRect(ctx,b[0]-2.2,b[1]-3.2,2.6,6.4,1.0,C);
    metalBar(ctx,[a[0]+0.9,a[1]-3.2],[a[0]+0.9,f.sh[1]-8],0.9,C);
    metalBar(ctx,[b[0]-0.9,b[1]-3.2],[b[0]-0.9,f.sh[1]-8],0.9,C);
    drawFist(ctx,a,C);drawFist(ctx,b,C);}},
  cable2:{b:(ctx,f,C,ex)=>{
    const y=gp(ex,'cy',12),x0=gp(ex,'x0',7),x1=gp(ex,'x1',57);
    metalRect(ctx,x0-1.0,y-2,2.0,G-y+2,0.3,C);
    metalRect(ctx,x1-1.0,y-2,2.0,G-y+2,0.3,C);
    pulley(ctx,[x0+0.1,y],C);pulley(ctx,[x1-0.1,y],C);},
    f:(ctx,f,C,ex)=>{
    const y=gp(ex,'cy',12),x0=gp(ex,'x0',7),x1=gp(ex,'x1',57);
    const a=f.armN.e,b=f.armF.e;
    cableLine(ctx,[x1,y],[a[0],a[1]],C);cableLine(ctx,[x0,y],[b[0],b[1]],C);
    drawFist(ctx,a,C);drawFist(ctx,b,C);}},
  band:{f:(ctx,f,C,ex)=>{
    const a=f.armN.e,b=f.armF.e;
    ctx.strokeStyle=C.bandC;ctx.lineWidth=0.9;ctx.lineCap="round";
    ctx.beginPath();ctx.moveTo(a[0],a[1]);ctx.quadraticCurveTo((a[0]+b[0])/2,(a[1]+b[1])/2+gp(ex,'sag',1.2),b[0],b[1]);ctx.stroke();
    drawFist(ctx,a,C);drawFist(ctx,b,C);}},
  wheel:{f:(ctx,f,C)=>{
    const w=nearWrist(f);
    ctx.beginPath();ctx.arc(w[0],w[1]+1.4,2.4,0,7);
    const g=ctx.createLinearGradient(w[0],w[1]-1,w[0],w[1]+3.8);
    g.addColorStop(0,C.plate[0]);g.addColorStop(1,C.plate[1]);
    ctx.fillStyle=g;ctx.fill();ctx.strokeStyle=C.plateRim;ctx.lineWidth=0.35;ctx.stroke();
    metalBar(ctx,[w[0]-2.4,w[1]+1.4],[w[0]+2.4,w[1]+1.4],0.7,C);
    drawFist(ctx,w,C);}},
  sled:{b:(ctx,f,C,ex)=>{
    const w=nearWrist(f);
    metalRect(ctx,w[0]+1.0,w[1]-1.0,1.8,G-w[1]+1.0,0.4,C);
    metalRect(ctx,w[0]-1.5,G-2.2,10,2.4,0.5,C);
    drawPlate(ctx,[w[0]+2.0,G-8.5],3.4,C);}},
  deltpads:{f:(ctx,f,C,ex)=>{
    const a=f.armN.j,b=f.armF.j;
    padRect(ctx,a[0]-0.6,a[1]-2.4,3.2,5.0,1.0,C);
    padRect(ctx,b[0]-2.6,b[1]-2.4,3.2,5.0,1.0,C);
    metalBar(ctx,[a[0]+1.0,a[1]-2.4],[a[0]+1.0,gp(ex,'ty',8)],1.0,C);
    metalBar(ctx,[b[0]-1.0,b[1]-2.4],[b[0]-1.0,gp(ex,'ty',8)],1.0,C);
    drawFist(ctx,f.armN.e,C);drawFist(ctx,f.armF.e,C);}},
  dbmid:{f:(ctx,f,C,ex)=>{
    const a=nearWrist(f),b=f.armF?f.armF.e:a,c=mid(a,b);
    dumbbell(ctx,c,C,true,gp(ex,'r',2.0),2.8);
    drawFist(ctx,a,C);drawFist(ctx,b,C);}},
  kneeband:{f:(ctx,f,C,ex)=>{
    const a=f.legN.j,b=f.legF.j;
    ctx.strokeStyle=C.bandC;ctx.lineWidth=1.4;ctx.lineCap="round";
    ctx.beginPath();ctx.moveTo(a[0]-1.6,a[1]);ctx.quadraticCurveTo(mid(a,b)[0],mid(a,b)[1]+1.0,b[0]+1.6,b[1]);ctx.stroke();}},
  beltw:{f:(ctx,f,C,ex)=>{
    const h=f.hip,y=gp(ex,'wy',G-4.2);
    padBar(ctx,[h[0]-2.4,h[1]+0.4],[h[0]+2.4,h[1]+0.4],1.6,C);
    cableLine(ctx,[h[0]+0.4,h[1]+1.2],[h[0]+0.4,y-3.0],C);
    drawPlate(ctx,[h[0]+0.4,y],3.0,C);}},
  ankhold:{f:(ctx,f,C,ex)=>{
    const a=f.legN.e;
    drawRoller(ctx,[a[0]-0.4,a[1]-2.2],C,1.7);
    metalRect(ctx,a[0]-3.0,a[1]+1.0,7.0,2.0,0.5,C);}},
  bbfront:{f:(ctx,f,C,ex)=>{
    const w=nearWrist(f),w2=f.armF?f.armF.e:w;
    const y=(w[1]+w2[1])/2,cx=(w[0]+w2[0])/2;
    metalBar(ctx,[cx-13,y],[cx+13,y],1.0,C);
    drawPlate(ctx,[cx-12.6,y],gp(ex,'r',3.9),C);drawPlate(ctx,[cx+12.6,y],gp(ex,'r',3.9),C);
    drawFist(ctx,w,C);drawFist(ctx,w2,C);}},
  dbfront:{f:(ctx,f,C,ex)=>{
    const v=gp(ex,'vert',1)?true:false;
    if(f.armF)dumbbell(ctx,f.armF.e,C,v,gp(ex,'r',1.75));
    dumbbell(ctx,nearWrist(f),C,v,gp(ex,'r',1.75));}},
  armpad:{f:(ctx,f,C,ex)=>{
    const w=nearWrist(f),el=f.armN.j;
    padRect(ctx,w[0]-0.6,w[1]-1.2,2.8,Math.max(3,el[1]-w[1]+3.0),1.0,C);
    metalBar(ctx,[w[0]+0.8,w[1]-1.2],[w[0]+0.8,gp(ex,'ty',10)],1.0,C);
    drawFist(ctx,w,C);}},
  backplate:{f:(ctx,f,C,ex)=>{
    const {n}=torsoAxis(f);
    const c=add(mid(f.hip,f.sh),mul(n,-3.4));
    ctx.save();ctx.translate(c[0],c[1]);ctx.rotate(gp(ex,'rot',0.5));
    metalRect(ctx,-3.4,-1.1,6.8,2.2,0.5,C);ctx.restore();}},
  assist:{b:(ctx,f,C,ex)=>{
    const k=f.legN.j;
    padRect(ctx,k[0]-3.6,k[1]+0.6,8.0,2.6,1.0,C);
    metalRect(ctx,k[0]-1.0,k[1]+3.2,2.0,G-(k[1]+3.2),0.4,C);}},
  thighpad:{f:(ctx,f,C,ex)=>{
    const h=f.hip,k=f.legN.j;
    padRect(ctx,h[0]+3.2,h[1]-3.2,Math.max(3,k[0]-h[0]-1.4),2.6,0.9,C);
    metalBar(ctx,[k[0]-1.4,h[1]-3.2],[k[0]-1.4,h[1]-7.4],0.9,C);}},
  benchbox:{b:(ctx,f,C,ex)=>{
    const by=gp(ex,'by',44),x0=gp(ex,'bx',14),w=gp(ex,'bw',26);
    padRect(ctx,x0,by,w,3.2,1.2,C);
    metalRect(ctx,x0+1.2,by+3.2,1.6,G-by-3.2,0.3,C);
    metalRect(ctx,x0+w-2.8,by+3.2,1.6,G-by-3.2,0.3,C);
    metalRect(ctx,x0-0.6,G-1.4,5.2,1.6,0.5,C);
    metalRect(ctx,x0+w-4.6,G-1.4,5.2,1.6,0.5,C);}},
  footplate:{b:(ctx,f,C,ex)=>{
    const a=f.legN.e;
    metalRect(ctx,a[0]+1.6,a[1]-4.0,2.2,9.0,0.4,C);}},
  cablerowm:{b:(ctx,f,C,ex)=>{
    padRect(ctx,f.hip[0]-4.6,f.hip[1]+2.0,9.4,2.8,1.0,C);
    metalRect(ctx,f.hip[0]-8,G-1.6,gp(ex,'rw',44),1.8,0.5,C);
    const cx=gp(ex,'cx',52),cy=gp(ex,'cy',46);
    metalRect(ctx,cx+1.0,cy-6,2.0,G-cy+6,0.3,C);
    pulley(ctx,[cx,cy],C);},
    f:(ctx,f,C,ex)=>{
    const cx=gp(ex,'cx',52),cy=gp(ex,'cy',46),w=nearWrist(f);
    cableLine(ctx,[cx,cy],[w[0],w[1]],C);
    metalBar(ctx,[w[0]-0.5,w[1]-1.9],[w[0]-0.5,w[1]+1.9],0.9,C);
    drawFist(ctx,w,C);}},
  rackposts:{b:(ctx,f,C,ex)=>{
    const w=nearWrist(f);
    metalRect(ctx,w[0]-8.4,w[1]-2,1.8,G-w[1]+2,0.3,C);
    metalRect(ctx,w[0]+6.6,w[1]-2,1.8,G-w[1]+2,0.3,C);}},
  highbench:{b:(ctx,f,C,ex)=>{
    const by=gp(ex,'by',41),x0=gp(ex,'bx',12),w=gp(ex,'bw',30);
    padRect(ctx,x0,by,w,3.4,1.2,C);
    metalRect(ctx,x0+2,by+3.4,1.8,G-by-3.4,0.3,C);
    metalRect(ctx,x0+w-3.8,by+3.4,1.8,G-by-3.4,0.3,C);}},
  machinelever:{f:(ctx,f,C,ex)=>{
    const w=nearWrist(f),pv=[gp(ex,'px',26),gp(ex,'py',12)];
    metalBar(ctx,pv,[w[0],w[1]],1.1,C);
    ctx.beginPath();ctx.arc(pv[0],pv[1],1.3,0,7);ctx.fillStyle=C.metal;ctx.fill();
    ctx.strokeStyle=C.metalD;ctx.lineWidth=0.26;ctx.stroke();
    metalBar(ctx,[w[0]-0.4,w[1]-2.2],[w[0]-0.4,w[1]+2.2],0.9,C);
    drawFist(ctx,w,C);}},
  ropeatt:{f:(ctx,f,C,ex)=>{
    const w=nearWrist(f);
    cableLine(ctx,[w[0],w[1]-0.2],[w[0]+0.9,w[1]+3.0],C);
    cableLine(ctx,[w[0],w[1]-0.2],[w[0]-0.7,w[1]+3.0],C);
    drawFist(ctx,w,C);}}
};
function drawGear(ctx,ex,f,C,layer){
  const list=Array.isArray(ex.gear)?ex.gear:(ex.gear?[ex.gear]:[]);
  for(const g of list){const E=GEARS[g];if(E&&E[layer])E[layer](ctx,f,C,ex);}
}
