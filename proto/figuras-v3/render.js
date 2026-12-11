/* =========== FORJA — paleta y render =========== */
function palette(dark,ctx){
  const bodyG=c=>{
    const g=c.createLinearGradient(12,6,46,60);
    if(dark){g.addColorStop(0,"#E6EBF2");g.addColorStop(1,"#A9B4C3");}
    else{g.addColorStop(0,"#E8EDF3");g.addColorStop(1,"#B3BECC");}
    return g;
  };
  const farG=c=>{
    const g=c.createLinearGradient(12,6,46,60);
    if(dark){g.addColorStop(0,"#9AA5B4");g.addColorStop(1,"#6E7887");}
    else{g.addColorStop(0,"#AFB9C7");g.addColorStop(1,"#8B95A3");}
    return g;
  };
  return dark?{
    bodyG,farG,body:"#D5DCE5",outline:"rgba(8,12,20,0.45)",outlineFar:"rgba(8,12,20,0.55)",
    gPiece:["#F0F4F8","#B9C3D0"],pieceEdge:"rgba(30,40,56,0.4)",
    prim:["#F6604A","#A81D0C"],primLo:["#F5744F","#B83418"],primHi:["#FF3A12","#8A1200"],primEdge:"rgba(110,18,6,0.55)",
    sec:["#F5A38F","#CE5F49"],secEdge:"rgba(150,52,32,0.45)",
    cut:"rgba(24,32,46,0.62)",cutHi:"rgba(255,255,255,0.4)",
    plate:["#565E6A","#3A414C"],plateRim:"#6C7482",collar:"#98A1AC",barTip:"#78818D",fist:"#DEE4EC",barMetal:"#8A93A0",
    roller:"#7A828F",rollerE:"#3A414C",pad:"#4A515C",padE:"rgba(6,9,14,0.6)",
    metal:"#79828F",metalL:"#9AA3AF",metalD:"#565E6A",cable:"#A7B0BC",bandC:"#7E8B9C",
    shadow:"rgba(0,0,0,0.42)",grid:"rgba(170,190,230,0.08)"
  }:{
    bodyG,farG,body:"#DFE5EC",outline:"rgba(38,48,64,0.5)",outlineFar:"rgba(38,48,64,0.55)",
    gPiece:["#F3F6FA","#C0C9D5"],pieceEdge:"rgba(52,64,84,0.38)",
    prim:["#F55B43","#B32411"],primLo:["#F47B54","#C24220"],primHi:["#EE2E08","#7A0A00"],primEdge:"rgba(130,24,10,0.5)",
    sec:["#F5A896","#D2604A"],secEdge:"rgba(165,60,38,0.42)",
    cut:"rgba(48,60,80,0.55)",cutHi:"rgba(255,255,255,0.55)",
    plate:["#D6DCE4","#AEB7C2"],plateRim:"#8E97A3",collar:"#828B98",barTip:"#6F7885",fist:"#E8EDF3",barMetal:"#8E97A3",
    roller:"#B7C0CB",rollerE:"#8E97A3",pad:"#565E6A",padE:"rgba(30,38,50,0.55)",
    metal:"#AEB7C2",metalL:"#CDD4DD",metalD:"#8E97A3",cable:"#7E8794",bandC:"#98A2AE",
    shadow:"rgba(18,22,30,0.20)",grid:"rgba(100,116,145,0.11)"
  };
}
function renderFrame(ctx,size,ex,dark,zona,showGrid,which){
  ctx.save();
  ctx.clearRect(0,0,size,size);
  const s=size/64;ctx.scale(s,s);
  const C=palette(dark,ctx);
  C.prim=mixPair(C.primLo,C.primHi,0.82);
  if(showGrid!==false){
    ctx.strokeStyle=C.grid;ctx.lineWidth=0.18;
    for(let g=8;g<64;g+=8){
      ctx.beginPath();ctx.moveTo(g,0);ctx.lineTo(g,64);ctx.stroke();
      ctx.beginPath();ctx.moveTo(0,g);ctx.lineTo(64,g);ctx.stroke();
    }
  }
  ctx.strokeStyle=C.grid;ctx.lineWidth=0.4;
  ctx.beginPath();ctx.moveTo(4,G);ctx.lineTo(60,G);ctx.stroke();
  if(ex.shadow){
    const sc=ex.shadow;
    const gr=ctx.createRadialGradient(sc[0],G+0.4,0,sc[0],G+0.4,sc[1]);
    gr.addColorStop(0,C.shadow);gr.addColorStop(1,"rgba(0,0,0,0)");
    ctx.save();ctx.translate(sc[0],G+0.6);ctx.scale(1,0.16);ctx.translate(-sc[0],-(G+0.6));
    ctx.beginPath();ctx.arc(sc[0],G+0.6,sc[1],0,7);ctx.fillStyle=gr;ctx.fill();ctx.restore();
  }
  const front=ex.view==='front';
  const f=solve(which?(ex.poseB||ex.pose):ex.pose,front);
  drawGear(ctx,ex,f,C,'b');
  if(front)drawFigFront(ctx,ex,C,zona,f);else drawFigSide(ctx,ex,C,zona,f);
  drawGear(ctx,ex,f,C,'f');
  ctx.restore();
}
