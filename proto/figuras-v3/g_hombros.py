# -*- coding: utf-8 -*-
from forja_core import E

def build():
    STAND = dict(hpN=2, snN=2, hpF=-2, snF=-2)
    FSTAND = dict(hpN=4, snN=4, hpF=-4, snF=-4)
    SEAT = dict(hpN=88, snN=4, hpF=84, snF=10)

    E("ohp", "Press militar", "Hombros", ["delt"], ["tri", "traps", "abs"],
      gear=["plate"], gp=dict(r=3.2, dy=0.0),
      pose=dict(STAND, px=30, py=32, to=-4, hd=4, shN=62, faN=198,
                shF=66, faF=202),
      shadow=(31, 10))

    E("pushpress", "Push press", "Hombros", ["delt"], ["tri", "quads"],
      gear=["plate"], gp=dict(r=3.2),
      pose=dict(px=30, py=34, to=-4, hd=4, akN=(32, 53.8), kbN=90,
                akF=(30.6, 54.2), kbF=90, shN=64, faN=200, shF=68, faF=204),
      shadow=(31, 10))

    E("smithpress", "Press de hombro en Smith", "Hombros", ["delt"], ["tri"],
      gear=["smith", "plate"], gp=dict(x0=24, x1=44, r=3.2),
      pose=dict(STAND, px=30, py=32, to=-2, hd=4, shN=62, faN=198,
                shF=66, faF=202),
      shadow=(31, 10))

    E("seateddb", "Press de hombro con mancuernas", "Hombros", ["delt"], ["tri"],
      gear=["benchback", "db2"], gp=dict(vert=0, sw=10.0),
      pose=dict(SEAT, px=26, py=43.5, to=-4, hd=4, shN=130, faN=185,
                shF=134, faF=189),
      shadow=(32, 14))

    E("arnold", "Press Arnold", "Hombros", ["delt"], ["tri"],
      gear=["benchback", "db2"], gp=dict(vert=1, sw=10.0),
      pose=dict(SEAT, px=26, py=43.5, to=-4, hd=4, shN=115, faN=165,
                shF=119, faF=169),
      shadow=(32, 14))

    E("machinesp", "Press de hombro en maquina", "Hombros", ["delt"], ["tri"],
      gear=["machinepress"], gp=dict(ay=-3.0, sy=30),
      pose=dict(SEAT, px=26, py=43.5, to=-4, hd=4, wrN=(32, 14), ebN=40,
                wrF=(31.2, 15.2), ebF=40),
      shadow=(32, 14))

    E("landminepress", "Press landmine", "Hombros", ["delt"], ["tri", "abs"],
      gear=["landmine"], gp=dict(ax=50),
      pose=dict(STAND, px=28, py=32, to=-6, hd=6, wrN=(38, 14), ebN=0,
                shF=8, faF=10),
      shadow=(29, 10))

    E("lateral", "Elevaciones laterales", "Hombros", ["delt"], ["traps"],
      view="front", gear=["db2"], gp=dict(vert=0),
      pose=dict(FSTAND, px=32, py=32, to=0, hd=0, shN=95, faN=100,
                shF=-95, faF=-100),
      shadow=(32, 11))

    E("cablelateral", "Elevacion lateral en polea", "Hombros", ["delt"], [],
      view="front", gear=["cable"], gp=dict(cx=57, cy=52, h=0, ty=16),
      pose=dict(FSTAND, px=30, py=32, to=0, hd=0, shN=95, faN=100,
                shF=-6, faF=-8),
      shadow=(30, 11))

    E("lateralmachine", "Elevacion lateral en maquina", "Hombros", ["delt"], [],
      view="front", gear=["deltpads"], gp=dict(ty=7),
      pose=dict(FSTAND, px=32, py=32, to=0, hd=0, shN=70, faN=120,
                shF=-70, faF=-120),
      shadow=(32, 11))

    E("frontraise", "Elevacion frontal", "Hombros", ["delt"], ["chest"],
      gear=["db2"], gp=dict(vert=1),
      pose=dict(STAND, px=28, py=32, to=-2, hd=2, shN=90, faN=90,
                shF=94, faF=94),
      shadow=(29, 10))

    E("platefrontraise", "Elevacion frontal con disco", "Hombros", ["delt"], ["chest"],
      gear=["plateheld"], gp=dict(dx=1.6, ry=3.6),
      pose=dict(STAND, px=28, py=32, to=-2, hd=2, shN=90, faN=90,
                shF=94, faF=94),
      shadow=(29, 10))

    E("reversefly", "Aperturas invertidas", "Hombros", ["delt"], ["traps", "lats"],
      gear=["db2"], gp=dict(vert=0),
      pose=dict(px=26, py=34, to=68, hd=-30, akN=(28, 53.8), kbN=90,
                akF=(26.6, 54.2), kbF=90, shN=-115, faN=-120,
                shF=-111, faF=-116),
      shadow=(28, 12))

    E("reversepec", "Contractora inversa", "Hombros", ["delt"], ["traps"],
      gear=["seatback", "armpad"], gp=dict(ty=12),
      pose=dict(SEAT, px=28, py=43.5, to=-4, hd=4, shN=-100, faN=-95,
                shF=-96, faF=-91),
      shadow=(33, 14))

    E("facepull", "Face pull", "Hombros", ["delt"], ["traps", "lats"],
      view="front", gear=["cable2"], gp=dict(x0=22, x1=42, cy=5),
      pose=dict(FSTAND, px=32, py=32, to=0, hd=0, wrN=(40, 12), ebN=90,
                wrF=(24, 12), ebF=-90),
      shadow=(32, 11))

    E("shrug", "Encogimientos", "Hombros", ["traps"], ["forearm"],
      view="front", gear=["bbfront"], gp=dict(r=3.6),
      pose=dict(FSTAND, px=32, py=32, to=0, hd=0, shN=6, faN=6,
                shF=-6, faF=-6),
      shadow=(32, 11))

    E("dbshrug", "Encogimientos con mancuernas", "Hombros", ["traps"], ["forearm"],
      view="front", gear=["dbfront"], gp=dict(vert=1),
      pose=dict(FSTAND, px=32, py=32, to=0, hd=0, shN=8, faN=8,
                shF=-8, faF=-8),
      shadow=(32, 11))

    E("uprightrow", "Remo al menton", "Hombros", ["delt", "traps"], ["bi"],
      view="front", gear=["bbfront"], gp=dict(r=3.0),
      pose=dict(FSTAND, px=32, py=32, to=0, hd=0, wrN=(34, 26), ebN=90,
                wrF=(30, 26), ebF=-90),
      shadow=(32, 11))

    E("dbuprightrow", "Remo al menton con mancuernas", "Hombros", ["delt", "traps"], ["bi"],
      view="front", gear=["dbfront"], gp=dict(vert=0),
      pose=dict(FSTAND, px=32, py=32, to=0, hd=0, wrN=(35, 26), ebN=90,
                wrF=(29, 26), ebF=-90),
      shadow=(32, 11))

    E("bandpullapart", "Band pull apart", "Hombros", ["delt"], ["traps"],
      view="front", gear=["band"], gp=dict(sag=1.4),
      pose=dict(FSTAND, px=32, py=32, to=0, hd=0, shN=88, faN=88,
                shF=-88, faF=-88),
      shadow=(32, 11))

    E("yraise", "Elevacion en Y", "Hombros", ["delt"], ["traps"],
      view="front", gear=["db2"], gp=dict(vert=1),
      pose=dict(px=32, py=34, to=0, hd=0, akN=(35, 53.8), kbN=90,
                akF=(29, 53.8), kbF=-90, shN=130, faN=135, shF=-130, faF=-135),
      shadow=(32, 12))
