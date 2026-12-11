# -*- coding: utf-8 -*-
from forja_core import E

def build():
    STAND = dict(hpN=2, snN=2, hpF=-2, snF=-2)
    SEAT = dict(hpN=88, snN=4, hpF=84, snF=10)
    FLAT = dict(px=38, py=40, to=-90, hpN=70, snN=-12, hpF=64, snF=-16)

    # ================= BICEPS =================
    E("bbcurl", "Curl con barra", "Biceps", ["bi"], ["forearm"],
      gear=["plate"], gp=dict(r=3.0),
      pose=dict(STAND, px=30, py=32, to=-2, hd=2, shN=8, faN=130,
                shF=12, faF=134),
      shadow=(31, 10))

    E("ezcurl", "Curl con barra Z", "Biceps", ["bi"], ["forearm"],
      gear=["plate"], gp=dict(r=2.6),
      pose=dict(STAND, px=30, py=32, to=-2, hd=2, shN=8, faN=125,
                shF=12, faF=129),
      shadow=(31, 10))

    E("curl21s", "Curl 21", "Biceps", ["bi"], ["forearm"],
      gear=["plate"], gp=dict(r=2.8),
      pose=dict(STAND, px=30, py=32, to=-2, hd=2, shN=8, faN=98,
                shF=12, faF=102),
      shadow=(31, 10))

    E("reversecurl", "Curl inverso", "Biceps", ["forearm", "bi"], [],
      gear=["plate"], gp=dict(r=2.8),
      pose=dict(STAND, px=30, py=32, to=-2, hd=2, shN=8, faN=120,
                shF=12, faF=124),
      shadow=(31, 10))

    E("dragcurl", "Curl drag", "Biceps", ["bi"], ["forearm"],
      gear=["plate"], gp=dict(r=2.8),
      pose=dict(STAND, px=30, py=32, to=-2, hd=2, shN=-25, faN=115,
                shF=-21, faF=119),
      shadow=(31, 10))

    E("dbcurl", "Curl con mancuernas", "Biceps", ["bi"], ["forearm"],
      gear=["db2"], gp=dict(vert=0),
      pose=dict(STAND, px=30, py=32, to=-2, hd=2, shN=8, faN=130,
                shF=12, faF=134),
      shadow=(31, 10))

    E("hammer", "Curl martillo", "Biceps", ["bi", "forearm"], [],
      gear=["db2"], gp=dict(vert=1),
      pose=dict(STAND, px=30, py=32, to=-2, hd=2, shN=8, faN=125,
                shF=12, faF=129),
      shadow=(31, 10))

    E("zottman", "Curl Zottman", "Biceps", ["bi", "forearm"], [],
      gear=["db2"], gp=dict(vert=1),
      pose=dict(STAND, px=30, py=32, to=-2, hd=2, shN=8, faN=140,
                shF=12, faF=144),
      shadow=(31, 10))

    E("inclinecurl", "Curl inclinado", "Biceps", ["bi"], ["forearm"],
      gear=["benchflat", "db2"], gp=dict(off=4.4, back=2.0, fwd=3.0, vert=0),
      pose=dict(px=30, py=42, to=-30, hd=6, shN=-8, faN=60, shF=-4, faF=64,
                hpN=74, snN=-20, hpF=70, snF=-24),
      shadow=(34, 13))

    E("preacher", "Curl predicador", "Biceps", ["bi"], ["forearm"],
      gear=["preacher", "plate"], gp=dict(r=2.8),
      pose=dict(SEAT, px=27, py=43.5, to=-6, hd=6, shN=60, faN=140,
                shF=64, faF=144),
      shadow=(33, 13))

    E("spidercurl", "Curl arana", "Biceps", ["bi"], ["forearm"],
      foot="free", footF="free", gear=["highbench", "db2"],
      gp=dict(by=39, bx=13, bw=35, vert=0),
      pose=dict(px=30, py=34, to=100, hd=-14, shN=0, faN=60, shF=4, faF=64,
                hpN=-88, snN=-88, hpF=-92, snF=-92),
      shadow=(30, 14))

    E("concentration", "Curl concentrado", "Biceps", ["bi"], ["forearm"],
      gear=["benchbox", "db"], gp=dict(by=46, bx=16, bw=20, vert=1),
      pose=dict(SEAT, px=26, py=43.5, to=30, hd=-16, shN=10, faN=120,
                shF=14, faF=124),
      shadow=(31, 12))

    E("cablecurl", "Curl en polea", "Biceps", ["bi"], ["forearm"],
      gear=["cable"], gp=dict(cx=54, cy=52, h=0, ty=20, grip="bar"),
      pose=dict(STAND, px=28, py=32, to=-2, hd=2, shN=8, faN=125,
                shF=12, faF=129),
      shadow=(29, 10))

    E("cablehammer", "Curl martillo en polea", "Biceps", ["bi", "forearm"], [],
      gear=["cable"], gp=dict(cx=54, cy=52, h=0, ty=20, grip="rope"),
      pose=dict(STAND, px=28, py=32, to=-2, hd=2, shN=8, faN=118,
                shF=12, faF=122),
      shadow=(29, 10))

    E("bayesiancurl", "Curl bayesiano", "Biceps", ["bi"], ["forearm"],
      gear=["cable"], gp=dict(cx=7, cy=30, h=0, ty=14, grip="none"),
      pose=dict(STAND, px=30, py=32, to=-2, hd=2, shN=-30, faN=110,
                shF=-26, faF=114),
      shadow=(31, 10))

    E("machinecurl", "Curl en maquina", "Biceps", ["bi"], ["forearm"],
      gear=["preacher", "machinelever"], gp=dict(px=44, py=40),
      pose=dict(SEAT, px=27, py=43.5, to=-6, hd=6, shN=60, faN=135,
                shF=64, faF=139),
      shadow=(33, 13))

    # ================= TRICEPS =================
    E("skull", "Press frances", "Triceps", ["tri"], [],
      gear=["benchflat", "plate"], gp=dict(off=4.4, back=2.6, fwd=5.0, r=2.6),
      pose=dict(FLAT, wrN=(17, 33), ebN=180, wrF=(17.8, 33.8), ebF=180),
      shadow=(30, 13))

    E("dbskull", "Press frances con mancuernas", "Triceps", ["tri"], [],
      gear=["benchflat", "db2"], gp=dict(off=4.4, back=2.6, fwd=5.0, vert=0),
      pose=dict(FLAT, wrN=(17.5, 32.5), ebN=180, wrF=(18.4, 33.6), ebF=180),
      shadow=(30, 13))

    E("jmpress", "JM Press", "Triceps", ["tri"], ["chest"],
      gear=["benchflat", "plate"], gp=dict(off=4.4, back=2.6, fwd=5.0, r=2.8),
      pose=dict(FLAT, wrN=(20, 31), ebN=150, wrF=(20.8, 32.0), ebF=150),
      shadow=(30, 13))

    E("tatepress", "Tate press", "Triceps", ["tri"], [],
      gear=["benchflat", "db2"], gp=dict(off=4.4, back=2.6, fwd=5.0, vert=1),
      pose=dict(FLAT, wrN=(23, 32), ebN=140, wrF=(21.8, 33.0), ebF=140),
      shadow=(30, 13))

    E("closegrip", "Press cerrado", "Triceps", ["tri"], ["chest"],
      gear=["benchflat", "plate"], gp=dict(off=4.4, back=2.6, fwd=5.0, r=3.1),
      pose=dict(FLAT, wrN=(23, 27), ebN=60, wrF=(22.0, 28.2), ebF=60),
      shadow=(30, 13))

    E("pushdown", "Extension en polea", "Triceps", ["tri"], [],
      gear=["cable"], gp=dict(cx=38, cy=8, h=1, sy=26, post=0, grip="bar"),
      pose=dict(STAND, px=30, py=32, to=-2, hd=2, shN=8, faN=20,
                shF=12, faF=24),
      shadow=(31, 10))

    E("ropepushdown", "Extension con cuerda", "Triceps", ["tri"], [],
      gear=["cable"], gp=dict(cx=38, cy=8, h=1, sy=26, post=0, grip="rope"),
      pose=dict(STAND, px=30, py=32, to=-2, hd=2, shN=8, faN=25,
                shF=12, faF=29),
      shadow=(31, 10))

    E("onearmpushdown", "Extension a una mano", "Triceps", ["tri"], [],
      gear=["cable"], gp=dict(cx=38, cy=8, h=1, sy=26, post=0, grip="none"),
      pose=dict(STAND, px=30, py=32, to=-2, hd=2, shN=8, faN=22),
      shadow=(31, 10))

    E("overheadtri", "Extension sobre la cabeza", "Triceps", ["tri"], [],
      gear=["cable"], gp=dict(cx=8, cy=34, h=1, sy=40, ty=18, grip="rope"),
      pose=dict(px=30, py=34, to=-2, hd=4, akN=(32, 53.8), kbN=90,
                akF=(30.6, 54.2), kbF=90, shN=175, faN=250, shF=179, faF=254),
      shadow=(31, 10))

    E("overheaddb", "Extension con mancuerna", "Triceps", ["tri"], [],
      gear=["db"], gp=dict(vert=0),
      pose=dict(px=30, py=34, to=-2, hd=4, akN=(32, 53.8), kbN=90,
                akF=(30.6, 54.2), kbF=90, shN=175, faN=250, shF=179, faF=254),
      shadow=(31, 10))

    E("kickbacktri", "Patada de triceps", "Triceps", ["tri"], [],
      gear=["db"], gp=dict(vert=0),
      pose=dict(px=26, py=34, to=55, hd=-24, akN=(28, 53.8), kbN=90,
                akF=(26.6, 54.2), kbF=90, shN=-125, faN=-115),
      shadow=(28, 12))

    E("benchdip", "Fondos en banco", "Triceps", ["tri"], ["delt", "chest"],
      gear=["benchbox", "fists"], gp=dict(by=46, bx=14, bw=16),
      pose=dict(px=32, py=44, to=-14, hd=6, akN=(50, 53.8), kbN=90,
                akF=(48.6, 54.2), kbF=90, wrN=(25.4, 45), ebN=-60, hnN=0,
                wrF=(24.8, 44.8), ebF=-60, hnF=0),
      shadow=(40, 14))

    E("machinedip", "Fondos en maquina", "Triceps", ["tri"], ["chest", "delt"],
      foot="free", footF="free", gear=["dipbars"], shadow=None,
      pose=dict(px=30, py=34, to=12, hd=-6, wrN=(35, 30), ebN=-90,
                wrF=(33.8, 30.8), ebF=-90, hpN=-25, snN=-55, hpF=-30, snF=-60))

    E("diamondpushup", "Flexion diamante", "Triceps", ["tri"], ["chest"],
      foot="tiptoe", floorN=57, floorF=57, gear=["fists"],
      pose=dict(px=32.1, py=45.7, to=-63, hd=30, wrN=(19.5, 55), ebN=90, hnN=0,
                wrF=(19.0, 54.7), ebF=90, hnF=0,
                hpN=63, snN=66, hpF=59, snF=68),
      shadow=(34, 14))
